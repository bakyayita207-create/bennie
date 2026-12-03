package com.example.data.model

import androidx.annotation.Keep
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp

enum class ChatType {
    DIRECT,
    GROUP;

    companion object {
        fun fromRaw(raw: String?): ChatType =
            entries.firstOrNull { it.name == raw } ?: DIRECT
    }
}

enum class MessageKind {
    TEXT,
    VOICE_NOTE,
    IMAGE,
    AI_BENNIE,
    CALL_EVENT;

    companion object {
        fun fromRaw(raw: String?): MessageKind =
            entries.firstOrNull { it.name == raw } ?: TEXT
    }
}

enum class StoryKind {
    TEXT,
    IMAGE,
    VIDEO;

    companion object {
        fun fromRaw(raw: String?): StoryKind =
            entries.firstOrNull { it.name == raw } ?: TEXT
    }
}

enum class AudienceVisibility(val label: String) {
    EVERYONE("Everyone"),
    CLOSE_FRIENDS("Close Friends");

    companion object {
        fun fromRaw(raw: String?): AudienceVisibility =
            entries.firstOrNull { it.name == raw } ?: EVERYONE
    }
}

enum class CallType {
    AUDIO,
    VIDEO;

    companion object {
        fun fromRaw(raw: String?): CallType =
            entries.firstOrNull { it.name == raw } ?: AUDIO
    }
}

enum class CallStatus {
    RINGING,
    CONNECTED,
    ENDED,
    DECLINED;

    companion object {
        fun fromRaw(raw: String?): CallStatus =
            entries.firstOrNull { it.name == raw } ?: ENDED
    }
}

enum class PrivacyVisibility(val label: String) {
    EVERYONE("Everyone"),
    CONTACTS("My contacts"),
    NOBODY("Nobody");

    companion object {
        fun fromRaw(raw: String?): PrivacyVisibility =
            entries.firstOrNull { it.name == raw } ?: EVERYONE
    }
}

enum class StoryVisibility(val label: String) {
    EVERYONE("Everyone"),
    CONTACTS("My contacts");

    companion object {
        fun fromRaw(raw: String?): StoryVisibility =
            entries.firstOrNull { it.name == raw } ?: EVERYONE
    }
}

enum class PremiumPlan(
    val title: String,
    val priceLabel: String,
    val billingNote: String,
    val durationDays: Int
) {
    FREE(
        title = "Standard Free",
        priceLabel = "$0",
        billingNote = "Core BatBuk chats, stories & free themes",
        durationDays = 0
    ),
    TRIAL_1M(
        title = "1-Month Free Trial",
        priceLabel = "Free for 1 month",
        billingNote = "Then $10/month • Full GoldenBat access",
        durationDays = 30
    ),
    MONTHLY_10(
        title = "Monthly Plan",
        priceLabel = "$10 / month",
        billingNote = "Renewed monthly • Cancel anytime",
        durationDays = 30
    ),
    QUARTER_50(
        title = "4-Month Pass",
        priceLabel = "$50 / 4 months",
        billingNote = "4 uninterrupted months of BatBuk GoldenBat",
        durationDays = 120
    ),
    YEARLY_150(
        title = "Annual GoldenBat",
        priceLabel = "$150 / year",
        billingNote = "12 full months of VIP BatBuk GoldenBat",
        durationDays = 365
    );

    companion object {
        fun fromRaw(raw: String?): PremiumPlan =
            entries.firstOrNull { it.name == raw } ?: FREE
    }
}

enum class AppThemeStyle(
    val title: String,
    val subtitle: String,
    val premiumRequired: Boolean
) {
    CLASSIC_BW(
        title = "Classic Monochrome",
        subtitle = "Signature BatBuk black & white",
        premiumRequired = false
    ),
    SLATE_FREE(
        title = "Obsidian Slate",
        subtitle = "Free cool steel & charcoal tones",
        premiumRequired = false
    ),
    ROYAL_ICE_FREE(
        title = "Frost Ink",
        subtitle = "Free crisp ice & midnight contrast",
        premiumRequired = false
    ),
    GOLDEN_BAT(
        title = "BatBuk GoldenBat",
        subtitle = "24K gold crests on pure obsidian",
        premiumRequired = true
    ),
    CRIMSON_ECLIPSE(
        title = "Crimson Eclipse",
        subtitle = "Velvet maroon rings & night noir",
        premiumRequired = true
    );

    companion object {
        fun fromRaw(raw: String?): AppThemeStyle =
            entries.firstOrNull { it.name == raw } ?: CLASSIC_BW
    }
}

