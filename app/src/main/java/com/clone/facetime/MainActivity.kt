package com.clone.facetime

import android.Manifest
import android.app.Activity
import android.app.PictureInPictureParams
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.content.pm.PackageManager
import android.content.res.Configuration
import android.media.projection.MediaProjectionManager
import android.os.Build
import android.os.Bundle
import android.util.Rational
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.core.content.ContextCompat
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.clone.facetime.core.service.CallForegroundService
import com.clone.facetime.model.CallPhase
import com.clone.facetime.model.CallType
import com.clone.facetime.ui.screens.ActiveCallScreen
import com.clone.facetime.ui.screens.HomeScreen
import com.clone.facetime.ui.screens.IncomingCallScreen
import com.clone.facetime.ui.screens.LinkJoinScreen
import com.clone.facetime.ui.screens.NewCallScreen
import com.clone.facetime.ui.screens.SettingsSheet
import com.clone.facetime.ui.theme.FaceTimeTheme
import com.clone.facetime.ui.viewmodel.FaceTimeViewModel

class MainActivity : ComponentActivity() {

    private val viewModel: FaceTimeViewModel by viewModels()
    private val inPipModeState = mutableStateOf(false)
    private val pendingDeepLinkState = mutableStateOf<String?>(null)

    private val notifActionReceiver = object : BroadcastReceiver() {
        override fun onReceive(context: Context?, intent: Intent?) {
            if (intent?.action == CallForegroundService.ACTION_END_FROM_NOTIF) {
                viewModel.endCall()
            }
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)

        handleIncomingIntent(intent)
        ContextCompat.registerReceiver(
            this,
            notifActionReceiver,
            IntentFilter(CallForegroundService.ACTION_END_FROM_NOTIF),
            ContextCompat.RECEIVER_NOT_EXPORTED
        )

        setContent {
            FaceTimeTheme {
                val navController = rememberNavController()
                val contacts by viewModel.contacts.collectAsState()
                val history by viewModel.history.collectAsState()
                val activeFilter by viewModel.activeFilter.collectAsState()
                val searchQuery by viewModel.searchQuery.collectAsState()
                val settings by viewModel.settings.collectAsState()
                val call by viewModel.call.collectAsState()
                val localTrack by viewModel.localVideoTrack.collectAsState()
                val remoteTrack by viewModel.remoteVideoTrack.collectAsState()
                val incomingTrigger by viewModel.pendingIncomingTrigger.collectAsState()
                val isInPip by inPipModeState
                val pendingLink by pendingDeepLinkState

                var showSettings by remember { mutableStateOf(false) }
                var pendingActionAfterPerms by remember { mutableStateOf<(() -> Unit)?>(null) }

                val permissionLauncher = rememberLauncherForActivityResult(
                    ActivityResultContracts.RequestMultiplePermissions()
                ) { results ->
                    val camOk = results[Manifest.permission.CAMERA] == true || hasPerm(Manifest.permission.CAMERA)
                    val micOk = results[Manifest.permission.RECORD_AUDIO] == true || hasPerm(Manifest.permission.RECORD_AUDIO)
                    if (camOk && micOk) {
                        pendingActionAfterPerms?.invoke()
                    }
                    pendingActionAfterPerms = null
                }

                val screenShareLauncher = rememberLauncherForActivityResult(
                    ActivityResultContracts.StartActivityForResult()
                ) { res ->
                    if (res.resultCode == Activity.RESULT_OK && res.data != null) {
                        viewModel.onScreenSharePermissionGranted(res.data!!)
                    }
                }

                fun ensureCallPermissions(action: () -> Unit) {
                    val needed = buildList {
                        if (!hasPerm(Manifest.permission.CAMERA)) add(Manifest.permission.CAMERA)
                        if (!hasPerm(Manifest.permission.RECORD_AUDIO)) add(Manifest.permission.RECORD_AUDIO)
                        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
                            !hasPerm(Manifest.permission.POST_NOTIFICATIONS)
                        ) {
                            add(Manifest.permission.POST_NOTIFICATIONS)
                        }
                    }
                    if (needed.isEmpty()) {
                        action()
                    } else {
                        pendingActionAfterPerms = action
                        permissionLauncher.launch(needed.toTypedArray())
                    }
                }

                LaunchedEffect(pendingLink) {
                    val url = pendingLink ?: return@LaunchedEffect
                    pendingDeepLinkState.value = null
                    navController.navigate("link_join/${java.net.URLEncoder.encode(url, "UTF-8")}")
                }

                LaunchedEffect(incomingTrigger) {
                    if (incomingTrigger) {
                        viewModel.consumeIncomingTrigger()
                        navController.navigate("incoming")
                    }
                }

                LaunchedEffect(call.phase) {
                    if (call.phase == CallPhase.IDLE) {
                        val route = navController.currentDestination?.route
                        if (route == "active" || route == "incoming") {
                            navController.popBackStack("home", inclusive = false)
                        }
                    }
                }

                NavHost(navController = navController, startDestination = "home") {
                    composable("home") {
                        // Read reactive snapshots so filter/search recompose cleanly
                        val filtered = remember(history, activeFilter, searchQuery, settings.silenceUnknownCallers) {
                            viewModel.filteredHistory()
                        }
                        HomeScreen(
                            records = filtered,
                            activeFilter = activeFilter,
                            searchQuery = searchQuery,
                            onFilterSelected = viewModel::setFilter,
                            onSearchChange = viewModel::setSearchQuery,
                            onRecordClick = { rec ->
                                ensureCallPermissions {
                                    viewModel.startOutgoingCall(rec.contact, rec.callType)
                                    navController.navigate("active")
                                }
                            },
                            onNewCallClick = { navController.navigate("new_call") },
                            onCreateLinkClick = { viewModel.createCallLink() },
                            onOpenSettingsClick = { showSettings = true },
                            onSimulateIncomingClick = { viewModel.simulateIncomingCall() },
                            onJoinLinkClick = { raw ->
                                navController.navigate("link_join/${java.net.URLEncoder.encode(raw, "UTF-8")}")
                            }
                        )
                    }

                    composable("new_call") {
                        NewCallScreen(
                            contacts = contacts,
                            onBack = { navController.popBackStack() },
                            onStartCall = { contact, type ->
                                ensureCallPermissions {
                                    viewModel.startOutgoingCall(contact, type)
                                    navController.navigate("active") {
                                        popUpTo("home")
                                    }
                                }
                            }
                        )
                    }

                    composable("incoming") {
                        val caller = call.peer ?: contacts.first()
                        IncomingCallScreen(
                            contact = caller,
                            onAccept = {
                                ensureCallPermissions {
                                    viewModel.acceptIncomingCall()
                                    navController.navigate("active") {
                                        popUpTo("home")
                                    }
                                }
                            },
                            onDecline = {
                                viewModel.declineIncomingCall()
                                navController.popBackStack("home", inclusive = false)
                            }
                        )
                    }

                    composable("active") {
                        ActiveCallScreen(
                            state = call,
                            localTrack = localTrack,
                            remoteTrack = remoteTrack,
                            eglBase = viewModel.webrtc.eglBase,
                            isInPipMode = isInPip,
                            availableAudioRoutes = viewModel.availableAudioRoutes(),
                            targetLanguage = settings.translationTargetLang,
                            sensitiveContentEnabled = settings.sensitiveContentWarning,
                            onToggleMute = viewModel::toggleMute,
                            onToggleCamera = viewModel::toggleCamera,
                            onFlipCamera = viewModel::flipCamera,
                            onSelectAudioRoute = viewModel::setAudioRoute,
                            onTogglePortraitBlur = viewModel::togglePortraitBlur,
                            onToggleCenterStage = viewModel::toggleCenterStage,
                            onToggleScreenShare = {
                                if (call.isScreenSharing) {
                                    viewModel.stopScreenShare()
                                } else {
                                    val mpm = getSystemService(MediaProjectionManager::class.java)
                                    screenShareLauncher.launch(mpm.createScreenCaptureIntent())
                                }
                            },
                            onToggleSharePlay = viewModel::toggleSharePlay,
                            onToggleLiveTranslation = viewModel::toggleLiveTranslation,
                            onSendReaction = viewModel::sendReaction,
                            onTriggerSensitiveWarning = viewModel::triggerSensitiveContentWarning,
                            onResumeSensitiveWarning = viewModel::resumeFromSensitiveContentWarning,
                            onEndCall = {
                                viewModel.endCall()
                                navController.popBackStack("home", inclusive = false)
                            }
                        )
                    }

                    composable("link_join/{encodedLink}") { backStack ->
                        val encoded = backStack.arguments?.getString("encodedLink").orEmpty()
                        val decoded = java.net.URLDecoder.decode(encoded, "UTF-8")
                        LinkJoinScreen(
                            rawLink = decoded,
                            defaultName = settings.displayName,
                            localTrack = localTrack,
                            eglBase = viewModel.webrtc.eglBase,
                            onPreparePreview = {
                                ensureCallPermissions { viewModel.prepareWaitingRoomPreview() }
                            },
                            onBack = { navController.popBackStack() },
                            onJoinRoom = { roomCode, displayName ->
                                viewModel.updateSettings { it.copy(displayName = displayName) }
                                ensureCallPermissions {
                                    viewModel.startOutgoingCall(
                                        contact = viewModel.guestContactFromRoom(roomCode),
                                        type = CallType.VIDEO,
                                        roomCodeOverride = roomCode
                                    )
                                    navController.navigate("active") {
                                        popUpTo("home")
                                    }
                                }
                            }
                        )
                    }
                }

                if (showSettings) {
                    SettingsSheet(
                        settings = settings,
                        onDismiss = { showSettings = false },
                        onUpdate = viewModel::updateSettings
                    )
                }
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        handleIncomingIntent(intent)
    }

    private fun handleIncomingIntent(intent: Intent?) {
        val data = intent?.data ?: return
        if (data.scheme == "facetimeclone" || data.host == "facetime.apple.com") {
            pendingDeepLinkState.value = data.toString()
        }
    }

    override fun onUserLeaveHint() {
        super.onUserLeaveHint()
        val active = viewModel.call.value
        if (active.phase == CallPhase.CONNECTED && active.callType == CallType.VIDEO) {
            val pipParams = PictureInPictureParams.Builder()
                .setAspectRatio(Rational(9, 16))
                .build()
            enterPictureInPictureMode(pipParams)
        }
    }

    override fun onPictureInPictureModeChanged(
        isInPictureInPictureMode: Boolean,
        newConfig: Configuration
    ) {
        super.onPictureInPictureModeChanged(isInPictureInPictureMode, newConfig)
        inPipModeState.value = isInPictureInPictureMode
    }

    private fun hasPerm(permission: String): Boolean =
        ContextCompat.checkSelfPermission(this, permission) == PackageManager.PERMISSION_GRANTED

    override fun onDestroy() {
        runCatching { unregisterReceiver(notifActionReceiver) }
        super.onDestroy()
    }
}
