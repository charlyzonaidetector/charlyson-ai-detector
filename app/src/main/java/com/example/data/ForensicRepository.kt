package com.example.data

import android.content.Context
import com.example.R
import com.example.model.AppLanguage
import com.example.model.CommunityWarning
import com.example.model.ForensicAnalysisResult
import com.example.model.HumanReviewTicket
import com.example.model.ScanRecord
import com.example.model.UserProfile
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.Query
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.TimeZone

class ForensicRepository(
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

    private fun todayUtc(): String {
        val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.US)
        sdf.timeZone = TimeZone.getTimeZone("UTC")
        return sdf.format(Date())
    }

    fun observeUserProfile(userId: String): Flow<UserProfile?> = flow {
        val path = "users/$userId"
        emitAll(
            db.collection("users").document(userId)
                .snapshots()
                .map { snapshot ->
                    snapshot.toObject(UserProfile::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                }
                .catch { error ->
                    val fsError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (fsError == null && error is CancellationException) throw error
                    val ex = fsError ?: (error as? Exception)
                    if (ex != null && auth.currentUser?.uid == userId) {
                        handleFirestoreError(ex, OperationType.GET, path)
                    }
                    throw error
                }
        )
    }

    fun observeScanHistory(userId: String): Flow<List<ScanRecord>> = flow {
        val path = "users/$userId/scans"
        emitAll(
            db.collection("users").document(userId).collection("scans")
                .orderBy("createdAt", Query.Direction.DESCENDING)
                .limit(50)
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(ScanRecord::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                }
                .catch { error ->
                    val fsError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (fsError == null && error is CancellationException) throw error
                    val ex = fsError ?: (error as? Exception)
                    if (ex != null && auth.currentUser?.uid == userId) {
                        handleFirestoreError(ex, OperationType.LIST, path)
                    }
                    throw error
                }
        )
    }

    fun observeCommunityWarnings(userId: String): Flow<List<CommunityWarning>> = flow {
        val path = "community_warnings"
        emitAll(
            db.collection(path)
                .whereEqualTo("isPublicWarning", true)
                .limit(50)
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(CommunityWarning::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedByDescending { it.reportCount }
                }
                .catch { error ->
                    val fsError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (fsError == null && error is CancellationException) throw error
                    val ex = fsError ?: (error as? Exception)
                    if (ex != null && auth.currentUser?.uid == userId) {
                        handleFirestoreError(ex, OperationType.LIST, path)
                    }
                    throw error
                }
        )
    }

    fun observeHumanReviews(userId: String): Flow<List<HumanReviewTicket>> = flow {
        val path = "users/$userId/human_reviews"
        emitAll(
            db.collection("users").document(userId).collection("human_reviews")
                .orderBy("createdAt", Query.Direction.DESCENDING)
                .limit(20)
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(HumanReviewTicket::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                }
                .catch { error ->
                    val fsError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (fsError == null && error is CancellationException) throw error
                    val ex = fsError ?: (error as? Exception)
                    if (ex != null && auth.currentUser?.uid == userId) {
                        handleFirestoreError(ex, OperationType.LIST, path)
                    }
                    throw error
                }
        )
    }

    suspend fun ensureUserProfile(defaultDisplayName: String): Result<UserProfile> {
        var path = "users"
        return try {
            val uid = requireUserId()
            val docRef = db.collection("users").document(uid)
            path = docRef.path
            val existing = docRef.get().await()
            if (existing.exists()) {
                val parsed = existing.toObject(UserProfile::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                if (parsed != null) return Result.success(parsed)
            }
            val safeName = defaultDisplayName.trim().ifBlank { "Charlyzon User" }.take(80)
            val today = todayUtc()
            val payload = mapOf(
                "userId" to uid,
                "displayName" to safeName,
                "phoneNumber" to "",
                "region" to "Kenya",
                "language" to AppLanguage.EN.code,
                "dailyChecksUsed" to 0L,
                "lastCheckDay" to today,
                "testUnlimitedEnabled" to false,
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            docRef.set(payload).await()
            Result.success(
                UserProfile(
                    id = uid,
                    userId = uid,
                    displayName = safeName,
                    region = "Kenya",
                    language = AppLanguage.EN.code,
                    dailyChecksUsed = 0L,
                    lastCheckDay = today,
                    testUnlimitedEnabled = false
                )
            )
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    suspend fun updateProfilePreferences(
        language: AppLanguage? = null,
        region: String? = null,
        phoneNumber: String? = null,
        testUnlimitedEnabled: Boolean? = null
    ): Result<Unit> {
        var path = "users"
        return try {
            val uid = requireUserId()
            val docRef = db.collection("users").document(uid)
            path = docRef.path
            val updates = mutableMapOf<String, Any>(
                "updatedAt" to FieldValue.serverTimestamp()
            )
            if (language != null) updates["language"] = language.code
            if (region != null && region.trim().length in 2..60) updates["region"] = region.trim()
            if (phoneNumber != null) updates["phoneNumber"] = phoneNumber.trim().take(30)
            if (testUnlimitedEnabled != null) updates["testUnlimitedEnabled"] = testUnlimitedEnabled
            docRef.update(updates).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun incrementDailyCheckUsage(currentProfile: UserProfile?): Result<Unit> {
        var path = "users"
        return try {
            val uid = requireUserId()
            val docRef = db.collection("users").document(uid)
            path = docRef.path
            val today = todayUtc()
            val nextCount = if (currentProfile?.lastCheckDay == today) {
                (currentProfile.dailyChecksUsed + 1L).coerceAtMost(1000L)
            } else {
                1L
            }
            docRef.update(
                mapOf(
                    "dailyChecksUsed" to nextCount,
                    "lastCheckDay" to today,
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

    suspend fun lookupCommunityWarningByHash(contentHash: String): CommunityWarning? {
        val warningId = warningDocId(contentHash)
        val path = "community_warnings/$warningId"
        return try {
            requireUserId()
            val snap = db.collection("community_warnings").document(warningId).get().await()
            if (snap.exists()) {
                snap.toObject(CommunityWarning::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
            } else null
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.GET, path)
            null
        }
    }

    suspend fun saveScanResult(result: ForensicAnalysisResult): Result<String> {
        var path = "users/unauthenticated/scans"
        return try {
            val uid = requireUserId()
            val docRef = db.collection("users").document(uid).collection("scans").document()
            path = docRef.path
            val payload = mapOf(
                "userId" to uid,
                "contentHash" to result.contentHash.take(128).ifBlank { "00000000" },
                "mediaType" to result.mediaType.wireValue,
                "inputLabel" to result.inputLabel.take(160).ifBlank { "Checked item" },
                "verdict" to result.verdict.wireValue,
                "aiProbability" to result.aiProbability.toLong().coerceIn(0L, 100L),
                "confidenceScore" to result.confidenceScore.toLong().coerceIn(0L, 100L),
                "reasons" to result.reasons.take(12),
                "africanSignsMatched" to result.africanSignsMatched.take(36),
                "metadataSummary" to result.metadataSummary.take(800),
                "watermarkStatus" to result.watermarkStatus.take(240),
                "language" to result.language.code,
                "reportedWrong" to false,
                "humanReviewRequested" to false,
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

    suspend fun deleteAllUserScans(): Result<Int> {
        var path = "users/unauthenticated/scans"
        return try {
            val uid = requireUserId()
            val colRef = db.collection("users").document(uid).collection("scans")
            path = colRef.path
            var deletedCount = 0
            while (true) {
                val snap = colRef.limit(200).get().await()
                if (snap.isEmpty) break
                val batch = db.batch()
                snap.documents.forEach { batch.delete(it.reference) }
                batch.commit().await()
                deletedCount += snap.size()
                if (snap.size() < 200) break
            }
            Result.success(deletedCount)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path)
            Result.failure(e)
        }
    }

    suspend fun flagScanAndRequestHumanReview(
        scanId: String,
        contentHash: String,
        reason: String
    ): Result<Unit> {
        var path = "users/unauthenticated/scans/$scanId"
        return try {
            val uid = requireUserId()
            require(scanId.isNotBlank()) { "Scan ID missing" }
            val safeReason = reason.trim().ifBlank { "User flagged verdict for human specialist review" }.take(500)
            if (safeReason.length < 3) throw IllegalArgumentException("Reason too short")

            val scanRef = db.collection("users").document(uid).collection("scans").document(scanId)
            path = scanRef.path
            scanRef.update(
                mapOf(
                    "reportedWrong" to true,
                    "humanReviewRequested" to true,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()

            val reviewRef = db.collection("users").document(uid).collection("human_reviews").document()
            path = reviewRef.path
            reviewRef.set(
                mapOf(
                    "userId" to uid,
                    "scanId" to scanId,
                    "contentHash" to contentHash.take(128).ifBlank { "00000000" },
                    "reason" to safeReason,
                    "status" to "PENDING",
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    suspend fun reportScamToCommunity(
        contentHash: String,
        scamCategory: String,
        country: String,
        title: String,
        summary: String
    ): Result<Unit> {
        val docId = warningDocId(contentHash)
        val path = "community_warnings/$docId"
        return try {
            val uid = requireUserId()
            val docRef = db.collection("community_warnings").document(docId)
            val snap = docRef.get().await()
            if (snap.exists()) {
                val existingCount = (snap.getLong("reportCount") ?: 1L)
                docRef.update(
                    mapOf(
                        "reportCount" to (existingCount + 1L),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            } else {
                val validCategory = if (scamCategory in setOf(
                        "FAKE_MPESA", "FAKE_JOB", "FAKE_LOAN", "FAKE_GIVEAWAY",
                        "FAKE_NEWS", "FAKE_PASTOR", "FAKE_CELEBRITY", "AI_DEEPFAKE"
                    )
                ) scamCategory else "AI_DEEPFAKE"

                val safeCountry = country.trim().ifBlank { "Global" }.take(60)
                val safeTitle = title.trim().ifBlank { "Reported Scam Alert" }.take(120)
                val safeSummary = summary.trim().ifBlank { "Flagged by Charlyzon community members." }.take(400)

                docRef.set(
                    mapOf(
                        "userId" to uid,
                        "contentHash" to contentHash.take(128).ifBlank { "00000000" },
                        "scamCategory" to validCategory,
                        "country" to safeCountry,
                        "title" to if (safeTitle.length >= 3) safeTitle else "Scam Alert",
                        "summary" to if (safeSummary.length >= 5) safeSummary else "Community flagged scam.",
                        "reportCount" to 1L,
                        "isPublicWarning" to true,
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    private fun warningDocId(contentHash: String): String {
        val cleaned = contentHash.replace(Regex("[^a-zA-Z0-9_\\-]"), "").take(48)
        return "warn_${cleaned.ifBlank { "unknown" }}"
    }
}