enum class BatBukSticker(
    val id: String,
    val emoji: String,
    val label: String,
    val subtitle: String,
    val premiumRequired: Boolean
) {
    BAT_SALUTE("bat_salute", "🦇", "Night Bat", "Free BatBuk Classic", false),
    GOLDEN_BAT("golden_bat", "🦇", "GoldenBat VIP", "24K Gold Emblem", true),
    GHOST_STEALTH("ghost_stealth", "👻", "Ghost Mode", "Silent Watcher", true),
    BENNIE_APPROVES("bennie_approves", "🎩", "Mr. Bennie", "Sharp & Witty!", true),
    TOMMIE_BOOST("tommie_boost", "⚡", "Mr. Tommie", "Problem Solved!", true),
    JANTIE_WARM("jantie_warm", "🌙", "Jantie", "Warm Wishes", true),
    DANNIELA_BRILLIANCE("danniela_brilliance", "👓", "Danniela", "Pure Brilliance", true),
    CROWN_BAT("crown_bat", "👑", "BatBuk Royalty", "VIP Member", true),
    NIGHT_WING("night_wing", "🖤", "Midnight Wing", "Pure Noir", true);

    fun toMessageTag(): String = "[STICKER:$id]"

    companion object {
        fun parseStickerTag(raw: String?): BatBukSticker? {
            if (raw.isNullOrBlank()) return null
            val trimmed = raw.trim()
            if (!trimmed.startsWith("[STICKER:") || !trimmed.endsWith("]")) return null
            val id = trimmed.removePrefix("[STICKER:").removeSuffix("]")
            return entries.firstOrNull { it.id == id }
        }
    }
}

