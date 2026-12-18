# FaceTime Clone for Android (Samsung Galaxy S26 Ultra)

A native **Kotlin + Jetpack Compose + WebRTC** clone of **iOS 26 FaceTime** engineered specifically for the **Samsung Galaxy S26 Ultra** (6.9-inch QHD+ 1440x3120 LTPO Dynamic AMOLED 2X 120Hz display, Snapdragon 8 Elite Gen 5 for Galaxy, 12MP front + quad rear camera system, Android 16 / One UI 8.5+).

> **Important Note on Apple Interoperability:** Apple's FaceTime servers are proprietary and closed, so no third-party Android app can directly dial into Apple's network. This app delivers the **exact iOS 26 FaceTime UI/UX and live WebRTC peer-to-peer calling**, plus built-in handling for official `https://facetime.apple.com` invite links (which open directly in Chrome/Edge per Apple's official Android support flow).

## Features Included
- **iOS 26 Liquid Glass UI**: Pure OLED black background (`#000000`), frosted translucent glass surfaces with specular dual-tone borders, spring-animated tactile press physics, and auto-receding in-call control dock.
- **Redesigned Home Screen**: Tiled **Contact Posters** grid with vibrant lighting gradients, monogram circles, video-message badges, top-right **Filter** menu (All, Missed, Video, Audio, Unknown Callers), search, **Create Link** sharing via Android Sharesheet, and floating emerald **New Call** button.
- **Incoming Call Screen**: Full-screen blurred Contact Poster UI with animated ring halo, **Remind Me**, **Message** (SMS quick reply), **Decline**, and **Accept**.
- **Active Call Screen**:
  - Real WebRTC video/audio engine (`io.getstream:stream-webrtc-android:1.3.10`) with hardware-accelerated H.264/VP8 encoding.
  - **Demo Loopback Mode** enabled by default so you can launch and test live front/rear camera switching, PiP, reactions, Live Translation preview, and safety freeze immediately on your S26 Ultra without a server.
  - Draggable corner-snapping self-view **PiP tile** (double-tap to flip front 12MP / rear camera).
  - Native **Android Picture-in-Picture** when pressing Home mid-call (`9:16` floating window).
  - **Audio Routing** via modern `AudioManager.setCommunicationDevice()` (Speaker, Earpiece, Bluetooth 6.0 / Buds, USB-C Audio).
  - **More `•••` Menu**: Floating animated **Reactions**, **Screen Share** (`MediaProjection` + Android 14–17 typed foreground service), **SharePlay Co-Watch** sync banner, **Live Translation** subtitles overlay, and **Sensitive Content Warning** freeze/blur safety overlay.
  - **Jetpack Core-Telecom (1.1.0)** integration for One UI / Bluetooth headset / Galaxy Watch call synchronization.
- **Waiting Room & Link Join**: Opens `facetimeclone://join?room=...` links with a live pre-call camera preview, or hands `https://facetime.apple.com/...` links off to Chrome.

## Toolchain & Verified Versions (Dec 2026)
- **IDE**: Android Studio Rabbit 1 (2026.2.1) or newer (JDK 17+)
- **AGP**: `9.2.1` (built-in Kotlin enabled — no `org.jetbrains.kotlin.android` plugin)
- **Gradle**: `9.5.0`
- **Kotlin**: `2.4.21`
- **compileSdk**: `37` | **targetSdk**: `36` | **minSdk**: `31`
- **Jetpack Compose BOM**: `2026.09.00` (Compose 1.12 / Material 3 1.4.0)
- **Navigation Compose**: `2.10.2`
- **Core / Core-Telecom**: `1.20.0` / `1.1.0`
- **OkHttp**: `5.5.0`
- **kotlinx-serialization-json**: `1.12.0`
- **WebRTC**: `io.getstream:stream-webrtc-android:1.3.10`

## Build & Install on Samsung Galaxy S26 Ultra
1. Unzip `FaceTimeClone-S26Ultra.zip` and open the folder in **Android Studio**.
2. Wait for **Gradle Sync** to complete (ensure Android SDK Platform **37** is installed in **SDK Manager**).
3. On your **Samsung Galaxy S26 Ultra**:
   - Go to **Settings > About phone > Software information** and tap **Build number** 7 times.
   - Open **Developer options** and enable **USB debugging**.
   - Connect via USB-C and approve the debugging prompt.
4. Select your **SM-S948x (Galaxy S26 Ultra)** device in Android Studio and press **Run (`▶`)**.
5. Optional One UI tip: under **App info > Battery**, set **Unrestricted** to prevent aggressive background throttling during long calls.

## Real 2-Device Calling (Optional Signaling Server)
1. Install Node.js 20+ on your computer or VPS.
2. Run:
   ```bash
   cd signaling-server
   npm install
   npm start
   ```
3. Note your LAN IP (e.g., `ws://192.168.1.50:8080`) or deploy behind HTTPS/WSS (`wss://your-domain.com`).
4. In the app, tap **Settings (⚙)**, toggle **Demo Loopback Mode** **OFF**, and enter your WebSocket URL.
   *(If using plain `ws://` on a LAN IP other than localhost/10.0.2.2, add that IP to `res/xml/network_security_config.xml`.)*
5. Tap **Create Link**, share the `facetimeclone://join?room=...` link with a second Android phone running the app, and both devices connect via WebRTC P2P!
