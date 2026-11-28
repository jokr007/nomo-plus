package com.example.data

import android.content.Context
import com.example.R
import com.google.firebase.Firebase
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

class GrowthRepository(
    private val db: FirebaseFirestore,
    private val auth: FirebaseAuth = Firebase.auth
) {
    constructor(context: Context) : this(
        FirebaseFirestore.getInstance(
            context.applicationContext.getString(R.string.firestore_database_id)
        )
    )

    private fun isLocalFallback(userId: String? = null): Boolean {
        return auth.currentUser == null || userId == LocalStudioFallbackStore.LOCAL_STUDIO_USER_ID
    }

    private fun requireUserId(): String {
        return auth.currentUser?.uid
            ?: throw IllegalStateException("يرجى تسجيل الدخول باستخدام حساب Google أولاً.")
    }

    // Observe the user's Firestore points wallet & protection settings at /users/{userId}
    fun observeUserPointsWallet(userId: String): Flow<UserPointsWallet> = flow {
        require(userId.isNotBlank()) { "User ID must not be blank" }
        if (isLocalFallback(userId)) {
            emitAll(LocalStudioFallbackStore.observeWallet())
            return@flow
        }
        val path = "users/$userId"
        emitAll(
            db.collection("users").document(userId)
                .snapshots()
                .map { snapshot ->
                    if (snapshot.exists()) {
                        snapshot.toObject(
                            UserPointsWallet::class.java,
                            DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                        ) ?: UserPointsWallet(id = userId, userId = userId)
                    } else {
                        UserPointsWallet(id = userId, userId = userId)
                    }
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val exceptionToLog = firestoreError ?: (error as? Exception)
                    if (exceptionToLog != null && auth.currentUser?.uid == userId) {
                        handleFirestoreError(exceptionToLog, OperationType.GET, path)
                    }
                    throw error
                }
        )
    }

    // Ensure the user's points wallet document exists in Firestore with anti-bot protection flags
    suspend fun ensureUserPointsWalletInitialized(): Result<UserPointsWallet> {
        if (isLocalFallback()) {
            return Result.success(LocalStudioFallbackStore.getWallet())
        }
        var docPath = "users/${auth.currentUser?.uid ?: "unauthenticated"}"
        return try {
            val uid = requireUserId()
            val docRef = db.collection("users").document(uid)
            docPath = docRef.path

            val snapshot = docRef.get().await()
            val generatedCode = buildReferralCode(uid)
            if (!snapshot.exists()) {
                val initialPayload = mapOf(
                    "userId" to uid,
                    "pointsBalance" to 1500L,
                    "totalPointsEarned" to 1500L,
                    "totalPointsSpent" to 0L,
                    "videosWatchedCount" to 0L,
                    "channelsFollowedCount" to 0L,
                    "likesGivenCount" to 0L,
                    "humanVerifiedCount" to 1L,
                    "antiBotShieldActive" to true,
                    "gradualDeliveryActive" to true,
                    "accountLockActive" to true,
                    "referralCode" to generatedCode,
                    "referredByCode" to "",
                    "referralsCount" to 0L,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                docRef.set(initialPayload).await()
                registerReferralCodeIfNeeded(uid, generatedCode)
                Result.success(UserPointsWallet(id = uid, userId = uid, referralCode = generatedCode))
            } else {
                val existing = snapshot.toObject(
                    UserPointsWallet::class.java,
                    DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                ) ?: UserPointsWallet(id = uid, userId = uid)
                val finalCode = existing.referralCode.ifBlank { generatedCode }
                if (existing.referralCode.isBlank()) {
                    docRef.update(
                        mapOf(
                            "referralCode" to finalCode,
                            "updatedAt" to FieldValue.serverTimestamp()
                        )
                    ).await()
                }
                registerReferralCodeIfNeeded(uid, finalCode)
                Result.success(existing.copy(referralCode = finalCode))
            }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, docPath)
            Result.failure(e)
        }
    }

    // Earn points by watching a video and write balance + counter to Firestore
    suspend fun earnPointsByWatchingVideo(
        platform: SocialPlatform,
        videoTitle: String,
        rewardPoints: Long,
        bonusViewsGained: Long = 240L
    ): Result<Long> {
        if (isLocalFallback()) {
            return LocalStudioFallbackStore.earnPointsByWatchingVideo(
                platform = platform,
                videoTitle = videoTitle,
                rewardPoints = rewardPoints,
                bonusViewsGained = bonusViewsGained
            )
        }
        var docPath = "users/${auth.currentUser?.uid ?: "unauthenticated"}"
        return try {
            val uid = requireUserId()
            val boundedReward = rewardPoints.coerceIn(1L, 50_000L)
            val walletRef = db.collection("users").document(uid)
            docPath = walletRef.path

            val snapshot = walletRef.get().await()
            val newBalance: Long
            if (!snapshot.exists()) {
                newBalance = (1500L + boundedReward).coerceIn(0L, 100_000_000L)
                walletRef.set(
                    mapOf(
                        "userId" to uid,
                        "pointsBalance" to newBalance,
                        "totalPointsEarned" to newBalance,
                        "totalPointsSpent" to 0L,
                        "videosWatchedCount" to 1L,
                        "channelsFollowedCount" to 0L,
                        "likesGivenCount" to 0L,
                        "humanVerifiedCount" to 1L,
                        "antiBotShieldActive" to true,
                        "gradualDeliveryActive" to true,
                        "accountLockActive" to true,
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            } else {
                val currentBalance = (snapshot.getLong("pointsBalance") ?: 1500L).coerceAtLeast(0L)
                val currentEarned = (snapshot.getLong("totalPointsEarned") ?: 1500L).coerceAtLeast(0L)
                val currentVideos = (snapshot.getLong("videosWatchedCount") ?: 0L).coerceAtLeast(0L)
                newBalance = (currentBalance + boundedReward).coerceIn(0L, 100_000_000L)
                val newEarned = (currentEarned + boundedReward).coerceIn(0L, 100_000_000L)
                val newVideos = (currentVideos + 1L).coerceIn(0L, 10_000_000L)

                walletRef.update(
                    mapOf(
                        "pointsBalance" to newBalance,
                        "totalPointsEarned" to newEarned,
                        "videosWatchedCount" to newVideos,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }

            val logRef = db.collection("users").document(uid).collection("boost_logs").document()
            logRef.set(
                mapOf(
                    "userId" to uid,
                    "platform" to platform.name,
                    "actionTitle" to "مكافأة مشاهدة فيديو: ${videoTitle.trim().take(80)}",
                    "pointsDelta" to boundedReward,
                    "viewsGained" to bonusViewsGained.coerceIn(0L, 1_000_000L),
                    "followersGained" to 12L,
                    "createdAt" to FieldValue.serverTimestamp()
                )
            ).await()

            Result.success(newBalance)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, docPath)
            Result.failure(e)
        }
    }

    // Earn points by following/subscribing to a channel and write balance + counter to Firestore
    suspend fun earnPointsByFollowingChannel(
        platform: SocialPlatform,
        channelName: String,
        rewardPoints: Long,
        bonusFollowersGained: Long = 35L
    ): Result<Long> {
        if (isLocalFallback()) {
            return LocalStudioFallbackStore.earnPointsByFollowingChannel(
                platform = platform,
                channelName = channelName,
                rewardPoints = rewardPoints,
                bonusFollowersGained = bonusFollowersGained
            )
        }
        var docPath = "users/${auth.currentUser?.uid ?: "unauthenticated"}"
        return try {
            val uid = requireUserId()
            val boundedReward = rewardPoints.coerceIn(1L, 50_000L)
            val walletRef = db.collection("users").document(uid)
            docPath = walletRef.path

            val snapshot = walletRef.get().await()
            val newBalance: Long
            if (!snapshot.exists()) {
                newBalance = (1500L + boundedReward).coerceIn(0L, 100_000_000L)
                walletRef.set(
                    mapOf(
                        "userId" to uid,
                        "pointsBalance" to newBalance,
                        "totalPointsEarned" to newBalance,
                        "totalPointsSpent" to 0L,
                        "videosWatchedCount" to 0L,
                        "channelsFollowedCount" to 1L,
                        "likesGivenCount" to 0L,
                        "humanVerifiedCount" to 1L,
                        "antiBotShieldActive" to true,
                        "gradualDeliveryActive" to true,
                        "accountLockActive" to true,
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            } else {
                val currentBalance = (snapshot.getLong("pointsBalance") ?: 1500L).coerceAtLeast(0L)
                val currentEarned = (snapshot.getLong("totalPointsEarned") ?: 1500L).coerceAtLeast(0L)
                val currentFollowed = (snapshot.getLong("channelsFollowedCount") ?: 0L).coerceAtLeast(0L)
                newBalance = (currentBalance + boundedReward).coerceIn(0L, 100_000_000L)
                val newEarned = (currentEarned + boundedReward).coerceIn(0L, 100_000_000L)
                val newFollowed = (currentFollowed + 1L).coerceIn(0L, 10_000_000L)

                walletRef.update(
                    mapOf(
                        "pointsBalance" to newBalance,
                        "totalPointsEarned" to newEarned,
                        "channelsFollowedCount" to newFollowed,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }

            val logRef = db.collection("users").document(uid).collection("boost_logs").document()
            logRef.set(
                mapOf(
                    "userId" to uid,
                    "platform" to platform.name,
                    "actionTitle" to "مكافأة اشتراك ومتابعة: ${channelName.trim().take(80)}",
                    "pointsDelta" to boundedReward,
                    "viewsGained" to 140L,
                    "followersGained" to bonusFollowersGained.coerceIn(0L, 1_000_000L),
                    "createdAt" to FieldValue.serverTimestamp()
                )
            ).await()

            Result.success(newBalance)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, docPath)
            Result.failure(e)
        }
    }

    // Earn points by liking content and write balance + counter to Firestore
    suspend fun earnPointsByLikingContent(
        platform: SocialPlatform,
        contentTitle: String,
        rewardPoints: Long,
        bonusViewsGained: Long = 180L
    ): Result<Long> {
        if (isLocalFallback()) {
            return LocalStudioFallbackStore.earnPointsByLikingContent(
                platform = platform,
                contentTitle = contentTitle,
                rewardPoints = rewardPoints,
                bonusViewsGained = bonusViewsGained
            )
        }
        var docPath = "users/${auth.currentUser?.uid ?: "unauthenticated"}"
        return try {
            val uid = requireUserId()
            val boundedReward = rewardPoints.coerceIn(1L, 50_000L)
            val walletRef = db.collection("users").document(uid)
            docPath = walletRef.path

            val snapshot = walletRef.get().await()
            val newBalance: Long
            if (!snapshot.exists()) {
                newBalance = (1500L + boundedReward).coerceIn(0L, 100_000_000L)
                walletRef.set(
                    mapOf(
                        "userId" to uid,
                        "pointsBalance" to newBalance,
                        "totalPointsEarned" to newBalance,
                        "totalPointsSpent" to 0L,
                        "videosWatchedCount" to 0L,
                        "channelsFollowedCount" to 0L,
                        "likesGivenCount" to 1L,
                        "humanVerifiedCount" to 1L,
                        "antiBotShieldActive" to true,
                        "gradualDeliveryActive" to true,
                        "accountLockActive" to true,
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            } else {
                val currentBalance = (snapshot.getLong("pointsBalance") ?: 1500L).coerceAtLeast(0L)
                val currentEarned = (snapshot.getLong("totalPointsEarned") ?: 1500L).coerceAtLeast(0L)
                val currentLikes = (snapshot.getLong("likesGivenCount") ?: 0L).coerceAtLeast(0L)
                newBalance = (currentBalance + boundedReward).coerceIn(0L, 100_000_000L)
                val newEarned = (currentEarned + boundedReward).coerceIn(0L, 100_000_000L)
                val newLikes = (currentLikes + 1L).coerceIn(0L, 10_000_000L)

                walletRef.update(
                    mapOf(
                        "pointsBalance" to newBalance,
                        "totalPointsEarned" to newEarned,
                        "likesGivenCount" to newLikes,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }

            val logRef = db.collection("users").document(uid).collection("boost_logs").document()
            logRef.set(
                mapOf(
                    "userId" to uid,
                    "platform" to platform.name,
                    "actionTitle" to "مكافأة لايك وتفاعل: ${contentTitle.trim().take(80)}",
                    "pointsDelta" to boundedReward,
                    "viewsGained" to bonusViewsGained.coerceIn(0L, 1_000_000L),
                    "followersGained" to 18L,
                    "createdAt" to FieldValue.serverTimestamp()
                )
            ).await()

            Result.success(newBalance)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, docPath)
            Result.failure(e)
        }
    }

    // Complete Anti-Bot Human Verification Challenge and reward security bonus points
    suspend fun completeHumanAntiBotVerification(rewardPoints: Long = 120L): Result<Long> {
        if (isLocalFallback()) {
            return LocalStudioFallbackStore.completeHumanAntiBotVerification(rewardPoints)
        }
        var docPath = "users/${auth.currentUser?.uid ?: "unauthenticated"}"
        return try {
            val uid = requireUserId()
            val boundedReward = rewardPoints.coerceIn(1L, 10_000L)
            val walletRef = db.collection("users").document(uid)
            docPath = walletRef.path

            val snapshot = walletRef.get().await()
            val newBalance: Long
            if (!snapshot.exists()) {
                newBalance = (1500L + boundedReward).coerceIn(0L, 100_000_000L)
                walletRef.set(
                    mapOf(
                        "userId" to uid,
                        "pointsBalance" to newBalance,
                        "totalPointsEarned" to newBalance,
                        "totalPointsSpent" to 0L,
                        "videosWatchedCount" to 0L,
                        "channelsFollowedCount" to 0L,
                        "likesGivenCount" to 0L,
                        "humanVerifiedCount" to 1L,
                        "antiBotShieldActive" to true,
                        "gradualDeliveryActive" to true,
                        "accountLockActive" to true,
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            } else {
                val currentBalance = (snapshot.getLong("pointsBalance") ?: 1500L).coerceAtLeast(0L)
                val currentEarned = (snapshot.getLong("totalPointsEarned") ?: 1500L).coerceAtLeast(0L)
                val currentVerified = (snapshot.getLong("humanVerifiedCount") ?: 1L).coerceAtLeast(0L)
                newBalance = (currentBalance + boundedReward).coerceIn(0L, 100_000_000L)
                val newEarned = (currentEarned + boundedReward).coerceIn(0L, 100_000_000L)
                val newVerified = (currentVerified + 1L).coerceIn(0L, 10_000_000L)

                walletRef.update(
                    mapOf(
                        "pointsBalance" to newBalance,
                        "totalPointsEarned" to newEarned,
                        "humanVerifiedCount" to newVerified,
                        "antiBotShieldActive" to true,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }

            val logRef = db.collection("users").document(uid).collection("boost_logs").document()
            logRef.set(
                mapOf(
                    "userId" to uid,
                    "platform" to SocialPlatform.YOUTUBE.name,
                    "actionTitle" to "اجتياز فحص الحماية من البوتات وتأمين الحساب",
                    "pointsDelta" to boundedReward,
                    "viewsGained" to 90L,
                    "followersGained" to 10L,
                    "createdAt" to FieldValue.serverTimestamp()
                )
            ).await()

            Result.success(newBalance)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, docPath)
            Result.failure(e)
        }
    }

    // Update subscriber account protection toggles in Firestore
    suspend fun updateAccountProtectionSettings(
        antiBotShieldActive: Boolean,
        gradualDeliveryActive: Boolean,
        accountLockActive: Boolean
    ): Result<Unit> {
        if (isLocalFallback()) {
            return LocalStudioFallbackStore.updateAccountProtectionSettings(
                antiBotShieldActive = antiBotShieldActive,
                gradualDeliveryActive = gradualDeliveryActive,
                accountLockActive = accountLockActive
            )
        }
        var docPath = "users/${auth.currentUser?.uid ?: "unauthenticated"}"
        return try {
            val uid = requireUserId()
            val walletRef = db.collection("users").document(uid)
            docPath = walletRef.path

            val snapshot = walletRef.get().await()
            if (!snapshot.exists()) {
                walletRef.set(
                    mapOf(
                        "userId" to uid,
                        "pointsBalance" to 1500L,
                        "totalPointsEarned" to 1500L,
                        "totalPointsSpent" to 0L,
                        "videosWatchedCount" to 0L,
                        "channelsFollowedCount" to 0L,
                        "likesGivenCount" to 0L,
                        "humanVerifiedCount" to 1L,
                        "antiBotShieldActive" to antiBotShieldActive,
                        "gradualDeliveryActive" to gradualDeliveryActive,
                        "accountLockActive" to accountLockActive,
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            } else {
                walletRef.update(
                    mapOf(
                        "antiBotShieldActive" to antiBotShieldActive,
                        "gradualDeliveryActive" to gradualDeliveryActive,
                        "accountLockActive" to accountLockActive,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, docPath)
            Result.failure(e)
        }
    }

    // Spend points from the user's Firestore wallet when boosting a campaign, channel, or paid package
    suspend fun spendPointsFromWallet(
        pointsToSpend: Long,
        reasonTitle: String,
        platform: SocialPlatform
    ): Result<Long> {
        if (isLocalFallback()) {
            return LocalStudioFallbackStore.spendPointsFromWallet(pointsToSpend)
        }
        var docPath = "users/${auth.currentUser?.uid ?: "unauthenticated"}"
        return try {
            val uid = requireUserId()
            val cost = pointsToSpend.coerceIn(1L, 50_000L)
            val walletRef = db.collection("users").document(uid)
            docPath = walletRef.path

            val snapshot = walletRef.get().await()
            val newBalance: Long
            if (!snapshot.exists()) {
                val initialBalance = 1500L
                require(initialBalance >= cost) {
                    "رصيد النقاط غير كافٍ. شاهد فيديو أو سجل لايك أو اشترك بقناة لكسب نقاط إضافية."
                }
                newBalance = (initialBalance - cost).coerceIn(0L, 100_000_000L)
                walletRef.set(
                    mapOf(
                        "userId" to uid,
                        "pointsBalance" to newBalance,
                        "totalPointsEarned" to initialBalance,
                        "totalPointsSpent" to cost,
                        "videosWatchedCount" to 0L,
                        "channelsFollowedCount" to 0L,
                        "likesGivenCount" to 0L,
                        "humanVerifiedCount" to 1L,
                        "antiBotShieldActive" to true,
                        "gradualDeliveryActive" to true,
                        "accountLockActive" to true,
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            } else {
                val currentBalance = (snapshot.getLong("pointsBalance") ?: 1500L).coerceAtLeast(0L)
                val currentSpent = (snapshot.getLong("totalPointsSpent") ?: 0L).coerceAtLeast(0L)
                require(currentBalance >= cost) {
                    "رصيد النقاط الحالي ($currentBalance نقطة) أقل من تكلفة الباقة ($cost نقطة). اكسب نقاطاً من تبويب كسب النقاط!"
                }
                newBalance = (currentBalance - cost).coerceIn(0L, 100_000_000L)
                val newSpent = (currentSpent + cost).coerceIn(0L, 100_000_000L)

                walletRef.update(
                    mapOf(
                        "pointsBalance" to newBalance,
                        "totalPointsSpent" to newSpent,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }

            Result.success(newBalance)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, docPath)
            Result.failure(e)
        }
    }

    // Observe Support Tickets at /users/{userId}/support_tickets
    fun observeSupportTickets(userId: String): Flow<List<SupportTicket>> = flow {
        require(userId.isNotBlank()) { "User ID must not be blank" }
        if (isLocalFallback(userId)) {
            emitAll(LocalStudioFallbackStore.observeSupportTickets())
            return@flow
        }
        val path = "users/$userId/support_tickets"
        emitAll(
            db.collection("users").document(userId).collection("support_tickets")
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(
                        SupportTicket::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    ).sortedByDescending { it.createdAt?.seconds ?: 0L }
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val exceptionToLog = firestoreError ?: (error as? Exception)
                    if (exceptionToLog != null && auth.currentUser?.uid == userId) {
                        handleFirestoreError(exceptionToLog, OperationType.LIST, path)
                    }
                    throw error
                }
        )
    }

    suspend fun submitSupportTicket(
        category: String,
        subject: String,
        message: String,
        contactInfo: String
    ): Result<Unit> {
        if (isLocalFallback()) {
            return LocalStudioFallbackStore.submitSupportTicket(
                category = category,
                subject = subject,
                message = message,
                contactInfo = contactInfo
            )
        }
        var docPath = "users/${auth.currentUser?.uid ?: "unauthenticated"}/support_tickets"
        return try {
            val uid = requireUserId()
            val cleanCategory = category.trim().ifBlank { "حماية حسابات المشتركين" }.take(60)
            val cleanSubject = subject.trim().take(120)
            val cleanMessage = message.trim().take(600)
            val cleanContact = contactInfo.trim().ifBlank { auth.currentUser?.email ?: "حساب Google المرتبط" }.take(120)

            require(cleanSubject.length >= 2) { "عنوان الرسالة يجب أن يكون حرفين على الأقل." }
            require(cleanMessage.length >= 4) { "تفاصيل الرسالة يجب أن تكون 4 أحرف على الأقل." }

            val docRef = db.collection("users").document(uid).collection("support_tickets").document()
            docPath = docRef.path

            val payload = mapOf(
                "userId" to uid,
                "category" to cleanCategory,
                "subject" to cleanSubject,
                "message" to cleanMessage,
                "contactInfo" to cleanContact,
                "status" to "OPEN",
                "createdAt" to FieldValue.serverTimestamp()
            )
            docRef.set(payload).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun deleteSupportTicket(ticketId: String): Result<Unit> {
        if (isLocalFallback()) {
            return LocalStudioFallbackStore.deleteSupportTicket(ticketId)
        }
        var docPath = "users/${auth.currentUser?.uid ?: "unauthenticated"}/support_tickets/$ticketId"
        return try {
            val uid = requireUserId()
            require(ticketId.isNotBlank()) { "معرف التذكرة غير صالح." }
            val docRef = db.collection("users").document(uid)
                .collection("support_tickets").document(ticketId)
            docPath = docRef.path
            docRef.delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, docPath)
            Result.failure(e)
        }
    }

    fun observeCampaigns(userId: String): Flow<List<GrowthCampaign>> = flow {
        require(userId.isNotBlank()) { "User ID must not be blank" }
        if (isLocalFallback(userId)) {
            emitAll(LocalStudioFallbackStore.observeCampaigns())
            return@flow
        }
        val path = "users/$userId/campaigns"
        emitAll(
            db.collection("users").document(userId).collection("campaigns")
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(
                        GrowthCampaign::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    ).sortedByDescending { it.createdAt?.seconds ?: 0L }
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val exceptionToLog = firestoreError ?: (error as? Exception)
                    if (exceptionToLog != null && auth.currentUser?.uid == userId) {
                        handleFirestoreError(exceptionToLog, OperationType.LIST, path)
                    }
                    throw error
                }
        )
    }

    fun observeChannels(userId: String): Flow<List<SocialChannel>> = flow {
        require(userId.isNotBlank()) { "User ID must not be blank" }
        if (isLocalFallback(userId)) {
            emitAll(LocalStudioFallbackStore.observeChannels())
            return@flow
        }
        val path = "users/$userId/channels"
        emitAll(
            db.collection("users").document(userId).collection("channels")
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(
                        SocialChannel::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    ).sortedByDescending { it.followersCount }
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val exceptionToLog = firestoreError ?: (error as? Exception)
                    if (exceptionToLog != null && auth.currentUser?.uid == userId) {
                        handleFirestoreError(exceptionToLog, OperationType.LIST, path)
                    }
                    throw error
                }
        )
    }

    fun observeBoostLogs(userId: String): Flow<List<BoostActionLog>> = flow {
        require(userId.isNotBlank()) { "User ID must not be blank" }
        if (isLocalFallback(userId)) {
            emitAll(LocalStudioFallbackStore.observeBoostLogs())
            return@flow
        }
        val path = "users/$userId/boost_logs"
        emitAll(
            db.collection("users").document(userId).collection("boost_logs")
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(
                        BoostActionLog::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    ).sortedByDescending { it.createdAt?.seconds ?: 0L }
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val exceptionToLog = firestoreError ?: (error as? Exception)
                    if (exceptionToLog != null && auth.currentUser?.uid == userId) {
                        handleFirestoreError(exceptionToLog, OperationType.LIST, path)
                    }
                    throw error
                }
        )
    }

    suspend fun createCampaign(
        platform: SocialPlatform,
        goalType: GoalType,
        title: String,
        targetUrl: String,
        category: String,
        targetCount: Long,
        initialPointsAllocated: Long,
        hashtags: String?
    ): Result<Unit> {
        if (isLocalFallback()) {
            return LocalStudioFallbackStore.createCampaign(
                platform = platform,
                goalType = goalType,
                title = title,
                targetUrl = targetUrl,
                category = category,
                targetCount = targetCount,
                initialPointsAllocated = initialPointsAllocated,
                hashtags = hashtags
            )
        }
        var docPath = "users/${auth.currentUser?.uid ?: "unauthenticated"}/campaigns"
        return try {
            val uid = requireUserId()
            val cleanTitle = title.trim().take(120)
            val cleanUrl = targetUrl.trim().take(300)
            val cleanCategory = category.trim().ifBlank { "تقنية ومراجعات" }.take(60)
            val boundedTarget = targetCount.coerceIn(10L, 1_000_000L)
            val boundedPoints = initialPointsAllocated.coerceIn(0L, 1_000_000L)
            val cleanHashtags = hashtags?.trim()?.take(300)?.takeIf { it.isNotEmpty() }

            require(cleanTitle.length >= 2) { "عنوان الحملة يجب أن يكون حرفين على الأقل." }
            require(cleanUrl.length >= 3) { "رابط الفيديو أو المعرف يجب أن يكون 3 أحرف على الأقل." }

            val docRef = db.collection("users").document(uid).collection("campaigns").document()
            docPath = docRef.path

            val payload = mutableMapOf<String, Any>(
                "userId" to uid,
                "platform" to platform.name,
                "goalType" to goalType.name,
                "title" to cleanTitle,
                "targetUrl" to cleanUrl,
                "category" to cleanCategory,
                "targetCount" to boundedTarget,
                "currentCount" to 0L,
                "boostPointsAllocated" to boundedPoints,
                "status" to CampaignStatus.ACTIVE.name,
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            if (cleanHashtags != null) {
                payload["hashtags"] = cleanHashtags
            }

            docRef.set(payload).await()

            // Also publish to shared /public_campaigns/{campaignId} so all other participants can see and complete it for real +1 increments
            val taskType = when (goalType) {
                GoalType.VIEWS, GoalType.WATCH_TIME -> EarnTaskType.WATCH_VIDEO
                GoalType.SUBSCRIBERS, GoalType.FOLLOWERS -> EarnTaskType.FOLLOW_CHANNEL
                GoalType.LIKES -> EarnTaskType.LIKE_CONTENT
            }
            val rewardPerAction = when (taskType) {
                EarnTaskType.WATCH_VIDEO -> 150L
                EarnTaskType.FOLLOW_CHANNEL -> 200L
                EarnTaskType.LIKE_CONTENT -> 135L
            }
            val ownerDisplayName = (auth.currentUser?.displayName?.takeIf { it.isNotBlank() } ?: "صانع محتوى").take(80)
            val publicRef = db.collection("public_campaigns").document(docRef.id)
            publicRef.set(
                mapOf(
                    "ownerId" to uid,
                    "ownerName" to ownerDisplayName,
                    "platform" to platform.name,
                    "taskType" to taskType.name,
                    "title" to cleanTitle,
                    "targetUrl" to cleanUrl,
                    "rewardPoints" to rewardPerAction,
                    "targetCount" to boundedTarget,
                    "currentCount" to 0L,
                    "status" to CampaignStatus.ACTIVE.name,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()

            val logRef = db.collection("users").document(uid).collection("boost_logs").document()
            val logPayload = mapOf(
                "userId" to uid,
                "platform" to platform.name,
                "actionTitle" to "إطلاق حملة محمية: ${cleanTitle.take(80)}",
                "pointsDelta" to 50L,
                "viewsGained" to if (goalType == GoalType.VIEWS || goalType == GoalType.WATCH_TIME) 85L else 25L,
                "followersGained" to if (goalType == GoalType.FOLLOWERS || goalType == GoalType.SUBSCRIBERS) 15L else 5L,
                "createdAt" to FieldValue.serverTimestamp()
            )
            logRef.set(logPayload).await()

            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun boostCampaignProgress(
        campaign: GrowthCampaign,
        addedCount: Long,
        pointsAdded: Long
    ): Result<Unit> {
        if (isLocalFallback()) {
            return LocalStudioFallbackStore.boostCampaignProgress(
                campaign = campaign,
                addedCount = addedCount,
                pointsAdded = pointsAdded
            )
        }
        var docPath = "users/${auth.currentUser?.uid ?: "unauthenticated"}/campaigns/${campaign.id}"
        return try {
            val uid = requireUserId()
            require(campaign.id.isNotBlank()) { "معرف الحملة غير صالح." }
            require(campaign.status != CampaignStatus.COMPLETED.name) {
                "هذه الحملة مكتملة بالفعل ولا يمكن تعديلها؛ يمكنك إطلاق حملة جديدة."
            }

            val newCount = (campaign.currentCount + addedCount.coerceAtLeast(1L))
                .coerceIn(0L, 1_000_000L)
            val newPoints = (campaign.boostPointsAllocated + pointsAdded.coerceAtLeast(0L))
                .coerceIn(0L, 1_000_000L)
            val newStatus = if (newCount >= campaign.targetCount) {
                CampaignStatus.COMPLETED.name
            } else {
                CampaignStatus.ACTIVE.name
            }

            val docRef = db.collection("users").document(uid)
                .collection("campaigns").document(campaign.id)
            docPath = docRef.path

            docRef.update(
                mapOf(
                    "currentCount" to newCount,
                    "boostPointsAllocated" to newPoints,
                    "status" to newStatus,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()

            val goal = campaign.goalTypeEnum
            val viewsDelta = if (goal == GoalType.VIEWS || goal == GoalType.WATCH_TIME || goal == GoalType.LIKES) {
                addedCount.coerceIn(1L, 1_000_000L)
            } else {
                (addedCount * 3L).coerceIn(1L, 1_000_000L)
            }
            val followersDelta = if (goal == GoalType.FOLLOWERS || goal == GoalType.SUBSCRIBERS) {
                addedCount.coerceIn(1L, 1_000_000L)
            } else {
                (addedCount / 6L).coerceIn(1L, 1_000_000L)
            }

            val logRef = db.collection("users").document(uid).collection("boost_logs").document()
            logRef.set(
                mapOf(
                    "userId" to uid,
                    "platform" to campaign.platformEnum.name,
                    "actionTitle" to "دفعة تزويد لحملة: ${campaign.title.take(75)}",
                    "pointsDelta" to -pointsAdded.coerceIn(0L, 100_000L),
                    "viewsGained" to viewsDelta,
                    "followersGained" to followersDelta,
                    "createdAt" to FieldValue.serverTimestamp()
                )
            ).await()

            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun toggleCampaignPause(campaign: GrowthCampaign): Result<Unit> {
        if (isLocalFallback()) {
            return LocalStudioFallbackStore.toggleCampaignPause(campaign)
        }
        var docPath = "users/${auth.currentUser?.uid ?: "unauthenticated"}/campaigns/${campaign.id}"
        return try {
            val uid = requireUserId()
            require(campaign.id.isNotBlank()) { "معرف الحملة غير صالح." }
            require(campaign.status != CampaignStatus.COMPLETED.name) {
                "الحملة المكتملة لا يمكن إيقافها أو تعديل حالتها."
            }

            val nextStatus = if (campaign.status == CampaignStatus.PAUSED.name) {
                CampaignStatus.ACTIVE.name
            } else {
                CampaignStatus.PAUSED.name
            }

            val docRef = db.collection("users").document(uid)
                .collection("campaigns").document(campaign.id)
            docPath = docRef.path

            docRef.update(
                mapOf(
                    "currentCount" to campaign.currentCount,
                    "boostPointsAllocated" to campaign.boostPointsAllocated,
                    "status" to nextStatus,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun deleteCampaign(campaignId: String): Result<Unit> {
        if (isLocalFallback()) {
            return LocalStudioFallbackStore.deleteCampaign(campaignId)
        }
        var docPath = "users/${auth.currentUser?.uid ?: "unauthenticated"}/campaigns/$campaignId"
        return try {
            val uid = requireUserId()
            require(campaignId.isNotBlank()) { "معرف الحملة غير صالح." }
            val docRef = db.collection("users").document(uid)
                .collection("campaigns").document(campaignId)
            docPath = docRef.path
            docRef.delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, docPath)
            Result.failure(e)
        }
    }

    suspend fun addChannel(
        platform: SocialPlatform,
        channelName: String,
        handleOrUrl: String,
        followersCount: Long,
        totalViewsCount: Long,
        targetFollowers: Long,
        niche: String,
        optimizationScore: Long = 82L
    ): Result<Unit> {
        if (isLocalFallback()) {
            return LocalStudioFallbackStore.addChannel(
                platform = platform,
                channelName = channelName,
                handleOrUrl = handleOrUrl,
                followersCount = followersCount,
                totalViewsCount = totalViewsCount,
                targetFollowers = targetFollowers,
                niche = niche,
                optimizationScore = optimizationScore
            )
        }
        var docPath = "users/${auth.currentUser?.uid ?: "unauthenticated"}/channels"
        return try {
            val uid = requireUserId()
            val cleanName = channelName.trim().take(100)
            val cleanHandle = handleOrUrl.trim().take(300)
            val cleanNiche = niche.trim().ifBlank { "صناعة محتوى" }.take(60)

            require(cleanName.length >= 2) { "اسم القناة أو الحساب يجب أن يكون حرفين على الأقل." }
            require(cleanHandle.length >= 2) { "معرف الحساب أو الرابط يجب أن يكون حرفين على الأقل." }

            val docRef = db.collection("users").document(uid).collection("channels").document()
            docPath = docRef.path

            val payload = mapOf(
                "userId" to uid,
                "platform" to platform.name,
                "channelName" to cleanName,
                "handleOrUrl" to cleanHandle,
                "followersCount" to followersCount.coerceIn(0L, 100_000_000L),
                "totalViewsCount" to totalViewsCount.coerceIn(0L, 1_000_000_000L),
                "targetFollowers" to targetFollowers.coerceIn(10L, 100_000_000L),
                "niche" to cleanNiche,
                "optimizationScore" to optimizationScore.coerceIn(0L, 100L),
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            docRef.set(payload).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun boostChannelMetrics(
        channel: SocialChannel,
        addedFollowers: Long,
        addedViews: Long
    ): Result<Unit> {
        if (isLocalFallback()) {
            return LocalStudioFallbackStore.boostChannelMetrics(
                channel = channel,
                addedFollowers = addedFollowers,
                addedViews = addedViews
            )
        }
        var docPath = "users/${auth.currentUser?.uid ?: "unauthenticated"}/channels/${channel.id}"
        return try {
            val uid = requireUserId()
            require(channel.id.isNotBlank()) { "معرف القناة غير صالح." }
            val docRef = db.collection("users").document(uid)
                .collection("channels").document(channel.id)
            docPath = docRef.path

            val nextFollowers = (channel.followersCount + addedFollowers.coerceAtLeast(1L))
                .coerceIn(0L, 100_000_000L)
            val nextViews = (channel.totalViewsCount + addedViews.coerceAtLeast(1L))
                .coerceIn(0L, 1_000_000_000L)
            val nextScore = (channel.optimizationScore + 3L).coerceIn(0L, 100L)

            docRef.update(
                mapOf(
                    "channelName" to channel.channelName,
                    "handleOrUrl" to channel.handleOrUrl,
                    "followersCount" to nextFollowers,
                    "totalViewsCount" to nextViews,
                    "targetFollowers" to channel.targetFollowers,
                    "niche" to channel.niche,
                    "optimizationScore" to nextScore,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()

            val logRef = db.collection("users").document(uid).collection("boost_logs").document()
            logRef.set(
                mapOf(
                    "userId" to uid,
                    "platform" to channel.platformEnum.name,
                    "actionTitle" to "ترقية وتزويد قناة: ${channel.channelName.take(80)}",
                    "pointsDelta" to -100L,
                    "viewsGained" to addedViews.coerceIn(0L, 1_000_000L),
                    "followersGained" to addedFollowers.coerceIn(0L, 1_000_000L),
                    "createdAt" to FieldValue.serverTimestamp()
                )
            ).await()

            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun deleteChannel(channelId: String): Result<Unit> {
        if (isLocalFallback()) {
            return LocalStudioFallbackStore.deleteChannel(channelId)
        }
        var docPath = "users/${auth.currentUser?.uid ?: "unauthenticated"}/channels/$channelId"
        return try {
            val uid = requireUserId()
            require(channelId.isNotBlank()) { "معرف القناة غير صالح." }
            val docRef = db.collection("users").document(uid)
                .collection("channels").document(channelId)
            docPath = docRef.path
            docRef.delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, docPath)
            Result.failure(e)
        }
    }

    suspend fun seedStarterKit(): Result<Unit> {
        if (isLocalFallback()) {
            return LocalStudioFallbackStore.seedStarterKit()
        }
        var docPath = "users/${auth.currentUser?.uid ?: "unauthenticated"}/campaigns"
        return try {
            val uid = requireUserId()

            val walletRef = db.collection("users").document(uid)
            docPath = walletRef.path
            val walletSnap = walletRef.get().await()
            if (!walletSnap.exists()) {
                walletRef.set(
                    mapOf(
                        "userId" to uid,
                        "pointsBalance" to 2500L,
                        "totalPointsEarned" to 2500L,
                        "totalPointsSpent" to 0L,
                        "videosWatchedCount" to 3L,
                        "channelsFollowedCount" to 2L,
                        "likesGivenCount" to 4L,
                        "humanVerifiedCount" to 2L,
                        "antiBotShieldActive" to true,
                        "gradualDeliveryActive" to true,
                        "accountLockActive" to true,
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }

            val channelsCol = db.collection("users").document(uid).collection("channels")
            val ytChannelRef = channelsCol.document()
            docPath = ytChannelRef.path
            ytChannelRef.set(
                mapOf(
                    "userId" to uid,
                    "platform" to SocialPlatform.YOUTUBE.name,
                    "channelName" to "قناتي الرسمية على يوتيوب",
                    "handleOrUrl" to "https://youtube.com/@arab_creator_pro",
                    "followersCount" to 4250L,
                    "totalViewsCount" to 128400L,
                    "targetFollowers" to 10000L,
                    "niche" to "تقنية ومراجعات",
                    "optimizationScore" to 91L,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()

            val ttChannelRef = channelsCol.document()
            ttChannelRef.set(
                mapOf(
                    "userId" to uid,
                    "platform" to SocialPlatform.TIKTOK.name,
                    "channelName" to "حساب تيك توك الإبداعي",
                    "handleOrUrl" to "https://tiktok.com/@arab_creator_pro",
                    "followersCount" to 18900L,
                    "totalViewsCount" to 540000L,
                    "targetFollowers" to 50000L,
                    "niche" to "ترفيه وكوميديا",
                    "optimizationScore" to 88L,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()

            val igChannelRef = channelsCol.document()
            igChannelRef.set(
                mapOf(
                    "userId" to uid,
                    "platform" to SocialPlatform.INSTAGRAM.name,
                    "channelName" to "صفحة ريلز إنستغرام",
                    "handleOrUrl" to "https://instagram.com/arab_creator_pro",
                    "followersCount" to 9600L,
                    "totalViewsCount" to 215000L,
                    "targetFollowers" to 25000L,
                    "niche" to "فلوجات وسفر",
                    "optimizationScore" to 86L,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()

            val campCol = db.collection("users").document(uid).collection("campaigns")
            campCol.document().set(
                mapOf(
                    "userId" to uid,
                    "platform" to SocialPlatform.YOUTUBE.name,
                    "goalType" to GoalType.VIEWS.name,
                    "title" to "تزويد مشاهدات فيديو: أفضل 5 أدوات لصناع المحتوى 2026",
                    "targetUrl" to "https://youtube.com/watch?v=creator2026",
                    "category" to "تقنية ومراجعات",
                    "targetCount" to 10000L,
                    "currentCount" to 6450L,
                    "boostPointsAllocated" to 950L,
                    "status" to CampaignStatus.ACTIVE.name,
                    "hashtags" to "#يوتيوب #مشاهدات_يوتيوب #صناع_المحتوى #ترند",
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()

            campCol.document().set(
                mapOf(
                    "userId" to uid,
                    "platform" to SocialPlatform.TIKTOK.name,
                    "goalType" to GoalType.FOLLOWERS.name,
                    "title" to "حملة تزويد متابعين تيك توك وتصدر صفحة For You",
                    "targetUrl" to "https://tiktok.com/@arab_creator_pro",
                    "category" to "ترفيه وكوميديا",
                    "targetCount" to 5000L,
                    "currentCount" to 3120L,
                    "boostPointsAllocated" to 720L,
                    "status" to CampaignStatus.ACTIVE.name,
                    "hashtags" to "#تيك_توك #اكسبلور #fyp #متابعين",
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()

            campCol.document().set(
                mapOf(
                    "userId" to uid,
                    "platform" to SocialPlatform.INSTAGRAM.name,
                    "goalType" to GoalType.LIKES.name,
                    "title" to "رفع لايكات ومشاهدات ريلز إنستغرام التفاعلي إلى 25 ألف",
                    "targetUrl" to "https://instagram.com/reel/C9xGrowth",
                    "category" to "فلوجات وسفر",
                    "targetCount" to 25000L,
                    "currentCount" to 14800L,
                    "boostPointsAllocated" to 1100L,
                    "status" to CampaignStatus.ACTIVE.name,
                    "hashtags" to "#انستغرام #ريلز #اكسبلور_فولو #مشاهدات",
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()

            val logsCol = db.collection("users").document(uid).collection("boost_logs")
            logsCol.document().set(
                mapOf(
                    "userId" to uid,
                    "platform" to SocialPlatform.YOUTUBE.name,
                    "actionTitle" to "تفعيل حزمة الانطلاق الذهبية مع درع حماية المشتركين",
                    "pointsDelta" to 1000L,
                    "viewsGained" to 2450L,
                    "followersGained" to 310L,
                    "createdAt" to FieldValue.serverTimestamp()
                )
            ).await()

            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, docPath)
            Result.failure(e)
        }
    }

    private fun buildReferralCode(uid: String): String {
        val cleaned = uid.replace(Regex("[^A-Za-z0-9]"), "").uppercase()
        val suffix = cleaned.take(6).padEnd(6, '7')
        return "NOMO$suffix"
    }

    private suspend fun registerReferralCodeIfNeeded(uid: String, code: String) {
        try {
            val codeRef = db.collection("referral_codes").document(code)
            if (!codeRef.get().await().exists()) {
                codeRef.set(
                    mapOf(
                        "ownerId" to uid,
                        "code" to code,
                        "createdAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }
        } catch (_: Exception) {
            // Non-fatal if already registered
        }
    }

    // Observe the shared Public Campaigns Exchange Pool (/public_campaigns) visible to all users
    fun observePublicCampaigns(): Flow<List<PublicCampaign>> = flow {
        if (isLocalFallback()) {
            emitAll(LocalStudioFallbackStore.observePublicCampaigns())
            return@flow
        }
        val path = "public_campaigns"
        emitAll(
            db.collection("public_campaigns")
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(
                        PublicCampaign::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    )
                        .filter { it.status == CampaignStatus.ACTIVE.name }
                        .sortedByDescending { it.createdAt?.seconds ?: 0L }
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val exceptionToLog = firestoreError ?: (error as? Exception)
                    if (exceptionToLog != null) {
                        handleFirestoreError(exceptionToLog, OperationType.LIST, path)
                    }
                    throw error
                }
        )
    }

    // Observe immutable completed task IDs (/users/{userId}/completed_tasks) to prevent duplicate point farming
    fun observeCompletedTaskIds(userId: String): Flow<Set<String>> = flow {
        require(userId.isNotBlank()) { "User ID must not be blank" }
        if (isLocalFallback(userId)) {
            emitAll(LocalStudioFallbackStore.observeCompletedTaskIds())
            return@flow
        }
        val path = "users/$userId/completed_tasks"
        emitAll(
            db.collection("users").document(userId).collection("completed_tasks")
                .snapshots()
                .map { snapshot ->
                    snapshot.documents.map { it.id }.toSet()
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val exceptionToLog = firestoreError ?: (error as? Exception)
                    if (exceptionToLog != null && auth.currentUser?.uid == userId) {
                        handleFirestoreError(exceptionToLog, OperationType.LIST, path)
                    }
                    throw error
                }
        )
    }

    // Complete a real public campaign: enforces non-duplicate completion, increments public campaign by +1, and credits user's wallet
    suspend fun completePublicCampaignTask(campaign: PublicCampaign): Result<Long> {
        if (isLocalFallback()) {
            return LocalStudioFallbackStore.completePublicCampaignTask(campaign)
        }
        var docPath = "public_campaigns/${campaign.id}"
        return try {
            val uid = requireUserId()
            require(campaign.id.isNotBlank()) { "معرف الحملة غير صالح." }
            require(campaign.ownerId != uid) { "لا يمكنك كسب نقاط من حملتك الخاصة؛ شاركها ليراها الآخرون!" }
            require(campaign.status == CampaignStatus.ACTIVE.name) { "هذه الحملة مكتملة أو متوقفة حالياً." }

            val completedRef = db.collection("users").document(uid)
                .collection("completed_tasks").document(campaign.id)
            if (completedRef.get().await().exists()) {
                return Result.failure(IllegalStateException("لقد أكملت هذه المهمة مسبقاً ولا يمكن تكرار كسب النقاط عليها."))
            }

            // 1. Mark task as completed permanently for this user
            completedRef.set(
                mapOf(
                    "userId" to uid,
                    "campaignId" to campaign.id,
                    "platform" to campaign.platformEnum.name,
                    "taskType" to campaign.taskTypeEnum.name,
                    "rewardPoints" to campaign.rewardPoints.coerceIn(1L, 5000L),
                    "completedAt" to FieldValue.serverTimestamp()
                )
            ).await()

            // 2. Real +1 increment on the shared public campaign
            val publicRef = db.collection("public_campaigns").document(campaign.id)
            val freshSnap = publicRef.get().await()
            if (freshSnap.exists()) {
                val currentCount = (freshSnap.getLong("currentCount") ?: campaign.currentCount).coerceAtLeast(0L)
                val targetCount = (freshSnap.getLong("targetCount") ?: campaign.targetCount).coerceAtLeast(1L)
                val nextCount = currentCount + 1L
                val nextStatus = if (nextCount >= targetCount) CampaignStatus.COMPLETED.name else CampaignStatus.ACTIVE.name
                publicRef.update(
                    mapOf(
                        "currentCount" to nextCount,
                        "status" to nextStatus,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }

            // 3. Credit points to the user's Firestore wallet
            val walletRef = db.collection("users").document(uid)
            docPath = walletRef.path
            val walletSnap = walletRef.get().await()
            val boundedReward = campaign.rewardPoints.coerceIn(1L, 5000L)
            val newBalance: Long
            if (!walletSnap.exists()) {
                newBalance = 1500L + boundedReward
                walletRef.set(
                    mapOf(
                        "userId" to uid,
                        "pointsBalance" to newBalance,
                        "totalPointsEarned" to newBalance,
                        "totalPointsSpent" to 0L,
                        "videosWatchedCount" to if (campaign.taskTypeEnum == EarnTaskType.WATCH_VIDEO) 1L else 0L,
                        "channelsFollowedCount" to if (campaign.taskTypeEnum == EarnTaskType.FOLLOW_CHANNEL) 1L else 0L,
                        "likesGivenCount" to if (campaign.taskTypeEnum == EarnTaskType.LIKE_CONTENT) 1L else 0L,
                        "humanVerifiedCount" to 1L,
                        "antiBotShieldActive" to true,
                        "gradualDeliveryActive" to true,
                        "accountLockActive" to true,
                        "referralCode" to buildReferralCode(uid),
                        "referredByCode" to "",
                        "referralsCount" to 0L,
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            } else {
                val currentBalance = (walletSnap.getLong("pointsBalance") ?: 1500L).coerceAtLeast(0L)
                val currentEarned = (walletSnap.getLong("totalPointsEarned") ?: 1500L).coerceAtLeast(0L)
                newBalance = (currentBalance + boundedReward).coerceIn(0L, 100_000_000L)
                val newEarned = (currentEarned + boundedReward).coerceIn(0L, 100_000_000L)

                val updates = mutableMapOf<String, Any>(
                    "pointsBalance" to newBalance,
                    "totalPointsEarned" to newEarned,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                when (campaign.taskTypeEnum) {
                    EarnTaskType.WATCH_VIDEO -> {
                        val v = (walletSnap.getLong("videosWatchedCount") ?: 0L).coerceAtLeast(0L)
                        updates["videosWatchedCount"] = v + 1L
                    }
                    EarnTaskType.FOLLOW_CHANNEL -> {
                        val f = (walletSnap.getLong("channelsFollowedCount") ?: 0L).coerceAtLeast(0L)
                        updates["channelsFollowedCount"] = f + 1L
                    }
                    EarnTaskType.LIKE_CONTENT -> {
                        val l = (walletSnap.getLong("likesGivenCount") ?: 0L).coerceAtLeast(0L)
                        updates["likesGivenCount"] = l + 1L
                    }
                }
                walletRef.update(updates).await()
            }

            // 4. Audit log
            db.collection("users").document(uid).collection("boost_logs").document().set(
                mapOf(
                    "userId" to uid,
                    "platform" to campaign.platformEnum.name,
                    "actionTitle" to "تفاعل حقيقي (+1): ${campaign.title.take(75)}",
                    "pointsDelta" to boundedReward,
                    "viewsGained" to if (campaign.taskTypeEnum == EarnTaskType.WATCH_VIDEO) 1L else 0L,
                    "followersGained" to if (campaign.taskTypeEnum == EarnTaskType.FOLLOW_CHANNEL) 1L else 0L,
                    "createdAt" to FieldValue.serverTimestamp()
                )
            ).await()

            Result.success(newBalance)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, docPath)
            Result.failure(e)
        }
    }

    // Redeem a friend's referral code once for +300 bonus points
    suspend fun redeemReferralCode(rawCode: String): Result<Long> {
        if (isLocalFallback()) {
            return LocalStudioFallbackStore.redeemReferralCode(rawCode)
        }
        var docPath = "referral_codes"
        return try {
            val uid = requireUserId()
            val cleanCode = rawCode.trim().uppercase()
            require(cleanCode.length in 4..24) { "كود الدعوة غير صالح." }

            val codeSnap = db.collection("referral_codes").document(cleanCode).get().await()
            if (!codeSnap.exists()) {
                return Result.failure(IllegalArgumentException("كود الدعوة غير موجود؛ تأكد من كتابته بشكل صحيح."))
            }
            val ownerId = codeSnap.getString("ownerId") ?: ""
            require(ownerId.isNotBlank() && ownerId != uid) { "لا يمكنك استخدام كود الدعوة الخاص بك." }

            val walletRef = db.collection("users").document(uid)
            docPath = walletRef.path
            val walletSnap = walletRef.get().await()
            val alreadyReferred = walletSnap.getString("referredByCode").orEmpty()
            if (alreadyReferred.isNotBlank()) {
                return Result.failure(IllegalStateException("لقد استخدمت كود دعوة مسبقاً ($alreadyReferred)."))
            }

            val bonus = 300L
            val currentBalance = (walletSnap.getLong("pointsBalance") ?: 1500L).coerceAtLeast(0L)
            val currentEarned = (walletSnap.getLong("totalPointsEarned") ?: 1500L).coerceAtLeast(0L)
            val newBalance = (currentBalance + bonus).coerceIn(0L, 100_000_000L)

            walletRef.update(
                mapOf(
                    "pointsBalance" to newBalance,
                    "totalPointsEarned" to (currentEarned + bonus).coerceIn(0L, 100_000_000L),
                    "referredByCode" to cleanCode,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()

            db.collection("users").document(uid).collection("boost_logs").document().set(
                mapOf(
                    "userId" to uid,
                    "platform" to SocialPlatform.YOUTUBE.name,
                    "actionTitle" to "مكافأة تفعيل كود دعوة صديق ($cleanCode)",
                    "pointsDelta" to bonus,
                    "viewsGained" to 0L,
                    "followersGained" to 0L,
                    "createdAt" to FieldValue.serverTimestamp()
                )
            ).await()

            Result.success(newBalance)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, docPath)
            Result.failure(e)
        }
    }
}