@Keep
@IgnoreExtraProperties
data class PublicUserProfile(
    @DocumentId val id: String = "",
    val userId: String = "",
    val displayName: String = "",
    val about: String = "Available on BatBuk",
    val photoUrl: String? = null,
    val discoverable: Boolean = true,
    val online: Boolean = true,
    val phoneLinked: Boolean = false,
    val lastSeenVisibility: String = PrivacyVisibility.EVERYONE.name,
    val profilePhotoVisibility: String = PrivacyVisibility.EVERYONE.name,
    val aboutVisibility: String = PrivacyVisibility.EVERYONE.name,
    val readReceiptsEnabled: Boolean = true,
    val goldenBatBadge: Boolean = false,
    @ServerTimestamp val lastSeenAt: Timestamp? = null,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class PrivateUserInfo(
    @DocumentId val id: String = "",
    val userId: String = "",
    val email: String = "",
    val phoneNumber: String? = null,
    val phoneHash: String? = null,
    val appLockEnabled: Boolean = false,
    val appPinHash: String? = null,
    val appLockTimeoutSec: Long = 0L,
    val blockedUids: List<String> = emptyList(),
    val closeFriendUids: List<String> = emptyList(),
    val storyVisibility: String = StoryVisibility.EVERYONE.name,
    val premiumPlan: String = PremiumPlan.FREE.name,
    val premiumExpiresAtMs: Long = 0L,
    val trialClaimed: Boolean = false,
    val ghostModeEnabled: Boolean = false,
    val selectedTheme: String = AppThemeStyle.CLASSIC_BW.name,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    fun currentPlan(): PremiumPlan = PremiumPlan.fromRaw(premiumPlan)

    fun hasActivePremium(nowMs: Long = System.currentTimeMillis()): Boolean {
        val plan = currentPlan()
        if (plan == PremiumPlan.FREE) return false
        return premiumExpiresAtMs == 0L || premiumExpiresAtMs > nowMs
    }

    fun activeDaysRemaining(nowMs: Long = System.currentTimeMillis()): Int {
        if (!hasActivePremium(nowMs) || premiumExpiresAtMs <= nowMs) return 0
        val diffMs = premiumExpiresAtMs - nowMs
        return ((diffMs + 86_399_999L) / 86_400_000L).toInt().coerceAtLeast(1)
    }

    fun activeThemeStyle(): AppThemeStyle {
        val chosen = AppThemeStyle.fromRaw(selectedTheme)
        return if (chosen.premiumRequired && !hasActivePremium()) {
            AppThemeStyle.CLASSIC_BW
        } else {
            chosen
        }
    }
}

@Keep
@IgnoreExtraProperties
data class UserContact(
    @DocumentId val id: String = "",
    val ownerId: String = "",
    val name: String = "",
    val phoneNumber: String = "",
    val phoneHash: String = "",
    val matchedUserId: String? = null,
    val matchedPhotoUrl: String? = null,
    val registered: Boolean = false,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class ChatRoom(
    @DocumentId val id: String = "",
    val chatType: String = ChatType.DIRECT.name,
    val title: String = "",
    val description: String? = null,
    val avatarEmoji: String? = null,
    val communityId: String? = null,
    val publicGroup: Boolean = false,
    val announcementOnly: Boolean = false,
    val aiEnabled: Boolean = true,
    val createdBy: String = "",
    val memberUids: List<String> = emptyList(),
    val adminUids: List<String> = emptyList(),
    val typingUids: List<String> = emptyList(),
    val disappearingHours: Long = 0L,
    val channelCategory: String? = null,
    val lastMessageText: String? = null,
    val lastMessageSenderName: String? = null,
    val lastMessageKind: String? = null,
    @ServerTimestamp val lastMessageAt: Timestamp? = null,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class ChatMessage(
    @DocumentId val id: String = "",
    val chatId: String = "",
    val senderId: String = "",
    val senderName: String = "",
    val messageKind: String = MessageKind.TEXT.name,
    val text: String = "",
    val audioBase64: String? = null,
    val audioDurationMs: Long? = null,
    val waveformPeaks: List<Long>? = null,
    val imageBase64: String? = null,
    val replyToMessageId: String? = null,
    val replyToSenderName: String? = null,
    val replyToPreview: String? = null,
    val expiresAtMs: Long? = null,
    val memberUids: List<String> = emptyList(),
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class TypingIndicator(
    @DocumentId val id: String = "",
    val userId: String = "",
    val displayName: String = "",
    val typing: Boolean = false,
    val expiresAtMs: Long = 0L,
    val memberUids: List<String> = emptyList(),
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class Community(
    @DocumentId val id: String = "",
    val name: String = "",
    val description: String = "",
    val iconEmoji: String = "🌐",
    val ownerId: String = "",
    val announcementChatId: String = "",
    val memberUids: List<String> = emptyList(),
    val discoverable: Boolean = true,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class StoryPost(
    @DocumentId val id: String = "",
    val authorId: String = "",
    val authorName: String = "",
    val authorPhotoUrl: String? = null,
    val storyKind: String = StoryKind.TEXT.name,
    val caption: String = "",
    val backgroundHex: String = "#0B6E5B",
    val imageBase64: String? = null,
    val videoBase64: String? = null,
    val audience: String = AudienceVisibility.EVERYONE.name,
    val allowedViewerUids: List<String> = emptyList(),
    val likedByUids: List<String> = emptyList(),
    val expiresAtMs: Long? = null,
    val active: Boolean = true,
    val viewerUids: List<String> = emptyList(),
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class UserNote(
    @DocumentId val id: String = "",
    val authorId: String = "",
    val authorName: String = "",
    val authorPhotoUrl: String? = null,
    val text: String = "",
    val emoji: String = "💭",
    val audience: String = AudienceVisibility.EVERYONE.name,
    val allowedViewerUids: List<String> = emptyList(),
    val expiresAtMs: Long = 0L,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class CallSession(
    @DocumentId val id: String = "",
    val callerId: String = "",
    val callerName: String = "",
    val calleeId: String = "",
    val calleeName: String = "",
    val chatId: String? = null,
    val callType: String = CallType.AUDIO.name,
    val status: String = CallStatus.RINGING.name,
    val participantUids: List<String> = emptyList(),
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

enum class AiAssistant(
    val displayName: String,
    val roleTitle: String,
    val shortBio: String,
    val mentionTag: String,
    val callId: String
) {
    MR_BENNIE(
        displayName = "Mr. Bennie",
        roleTitle = "Lead Concierge • Smart & Witty",
        shortBio = "Your main BatBuk AI guide for chats, summaries & ideas.",
        mentionTag = "@MrBennie",
        callId = "mr_bennie_ai"
    ),
    MR_TOMMIE(
        displayName = "Mr. Tommie",
        roleTitle = "Tech, Planning & Quick Solutions",
        shortBio = "Sharp strategist for productivity, tech help & fast answers.",
        mentionTag = "@MrTommie",
        callId = "mr_tommie_ai"
    ),
    JANTIE(
        displayName = "Jantie",
        roleTitle = "Creative Writing, Advice & Warmth",
        shortBio = "Graceful companion for captions, thoughtful replies & warm advice.",
        mentionTag = "@Jantie",
        callId = "jantie_ai"
    ),
    DANNIELA(
        displayName = "Danniela",
        roleTitle = "Intellectual Research & Deep Strategy",
        shortBio = "Poised, brilliant thinker for research, study help & deep analysis.",
        mentionTag = "@Danniela",
        callId = "danniela_ai"
    );

    companion object {
        fun fromRaw(raw: String?): AiAssistant =
            entries.firstOrNull {
                it.name.equals(raw, ignoreCase = true) ||
                    it.displayName.equals(raw, ignoreCase = true) ||
                    it.callId.equals(raw, ignoreCase = true)
            } ?: MR_BENNIE

        fun isAiCallId(calleeId: String?): Boolean =
            entries.any { it.callId == calleeId }
    }
}

@Keep
data class BennieLocalMessage(
    val id: String,
    val fromBennie: Boolean,
    val text: String,
    val timestampLabel: String,
    val streaming: Boolean = false,
    val assistant: AiAssistant = AiAssistant.MR_BENNIE
)
