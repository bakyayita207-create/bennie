package com.example.data.repository

import android.content.Context
import com.example.R
import com.example.core.OperationType
import com.example.core.SecurityUtils
import com.example.core.handleFirestoreError
import com.example.data.model.AiAssistant
import com.example.data.model.AppThemeStyle
import com.example.data.model.AudienceVisibility
import com.example.data.model.BatBukSticker
import com.example.data.model.CallSession
import com.example.data.model.CallStatus
import com.example.data.model.CallType
import com.example.data.model.ChatMessage
import com.example.data.model.ChatRoom
import com.example.data.model.ChatType
import com.example.data.model.Community
import com.example.data.model.MessageKind
import com.example.data.model.PremiumPlan
import com.example.data.model.PrivacyVisibility
import com.example.data.model.PrivateUserInfo
import com.example.data.model.PublicUserProfile
import com.example.data.model.StoryKind
import com.example.data.model.StoryPost
import com.example.data.model.StoryVisibility
import com.example.data.model.TypingIndicator
import com.example.data.model.UserContact
import com.example.data.model.UserNote
import com.google.firebase.Firebase
import com.google.firebase.Timestamp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await

class ChatRepository(
    private val db: FirebaseFirestore,
    private val auth: FirebaseAuth = Firebase.auth
) {
    constructor(context: Context) : this(
        FirebaseFirestore.getInstance(
            context.applicationContext.getString(R.string.firestore_database_id)
        )
    )

    private fun requireUserId(): String =
        auth.currentUser?.uid
            ?: throw IllegalStateException("User must be signed in with Google before accessing Firestore.")

    private fun <T> Flow<T>.logFirestoreErrors(
        uid: String,
        operationType: OperationType,
        path: String
    ): Flow<T> = catch { error ->
        val firestoreError = generateSequence(error) { it.cause }
            .filterIsInstance<FirebaseFirestoreException>()
            .firstOrNull()
        if (firestoreError == null && error is CancellationException) throw error
        val exceptionToLog = firestoreError ?: (error as? Exception)
        if (exceptionToLog != null && auth.currentUser?.uid == uid) {
            handleFirestoreError(exceptionToLog, operationType, path)
        }
        throw error
    }

    fun observeMyPrivateInfo(): Flow<PrivateUserInfo?> = flow {
        val uid = requireUserId()
        val path = "users_private/$uid"
        emitAll(
            db.collection("users_private").document(uid)
                .snapshots()
                .map { snap ->
                    if (snap.exists()) {
                        snap.toObject(
                            PrivateUserInfo::class.java,
                            DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                        )
                    } else {
                        null
                    }
                }
                .logFirestoreErrors(uid, OperationType.GET, path)
        )
    }

    fun observeMyContacts(): Flow<List<UserContact>> = flow {
        val uid = requireUserId()
        val path = "users_private/$uid/contacts"
        emitAll(
            db.collection("users_private").document(uid).collection("contacts")
                .snapshots()
                .map { snap ->
                    snap.toObjects(
                        UserContact::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    ).sortedBy { it.name.lowercase() }
                }
                .logFirestoreErrors(uid, OperationType.LIST, path)
        )
    }

    fun observeMyChats(): Flow<List<ChatRoom>> = flow {
        val uid = requireUserId()
        val path = "chats"
        emitAll(
            db.collection(path)
                .whereArrayContains("memberUids", uid)
                .snapshots()
                .map { snap ->
                    snap.toObjects(
                        ChatRoom::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    ).sortedByDescending { it.lastMessageAt ?: it.createdAt ?: Timestamp(0, 0) }
                }
                .logFirestoreErrors(uid, OperationType.LIST, path)
        )
    }

    fun observePublicGroups(): Flow<List<ChatRoom>> = flow {
        val uid = requireUserId()
        val path = "chats"
        emitAll(
            db.collection(path)
                .whereEqualTo("publicGroup", true)
                .snapshots()
                .map { snap ->
                    snap.toObjects(
                        ChatRoom::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    ).sortedByDescending { it.lastMessageAt ?: it.createdAt ?: Timestamp(0, 0) }
                }
                .logFirestoreErrors(uid, OperationType.LIST, path)
        )
    }

    fun observeMessages(chatId: String): Flow<List<ChatMessage>> = flow {
        val uid = requireUserId()
        require(chatId.isNotBlank()) { "Chat ID must not be blank" }
        val path = "chats/$chatId/messages"
        emitAll(
            db.collection("chats")
                .document(chatId)
                .collection("messages")
                .whereArrayContains("memberUids", uid)
                .snapshots()
                .map { snap ->
                    val now = System.currentTimeMillis()
                    snap.toObjects(
                        ChatMessage::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    ).filter { msg ->
                        val exp = msg.expiresAtMs
                        exp == null || exp <= 0L || exp > now
                    }.sortedBy { it.createdAt ?: Timestamp.now() }
                }
                .logFirestoreErrors(uid, OperationType.LIST, path)
        )
    }

    fun observeTypingIndicators(chatId: String): Flow<List<TypingIndicator>> = flow {
        val uid = requireUserId()
        require(chatId.isNotBlank()) { "Chat ID must not be blank" }
        val path = "chats/$chatId/typing"
        emitAll(
            db.collection("chats")
                .document(chatId)
                .collection("typing")
                .whereArrayContains("memberUids", uid)
                .snapshots()
                .map { snap ->
                    val now = System.currentTimeMillis()
                    snap.toObjects(
                        TypingIndicator::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    ).filter { indicator ->
                        indicator.typing &&
                            indicator.userId.isNotBlank() &&
                            indicator.userId != uid &&
                            (indicator.expiresAtMs == 0L || indicator.expiresAtMs > now)
                    }.sortedBy { it.updatedAt ?: it.createdAt ?: Timestamp(0, 0) }
                }
                .logFirestoreErrors(uid, OperationType.LIST, path)
        )
    }

    fun observeDiscoverableUsers(): Flow<List<PublicUserProfile>> = flow {
        val uid = requireUserId()
        val path = "users_public"
        emitAll(
            db.collection(path)
                .whereEqualTo("discoverable", true)
                .snapshots()
                .map { snap ->
                    snap.toObjects(
                        PublicUserProfile::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    ).sortedBy { it.displayName.lowercase() }
                }
                .logFirestoreErrors(uid, OperationType.LIST, path)
        )
    }

    fun observeCommunities(): Flow<List<Community>> = flow {
        val uid = requireUserId()
        val path = "communities"
        emitAll(
            db.collection(path)
                .whereEqualTo("discoverable", true)
                .snapshots()
                .map { snap ->
                    snap.toObjects(
                        Community::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    ).sortedByDescending { it.createdAt ?: Timestamp(0, 0) }
                }
                .logFirestoreErrors(uid, OperationType.LIST, path)
        )
    }

    fun observeActiveStories(): Flow<List<StoryPost>> = flow {
        val uid = requireUserId()
        val path = "stories"
        emitAll(
            db.collection(path)
                .whereEqualTo("active", true)
                .snapshots()
                .map { snap ->
                    val now = System.currentTimeMillis()
                    snap.toObjects(
                        StoryPost::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    ).filter { story ->
                        val exp = story.expiresAtMs
                        exp == null || exp <= 0L || exp > now
                    }.sortedByDescending { it.createdAt ?: Timestamp(0, 0) }
                }
                .logFirestoreErrors(uid, OperationType.LIST, path)
        )
    }

    fun observeActiveNotes(): Flow<List<UserNote>> = flow {
        val uid = requireUserId()
        val path = "notes"
        emitAll(
            db.collection(path)
                .snapshots()
                .map { snap ->
                    val now = System.currentTimeMillis()
                    snap.toObjects(
                        UserNote::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    ).filter { note ->
                        note.expiresAtMs == 0L || note.expiresAtMs > now
                    }.sortedByDescending { it.updatedAt ?: it.createdAt ?: Timestamp(0, 0) }
                }
                .logFirestoreErrors(uid, OperationType.LIST, path)
        )
    }

    fun observeCalls(): Flow<List<CallSession>> = flow {
        val uid = requireUserId()
        val path = "calls"
        emitAll(
            db.collection(path)
                .whereArrayContains("participantUids", uid)
                .snapshots()
                .map { snap ->
                    snap.toObjects(
                        CallSession::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    ).sortedByDescending { it.createdAt ?: Timestamp(0, 0) }
                }
                .logFirestoreErrors(uid, OperationType.LIST, path)
        )
    }

    suspend fun registerPhoneNumber(
        normalizedPhone: String,
        displayName: String,
        about: String
    ): Result<Unit> {
        var path = "users_private"
        return try {
            val uid = requireUserId()
            require(SecurityUtils.isValidPhoneDigits(normalizedPhone)) {
                "Enter a valid phone number with country code."
            }
            val cleanName = displayName.trim().take(60)
            require(cleanName.isNotEmpty()) { "Display name cannot be empty." }
            val cleanAbout = about.trim().ifBlank { "Available on BatBuk" }.take(140)
            val phoneHash = SecurityUtils.hashPhoneNumber(normalizedPhone)
            val photoUrl = auth.currentUser?.photoUrl?.toString()?.take(500)

            val privateRef = db.collection("users_private").document(uid)
            path = privateRef.path
            val existingPrivate = privateRef.get().await()
            val email = (auth.currentUser?.email?.takeIf { it.length >= 3 }
                ?: "$uid@users.batbuk.app").take(200)
            if (existingPrivate.exists()) {
                privateRef.update(
                    mapOf(
                        "phoneNumber" to normalizedPhone.take(30),
                        "phoneHash" to phoneHash,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            } else {
                privateRef.set(
                    mapOf(
                        "userId" to uid,
                        "email" to email,
                        "phoneNumber" to normalizedPhone.take(30),
                        "phoneHash" to phoneHash,
                        "appLockEnabled" to false,
                        "appLockTimeoutSec" to 0L,
                        "blockedUids" to emptyList<String>(),
                        "closeFriendUids" to emptyList<String>(),
                        "storyVisibility" to StoryVisibility.EVERYONE.name,
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }

            val publicRef = db.collection("users_public").document(uid)
            path = publicRef.path
            val existingPublic = publicRef.get().await()
            if (existingPublic.exists()) {
                val updates = mutableMapOf<String, Any?>(
                    "displayName" to cleanName,
                    "about" to cleanAbout,
                    "photoUrl" to photoUrl,
                    "phoneLinked" to true,
                    "online" to true,
                    "lastSeenAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                ).filterValues { it != null }
                publicRef.update(updates).await()
            } else {
                val createPayload = mutableMapOf<String, Any?>(
                    "userId" to uid,
                    "displayName" to cleanName,
                    "about" to cleanAbout,
                    "photoUrl" to photoUrl,
                    "discoverable" to true,
                    "online" to true,
                    "phoneLinked" to true,
                    "lastSeenVisibility" to PrivacyVisibility.EVERYONE.name,
                    "profilePhotoVisibility" to PrivacyVisibility.EVERYONE.name,
                    "aboutVisibility" to PrivacyVisibility.EVERYONE.name,
                    "readReceiptsEnabled" to true,
                    "lastSeenAt" to FieldValue.serverTimestamp(),
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                ).filterValues { it != null }
                publicRef.set(createPayload).await()
            }

            val dirRef = db.collection("phone_directory").document(phoneHash)
            path = dirRef.path
            val existingDir = try {
                dirRef.get().await()
            } catch (_: Exception) {
                null
            }
            if (existingDir != null && existingDir.exists()) {
                val dirOwner = existingDir.getString("userId")
                if (dirOwner == uid) {
                    val dirUpdate = mutableMapOf<String, Any?>(
                        "displayName" to cleanName,
                        "photoUrl" to photoUrl,
                        "updatedAt" to FieldValue.serverTimestamp()
                    ).filterValues { it != null }
                    dirRef.update(dirUpdate).await()
                }
            } else {
                val dirPayload = mutableMapOf<String, Any?>(
                    "userId" to uid,
                    "displayName" to cleanName,
                    "photoUrl" to photoUrl,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                ).filterValues { it != null }
                dirRef.set(dirPayload).await()
            }

            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    suspend fun addOrUpdateContact(
        name: String,
        normalizedPhone: String
    ): Result<UserContact> {
        var path = "users_private"
        return try {
            val uid = requireUserId()
            val cleanName = name.trim().take(60)
            require(cleanName.isNotEmpty()) { "Contact name is required." }
            require(SecurityUtils.isValidPhoneDigits(normalizedPhone)) {
                "Enter a valid phone number."
            }
            val phoneHash = SecurityUtils.hashPhoneNumber(normalizedPhone)
            val dirSnap = try {
                db.collection("phone_directory").document(phoneHash).get().await()
            } catch (_: Exception) {
                null
            }
            val matchedUid = if (dirSnap != null && dirSnap.exists()) {
                dirSnap.getString("userId")?.takeIf { it.isNotBlank() }
            } else {
                null
            }
            val matchedPhoto = if (dirSnap != null && dirSnap.exists()) {
                dirSnap.getString("photoUrl")?.takeIf { it.isNotBlank() }
            } else {
                null
            }
            val isRegistered = matchedUid != null

            val contactRef = db.collection("users_private")
                .document(uid)
                .collection("contacts")
                .document(phoneHash)
            path = contactRef.path

            val existing = contactRef.get().await()
            if (existing.exists()) {
                val updates = mutableMapOf<String, Any?>(
                    "name" to cleanName,
                    "phoneNumber" to normalizedPhone.take(30),
                    "phoneHash" to phoneHash,
                    "matchedUserId" to matchedUid,
                    "matchedPhotoUrl" to matchedPhoto,
                    "registered" to isRegistered,
                    "updatedAt" to FieldValue.serverTimestamp()
                ).filterValues { it != null }
                contactRef.update(updates).await()
            } else {
                val payload = mutableMapOf<String, Any?>(
                    "ownerId" to uid,
                    "name" to cleanName,
                    "phoneNumber" to normalizedPhone.take(30),
                    "phoneHash" to phoneHash,
                    "matchedUserId" to matchedUid,
                    "matchedPhotoUrl" to matchedPhoto,
                    "registered" to isRegistered,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                ).filterValues { it != null }
                contactRef.set(payload).await()
            }

            Result.success(
                UserContact(
                    id = phoneHash,
                    ownerId = uid,
                    name = cleanName,
                    phoneNumber = normalizedPhone,
                    phoneHash = phoneHash,
                    matchedUserId = matchedUid,
                    matchedPhotoUrl = matchedPhoto,
                    registered = isRegistered
                )
            )
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    suspend fun refreshContactRegistration(contact: UserContact): Result<Boolean> {
        var path = "phone_directory/${contact.phoneHash}"
        return try {
            val uid = requireUserId()
            val dirSnap = try {
                db.collection("phone_directory").document(contact.phoneHash).get().await()
            } catch (_: Exception) {
                null
            }
            val matchedUid = dirSnap?.takeIf { it.exists() }?.getString("userId")
            val matchedPhoto = dirSnap?.takeIf { it.exists() }?.getString("photoUrl")
            val registered = !matchedUid.isNullOrBlank()
            val contactRef = db.collection("users_private")
                .document(uid)
                .collection("contacts")
                .document(contact.id)
            path = contactRef.path
            val updates = mutableMapOf<String, Any?>(
                "matchedUserId" to matchedUid,
                "matchedPhotoUrl" to matchedPhoto,
                "registered" to registered,
                "updatedAt" to FieldValue.serverTimestamp()
            ).filterValues { it != null }
            contactRef.update(updates).await()
            Result.success(registered)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun deleteContact(contactId: String): Result<Unit> {
        var path = "users_private"
        return try {
            val uid = requireUserId()
            val docRef = db.collection("users_private")
                .document(uid)
                .collection("contacts")
                .document(contactId)
            path = docRef.path
            docRef.delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path)
            Result.failure(e)
        }
    }

    suspend fun updatePrivacySettings(
        lastSeen: PrivacyVisibility,
        profilePhoto: PrivacyVisibility,
        about: PrivacyVisibility,
        story: StoryVisibility,
        readReceipts: Boolean
    ): Result<Unit> {
        var path = "users_public"
        return try {
            val uid = requireUserId()
            val publicRef = db.collection("users_public").document(uid)
            path = publicRef.path
            publicRef.update(
                mapOf(
                    "lastSeenVisibility" to lastSeen.name,
                    "profilePhotoVisibility" to profilePhoto.name,
                    "aboutVisibility" to about.name,
                    "readReceiptsEnabled" to readReceipts,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()

            val privateRef = db.collection("users_private").document(uid)
            path = privateRef.path
            privateRef.update(
                mapOf(
                    "storyVisibility" to story.name,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun toggleBlockUser(targetUid: String, currentBlocked: List<String>): Result<Boolean> {
        var path = "users_private"
        return try {
            val uid = requireUserId()
            require(targetUid != uid) { "You cannot block yourself." }
            val isNowBlocked = targetUid !in currentBlocked
            val updated = if (isNowBlocked) {
                (currentBlocked + targetUid).distinct().take(100)
            } else {
                currentBlocked.filterNot { it == targetUid }
            }
            val privateRef = db.collection("users_private").document(uid)
            path = privateRef.path
            privateRef.update(
                mapOf(
                    "blockedUids" to updated,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(isNowBlocked)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun updateAppLockSettings(
        enabled: Boolean,
        pinHash: String?,
        timeoutSec: Long
    ): Result<Unit> {
        var path = "users_private"
        return try {
            val uid = requireUserId()
            val privateRef = db.collection("users_private").document(uid)
            path = privateRef.path
            val updates = mutableMapOf<String, Any?>(
                "appLockEnabled" to enabled,
                "appPinHash" to pinHash,
                "appLockTimeoutSec" to timeoutSec.coerceIn(0L, 3600L),
                "updatedAt" to FieldValue.serverTimestamp()
            ).filterValues { it != null }
            privateRef.update(updates).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun updateCloseFriends(closeFriendUids: List<String>): Result<Unit> {
        var path = "users_private"
        return try {
            val uid = requireUserId()
            val privateRef = db.collection("users_private").document(uid)
            path = privateRef.path
            privateRef.update(
                mapOf(
                    "closeFriendUids" to closeFriendUids.distinct().take(100),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun activatePremiumPlan(
        plan: PremiumPlan,
        existingTrialClaimed: Boolean,
        nowMs: Long = System.currentTimeMillis()
    ): Result<Unit> {
        var path = "users_private"
        return try {
            val uid = requireUserId()
            val expiresAtMs = if (plan == PremiumPlan.FREE) {
                0L
            } else {
                nowMs + plan.durationDays.toLong() * 86_400_000L
            }
            val privateRef = db.collection("users_private").document(uid)
            path = privateRef.path
            val privateUpdates = mutableMapOf<String, Any>(
                "premiumPlan" to plan.name,
                "premiumExpiresAtMs" to expiresAtMs,
                "trialClaimed" to (existingTrialClaimed || plan == PremiumPlan.TRIAL_1M),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            if (plan == PremiumPlan.FREE) {
                privateUpdates["ghostModeEnabled"] = false
                privateUpdates["selectedTheme"] = AppThemeStyle.CLASSIC_BW.name
            }
            privateRef.update(privateUpdates).await()

            val publicRef = db.collection("users_public").document(uid)
            path = publicRef.path
            if (publicRef.get().await().exists()) {
                publicRef.update(
                    mapOf(
                        "goldenBatBadge" to (plan != PremiumPlan.FREE),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun updateSelectedTheme(theme: AppThemeStyle): Result<Unit> {
        var path = "users_private"
        return try {
            val uid = requireUserId()
            val privateRef = db.collection("users_private").document(uid)
            path = privateRef.path
            privateRef.update(
                mapOf(
                    "selectedTheme" to theme.name,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun updateGhostMode(enabled: Boolean): Result<Unit> {
        var path = "users_private"
        return try {
            val uid = requireUserId()
            val privateRef = db.collection("users_private").document(uid)
            path = privateRef.path
            privateRef.update(
                mapOf(
                    "ghostModeEnabled" to enabled,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()

            val publicRef = db.collection("users_public").document(uid)
            path = publicRef.path
            if (publicRef.get().await().exists()) {
                publicRef.update(
                    mapOf(
                        "online" to !enabled,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun setPresenceOnline(online: Boolean) {
        val uid = auth.currentUser?.uid ?: return
        try {
            val publicRef = db.collection("users_public").document(uid)
            val existing = publicRef.get().await()
            if (existing.exists()) {
                publicRef.update(
                    mapOf(
                        "online" to online,
                        "lastSeenAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }
        } catch (e: CancellationException) {
            throw e
        } catch (_: Exception) {
        }
    }

    suspend fun updateMyProfile(displayName: String, about: String): Result<Unit> {
        var path = "users_public"
        return try {
            val uid = requireUserId()
            val cleanName = displayName.trim().take(60)
            require(cleanName.isNotEmpty()) { "Display name cannot be empty." }
            val cleanAbout = about.trim().take(140)
            val docRef = db.collection("users_public").document(uid)
            path = docRef.path
            docRef.update(
                mapOf(
                    "displayName" to cleanName,
                    "about" to cleanAbout,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun createDirectChat(
        otherUser: PublicUserProfile,
        existingChats: List<ChatRoom>
    ): Result<String> {
        var path = "chats"
        return try {
            val uid = requireUserId()
            val existing = existingChats.firstOrNull { room ->
                room.chatType == ChatType.DIRECT.name &&
                    otherUser.userId in room.memberUids &&
                    room.memberUids.size <= 2
            }
            if (existing != null) {
                return Result.success(existing.id)
            }

            val myName = auth.currentUser?.displayName?.takeIf { it.isNotBlank() } ?: "You"
            val docRef = db.collection("chats").document()
            path = docRef.path
            val members = listOf(uid, otherUser.userId).distinct().take(50)
            val payload = mapOf(
                "chatType" to ChatType.DIRECT.name,
                "title" to otherUser.displayName.ifBlank { "Direct Chat" }.take(80),
                "description" to "Direct chat with $myName & ${otherUser.displayName}".take(300),
                "avatarEmoji" to "💬",
                "publicGroup" to false,
                "announcementOnly" to false,
                "aiEnabled" to true,
                "createdBy" to uid,
                "memberUids" to members,
                "adminUids" to listOf(uid),
                "lastMessageText" to "Started a conversation",
                "lastMessageSenderName" to myName.take(60),
                "lastMessageKind" to MessageKind.TEXT.name,
                "lastMessageAt" to FieldValue.serverTimestamp(),
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            docRef.set(payload).await()
            Result.success(docRef.id)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun createGroupChat(
        title: String,
        description: String,
        emoji: String,
        selectedMemberUids: List<String>,
        communityId: String? = null,
        publicGroup: Boolean = false,
        announcementOnly: Boolean = false,
        channelCategory: String? = null
    ): Result<String> {
        var path = "chats"
        return try {
            val uid = requireUserId()
            val cleanTitle = title.trim().take(80)
            require(cleanTitle.isNotEmpty()) { "Group name is required." }
            val myName = auth.currentUser?.displayName?.takeIf { it.isNotBlank() } ?: "Member"
            val members = (listOf(uid) + selectedMemberUids).distinct().take(50)
            val cleanCategory = channelCategory?.trim()?.takeIf { it.isNotEmpty() }?.take(40)
            val docRef = db.collection("chats").document()
            path = docRef.path
            val payload = mutableMapOf<String, Any?>(
                "chatType" to ChatType.GROUP.name,
                "title" to cleanTitle,
                "description" to description.trim().take(300).ifEmpty {
                    if (cleanCategory != null) "$cleanCategory channel on BatBuk" else "Group conversation"
                },
                "avatarEmoji" to emoji.ifBlank { if (cleanCategory != null) "📣" else "👥" }.take(16),
                "communityId" to communityId?.takeIf { it.isNotBlank() },
                "publicGroup" to publicGroup,
                "announcementOnly" to announcementOnly,
                "aiEnabled" to true,
                "createdBy" to uid,
                "memberUids" to members,
                "adminUids" to listOf(uid),
                "typingUids" to emptyList<String>(),
                "disappearingHours" to 0L,
                "channelCategory" to cleanCategory,
                "lastMessageText" to (
                    if (cleanCategory != null) "Channel created by $myName" else "Group created by $myName"
                    ).take(300),
                "lastMessageSenderName" to myName.take(60),
                "lastMessageKind" to MessageKind.TEXT.name,
                "lastMessageAt" to FieldValue.serverTimestamp(),
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            ).filterValues { it != null }
            docRef.set(payload).await()
            Result.success(docRef.id)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun joinPublicGroup(chat: ChatRoom): Result<Unit> {
        var path = "chats/${chat.id}"
        return try {
            val uid = requireUserId()
            if (uid in chat.memberUids) return Result.success(Unit)
            val updatedMembers = (chat.memberUids + uid).distinct().take(50)
            val docRef = db.collection("chats").document(chat.id)
            path = docRef.path
            docRef.update(
                mapOf(
                    "memberUids" to updatedMembers,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun toggleGroupAi(chat: ChatRoom, enabled: Boolean): Result<Unit> {
        var path = "chats/${chat.id}"
        return try {
            requireUserId()
            val docRef = db.collection("chats").document(chat.id)
            path = docRef.path
            docRef.update(
                mapOf(
                    "aiEnabled" to enabled,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun setTyping(chat: ChatRoom, isTyping: Boolean) {
        val myName = auth.currentUser?.displayName?.takeIf { it.isNotBlank() } ?: "Member"
        setTyping(
            chatId = chat.id,
            memberUids = chat.memberUids,
            displayName = myName,
            isTyping = isTyping
        )
    }

    suspend fun setTyping(
        chatId: String,
        memberUids: List<String>,
        displayName: String,
        isTyping: Boolean,
        ttlMs: Long = TYPING_TTL_MS
    ) {
        val uid = auth.currentUser?.uid ?: return
        if (chatId.isBlank() || uid !in memberUids) return
        val safeMembers = memberUids.distinct().take(50)
        val safeName = displayName.trim().ifBlank { "Member" }.take(60)
        val expiresAtMs = if (isTyping) {
            System.currentTimeMillis() + ttlMs.coerceAtLeast(3_000L)
        } else {
            0L
        }
        val typingRef = db.collection("chats").document(chatId).collection("typing").document(uid)
        try {
            try {
                typingRef.update(
                    mapOf(
                        "displayName" to safeName,
                        "typing" to isTyping,
                        "expiresAtMs" to expiresAtMs,
                        "memberUids" to safeMembers,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            } catch (e: FirebaseFirestoreException) {
                if (e.code == FirebaseFirestoreException.Code.NOT_FOUND && isTyping) {
                    typingRef.set(
                        mapOf(
                            "userId" to uid,
                            "displayName" to safeName,
                            "typing" to true,
                            "expiresAtMs" to expiresAtMs,
                            "memberUids" to safeMembers,
                            "createdAt" to FieldValue.serverTimestamp(),
                            "updatedAt" to FieldValue.serverTimestamp()
                        )
                    ).await()
                } else {
                    throw e
                }
            }
        } catch (e: CancellationException) {
            throw e
        } catch (_: Exception) {
        }

        try {
            val arrayOp = if (isTyping) FieldValue.arrayUnion(uid) else FieldValue.arrayRemove(uid)
            db.collection("chats").document(chatId).update(
                mapOf(
                    "typingUids" to arrayOp,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
        } catch (e: CancellationException) {
            throw e
        } catch (_: Exception) {
        }
    }

    suspend fun setDisappearingMessages(chat: ChatRoom, hours: Long): Result<Unit> {
        var path = "chats/${chat.id}"
        return try {
            requireUserId()
            val clamped = hours.coerceIn(0L, 2160L)
            val docRef = db.collection("chats").document(chat.id)
            path = docRef.path
            docRef.update(
                mapOf(
                    "disappearingHours" to clamped,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun sendMessage(
        chat: ChatRoom,
        senderDisplayName: String,
        kind: MessageKind,
        text: String,
        audioBase64: String? = null,
        audioDurationMs: Long? = null,
        waveformPeaks: List<Long>? = null,
        imageBase64: String? = null,
        replyTo: ChatMessage? = null
    ): Result<String> {
        var path = "chats/${chat.id}/messages"
        return try {
            val uid = requireUserId()
            require(chat.id.isNotBlank()) { "Chat ID cannot be blank" }
            val cleanText = text.trim().take(4000)
            require(cleanText.isNotEmpty() || !audioBase64.isNullOrBlank() || !imageBase64.isNullOrBlank()) {
                "Message cannot be empty"
            }

            val memberList = (if (uid in chat.memberUids) chat.memberUids else chat.memberUids + uid)
                .distinct()
                .take(50)
            val msgRef = db.collection("chats").document(chat.id).collection("messages").document()
            path = msgRef.path
            val safeSenderName = senderDisplayName.trim().ifBlank { "Member" }.take(60)
            val expiresAtMs = if (chat.disappearingHours > 0L) {
                System.currentTimeMillis() + chat.disappearingHours * 3600L * 1000L
            } else {
                null
            }

            val msgPayload = mutableMapOf<String, Any?>(
                "chatId" to chat.id,
                "senderId" to uid,
                "senderName" to safeSenderName,
                "messageKind" to kind.name,
                "text" to cleanText,
                "audioBase64" to audioBase64?.take(450000),
                "audioDurationMs" to audioDurationMs?.coerceIn(0L, 180000L),
                "waveformPeaks" to waveformPeaks?.take(64),
                "imageBase64" to imageBase64?.take(450000),
                "replyToMessageId" to replyTo?.id?.takeIf { it.isNotBlank() }?.take(128),
                "replyToSenderName" to replyTo?.senderName?.takeIf { it.isNotBlank() }?.take(60),
                "replyToPreview" to replyTo?.text?.takeIf { it.isNotBlank() }?.take(160),
                "expiresAtMs" to expiresAtMs,
                "memberUids" to memberList,
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            ).filterValues { it != null }

            msgRef.set(msgPayload).await()

            val preview = when (kind) {
                MessageKind.VOICE_NOTE -> "🎤 Voice message (${((audioDurationMs ?: 0L) / 1000L)}s)"
                MessageKind.IMAGE -> if (cleanText.isNotBlank()) "📷 $cleanText" else "📷 Photo"
                MessageKind.AI_BENNIE -> "✨ Mr. Bennie: $cleanText"
                MessageKind.CALL_EVENT -> "📞 $cleanText"
                MessageKind.TEXT -> {
                    val sticker = BatBukSticker.parseStickerTag(cleanText)
                    if (sticker != null) "${sticker.emoji} Sticker: ${sticker.label}" else cleanText
                }
            }.take(300)

            db.collection("chats").document(chat.id).update(
                mapOf(
                    "lastMessageText" to preview,
                    "lastMessageSenderName" to safeSenderName,
                    "lastMessageKind" to kind.name,
                    "lastMessageAt" to FieldValue.serverTimestamp(),
                    "typingUids" to FieldValue.arrayRemove(uid),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()

            try {
                db.collection("chats").document(chat.id)
                    .collection("typing").document(uid)
                    .update(
                        mapOf(
                            "typing" to false,
                            "expiresAtMs" to 0L,
                            "updatedAt" to FieldValue.serverTimestamp()
                        )
                    ).await()
            } catch (e: CancellationException) {
                throw e
            } catch (_: Exception) {
            }

            Result.success(msgRef.id)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun deleteMessage(chatId: String, messageId: String): Result<Unit> {
        var path = "chats/$chatId/messages/$messageId"
        return try {
            requireUserId()
            val docRef = db.collection("chats").document(chatId).collection("messages").document(messageId)
            path = docRef.path
            docRef.delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path)
            Result.failure(e)
        }
    }

    suspend fun createCommunity(
        name: String,
        description: String,
        iconEmoji: String
    ): Result<String> {
        var path = "communities"
        return try {
            val uid = requireUserId()
            val cleanName = name.trim().take(80)
            require(cleanName.length >= 2) { "Community name must be at least 2 characters." }
            val myName = auth.currentUser?.displayName?.takeIf { it.isNotBlank() } ?: "Admin"
            val commRef = db.collection("communities").document()
            val announcementChatRef = db.collection("chats").document()
            path = commRef.path

            val commPayload = mapOf(
                "name" to cleanName,
                "description" to description.trim().take(300),
                "iconEmoji" to iconEmoji.ifBlank { "🌐" }.take(16),
                "ownerId" to uid,
                "announcementChatId" to announcementChatRef.id,
                "memberUids" to listOf(uid),
                "discoverable" to true,
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            commRef.set(commPayload).await()

            val announcementPayload = mapOf(
                "chatType" to ChatType.GROUP.name,
                "title" to "$cleanName Announcements".take(80),
                "description" to "Official announcements for $cleanName".take(300),
                "avatarEmoji" to "📢",
                "communityId" to commRef.id,
                "publicGroup" to true,
                "announcementOnly" to true,
                "aiEnabled" to true,
                "createdBy" to uid,
                "memberUids" to listOf(uid),
                "adminUids" to listOf(uid),
                "lastMessageText" to "Welcome to $cleanName!",
                "lastMessageSenderName" to myName.take(60),
                "lastMessageKind" to MessageKind.TEXT.name,
                "lastMessageAt" to FieldValue.serverTimestamp(),
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            announcementChatRef.set(announcementPayload).await()

            Result.success(commRef.id)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun joinCommunity(community: Community): Result<Unit> {
        var path = "communities/${community.id}"
        return try {
            val uid = requireUserId()
            if (uid !in community.memberUids) {
                val updated = (community.memberUids + uid).distinct().take(50)
                db.collection("communities").document(community.id).update(
                    mapOf(
                        "memberUids" to updated,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun postStory(
        authorName: String,
        authorPhotoUrl: String?,
        kind: StoryKind,
        caption: String,
        backgroundHex: String,
        imageBase64: String? = null,
        videoBase64: String? = null,
        audience: AudienceVisibility = AudienceVisibility.EVERYONE,
        allowedViewerUids: List<String> = emptyList()
    ): Result<Unit> {
        var path = "stories"
        return try {
            val uid = requireUserId()
            val cleanCaption = caption.trim().take(500)
            require(
                cleanCaption.isNotEmpty() ||
                    !imageBase64.isNullOrBlank() ||
                    !videoBase64.isNullOrBlank()
            ) {
                "Story needs a caption, photo, or video."
            }
            val storyRef = db.collection("stories").document()
            path = storyRef.path
            val expiresAtMs = System.currentTimeMillis() + 24L * 3600L * 1000L
            val payload = mutableMapOf<String, Any?>(
                "authorId" to uid,
                "authorName" to authorName.trim().ifBlank { "Member" }.take(60),
                "authorPhotoUrl" to authorPhotoUrl?.take(500),
                "storyKind" to kind.name,
                "caption" to cleanCaption,
                "backgroundHex" to backgroundHex.ifBlank { "#0B6E5B" }.take(16),
                "imageBase64" to imageBase64?.take(450000),
                "videoBase64" to videoBase64?.take(450000),
                "audience" to audience.name,
                "allowedViewerUids" to allowedViewerUids.distinct().take(100),
                "likedByUids" to emptyList<String>(),
                "expiresAtMs" to expiresAtMs,
                "active" to true,
                "viewerUids" to emptyList<String>(),
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            ).filterValues { it != null }
            storyRef.set(payload).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun markStoryViewed(story: StoryPost): Result<Unit> {
        var path = "stories/${story.id}"
        return try {
            val uid = requireUserId()
            if (uid == story.authorId || uid in story.viewerUids || !story.active) {
                return Result.success(Unit)
            }
            val updated = (story.viewerUids + uid).distinct().take(50)
            db.collection("stories").document(story.id).update(
                mapOf(
                    "viewerUids" to updated,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun toggleLikeStory(story: StoryPost): Result<Boolean> {
        var path = "stories/${story.id}"
        return try {
            val uid = requireUserId()
            val liked = uid !in story.likedByUids
            val updated = if (liked) {
                (story.likedByUids + uid).distinct().take(100)
            } else {
                story.likedByUids.filterNot { it == uid }
            }
            db.collection("stories").document(story.id).update(
                mapOf(
                    "likedByUids" to updated,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(liked)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun postNote(
        authorName: String,
        authorPhotoUrl: String?,
        text: String,
        emoji: String,
        audience: AudienceVisibility,
        allowedViewerUids: List<String>
    ): Result<Unit> {
        var path = "notes"
        return try {
            val uid = requireUserId()
            val cleanText = text.trim().take(60)
            require(cleanText.isNotEmpty()) { "Note cannot be empty." }
            val noteRef = db.collection("notes").document(uid)
            path = noteRef.path
            val expiresAtMs = System.currentTimeMillis() + 24L * 3600L * 1000L
            val existing = noteRef.get().await()
            val safeName = authorName.trim().ifBlank { "Member" }.take(60)
            val safeEmoji = emoji.ifBlank { "💭" }.take(16)
            val safeAllowed = allowedViewerUids.distinct().take(100)
            if (existing.exists()) {
                val updates = mutableMapOf<String, Any?>(
                    "authorName" to safeName,
                    "authorPhotoUrl" to authorPhotoUrl?.take(500),
                    "text" to cleanText,
                    "emoji" to safeEmoji,
                    "audience" to audience.name,
                    "allowedViewerUids" to safeAllowed,
                    "expiresAtMs" to expiresAtMs,
                    "updatedAt" to FieldValue.serverTimestamp()
                ).filterValues { it != null }
                noteRef.update(updates).await()
            } else {
                val payload = mutableMapOf<String, Any?>(
                    "authorId" to uid,
                    "authorName" to safeName,
                    "authorPhotoUrl" to authorPhotoUrl?.take(500),
                    "text" to cleanText,
                    "emoji" to safeEmoji,
                    "audience" to audience.name,
                    "allowedViewerUids" to safeAllowed,
                    "expiresAtMs" to expiresAtMs,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                ).filterValues { it != null }
                noteRef.set(payload).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    suspend fun deleteMyNote(): Result<Unit> {
        var path = "notes"
        return try {
            val uid = requireUserId()
            val noteRef = db.collection("notes").document(uid)
            path = noteRef.path
            noteRef.delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path)
            Result.failure(e)
        }
    }

    suspend fun startCall(
        calleeId: String,
        calleeName: String,
        callType: CallType,
        chatId: String? = null
    ): Result<CallSession> {
        var path = "calls"
        return try {
            val uid = requireUserId()
            val callerName = auth.currentUser?.displayName?.takeIf { it.isNotBlank() } ?: "You"
            val callRef = db.collection("calls").document()
            path = callRef.path
            val participants = listOf(uid, calleeId).distinct().take(50)
            val status = if (AiAssistant.isAiCallId(calleeId)) CallStatus.CONNECTED else CallStatus.RINGING
            val payload = mutableMapOf<String, Any?>(
                "callerId" to uid,
                "callerName" to callerName.take(60),
                "calleeId" to calleeId.take(128),
                "calleeName" to calleeName.trim().ifBlank { "Contact" }.take(60),
                "chatId" to chatId?.takeIf { it.isNotBlank() }?.take(128),
                "callType" to callType.name,
                "status" to status.name,
                "participantUids" to participants,
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            ).filterValues { it != null }
            callRef.set(payload).await()
            Result.success(
                CallSession(
                    id = callRef.id,
                    callerId = uid,
                    callerName = callerName,
                    calleeId = calleeId,
                    calleeName = calleeName,
                    chatId = chatId,
                    callType = callType.name,
                    status = status.name,
                    participantUids = participants
                )
            )
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun updateCallStatus(callId: String, newStatus: CallStatus): Result<Unit> {
        var path = "calls/$callId"
        return try {
            requireUserId()
            val docRef = db.collection("calls").document(callId)
            path = docRef.path
            docRef.update(
                mapOf(
                    "status" to newStatus.name,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    companion object {
        const val MR_BENNIE_CALL_ID = "mr_bennie_ai"
        const val TYPING_TTL_MS = 7_000L
    }
}
