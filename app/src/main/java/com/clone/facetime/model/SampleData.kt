package com.clone.facetime.model

import androidx.compose.ui.graphics.Color

object SampleData {

    val contacts = listOf(
        ContactPoster(
            id = "c1",
            name = "Maya Lin",
            handle = "+852 9123 4820",
            initials = "ML",
            gradientStart = Color(0xFF4F46E5),
            gradientEnd = Color(0xFF06B6D4),
            accentGlow = Color(0xFF67E8F9),
            hasVideoMessage = true,
            videoMessageDurationSec = 18
        ),
        ContactPoster(
            id = "c2",
            name = "Daniel Park",
            handle = "daniel.park@example.com",
            initials = "DP",
            gradientStart = Color(0xFFEA580C),
            gradientEnd = Color(0xFFF59E0B),
            accentGlow = Color(0xFFFCD34D)
        ),
        ContactPoster(
            id = "c3",
            name = "Sofia Morales",
            handle = "+1 415 555 0149",
            initials = "SM",
            gradientStart = Color(0xFFDB2777),
            gradientEnd = Color(0xFF7C3AED),
            accentGlow = Color(0xFFF472B6),
            hasVideoMessage = true,
            videoMessageDurationSec = 9
        ),
        ContactPoster(
            id = "c4",
            name = "Kenji Sato",
            handle = "+81 90 4821 0031",
            initials = "KS",
            gradientStart = Color(0xFF059669),
            gradientEnd = Color(0xFF0F766E),
            accentGlow = Color(0xFF34D399)
        ),
        ContactPoster(
            id = "c5",
            name = "Hannah Cho",
            handle = "hannah@studio.co",
            initials = "HC",
            gradientStart = Color(0xFF2563EB),
            gradientEnd = Color(0xFF1E1B4B),
            accentGlow = Color(0xFF60A5FA)
        ),
        ContactPoster(
            id = "c6",
            name = "Unknown Caller",
            handle = "+852 6000 8412",
            initials = "?",
            gradientStart = Color(0xFF3F3F46),
            gradientEnd = Color(0xFF18181B),
            accentGlow = Color(0xFF71717A),
            isUnknown = true,
            isOnline = false
        )
    )

    val initialHistory = listOf(
        CallRecord(
            id = "r1",
            contact = contacts[0],
            timestampLabel = "Today, 6:12 PM",
            callType = CallType.VIDEO,
            direction = CallDirection.MISSED
        ),
        CallRecord(
            id = "r2",
            contact = contacts[1],
            timestampLabel = "Today, 2:45 PM",
            callType = CallType.VIDEO,
            direction = CallDirection.INCOMING
        ),
        CallRecord(
            id = "r3",
            contact = contacts[2],
            timestampLabel = "Yesterday",
            callType = CallType.AUDIO,
            direction = CallDirection.OUTGOING
        ),
        CallRecord(
            id = "r4",
            contact = contacts[3],
            timestampLabel = "Mon",
            callType = CallType.VIDEO,
            direction = CallDirection.OUTGOING,
            isGroup = true,
            participantCount = 4
        ),
        CallRecord(
            id = "r5",
            contact = contacts[4],
            timestampLabel = "Sun",
            callType = CallType.VIDEO,
            direction = CallDirection.INCOMING
        ),
        CallRecord(
            id = "r6",
            contact = contacts[5],
            timestampLabel = "Sat",
            callType = CallType.AUDIO,
            direction = CallDirection.MISSED
        )
    )

    val quickReactions = listOf("❤️", "👍", "👎", "😂", "🎉", "🎈")

    val demoTranslationPairs = listOf(
        "Hey! Can you see how sharp the 120Hz display looks?" to "Hey! Can you see how crisp this screen looks?",
        "Let's jump on SharePlay and review the trip photos." to "Let's open SharePlay and review the trip photos.",
        "I just tested switching to the 200MP rear camera." to "I just switched to the rear camera lens.",
        "Live Translation subtitles are coming through super cleanly." to "Translated subtitles are arriving smoothly."
    )
}
