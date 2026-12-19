package com.example.viewmodel

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.core.NetworkMonitor
import com.example.core.NotificationHelper
import com.example.data.ForensicRepository
import com.example.data.OfflineQueueStore
import com.example.data.PolicyPreferences
import com.example.forensic.ForensicAiEngine
import com.example.forensic.GlobalPhoneDetector
import com.example.forensic.LocalMetadataExtractor
import com.example.forensic.PreparedForensicPayload
import com.example.model.AppLanguage
import com.example.model.CommunityWarning
import com.example.model.ForensicAnalysisResult
import com.example.model.ForensicVerdict
import com.example.model.HumanReviewTicket
import com.example.model.MediaScanType
import com.example.model.ScanRecord
import com.example.model.UserProfile
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.TimeZone

private const val TAG = "CharlyzonVM"
private const val STOP_TIMEOUT_MS = 5_000L
const val FREE_DAILY_CHECK_LIMIT = 5

sealed interface StreamState<out T> {
    data object Loading : StreamState<Nothing>
    data class Success<T>(val data: T) : StreamState<T>
    data class Error(val message: String) : StreamState<Nothing>
}

sealed interface ScanUiState {
    data object Idle : ScanUiState
    data class Checking(val mediaType: MediaScanType, val label: String) : ScanUiState
    data class ResultReady(
        val result: ForensicAnalysisResult,
        val savedScanId: String?,
        val reportedWrong: Boolean = false,
        val reportedToCommunity: Boolean = false
    ) : ScanUiState
    data class Error(val message: String) : ScanUiState
    data object LimitReached : ScanUiState
}

sealed interface BotReplyState {
    data object Idle : BotReplyState
    data object Generating : BotReplyState
    data class Ready(val reply: String) : BotReplyState
    data class Error(val message: String) : BotReplyState
}

data class HelperChatMessage(
    val id: String,
    val isUser: Boolean,
    val text: String,
    val questionContext: String = "",
    val isStreaming: Boolean = false,
    val escalateToAdmin: Boolean = false,
    val adminEmailOpened: Boolean = false,
    val isError: Boolean = false
)

private val backgroundScanScope = CoroutineScope(SupervisorJob() + Dispatchers.Default)

class CharlyzonViewModel(
    context: Context,
    private val repository: ForensicRepository,
    private val aiEngine: ForensicAiEngine,
    private val currentUserId: String?,
    initialDisplayName: String,
    initialLanguage: AppLanguage = AppLanguage.EN,
    initialSaveHistoryEnabled: Boolean = true,
    initialFreeChecksUsed: Int = 0
) : ViewModel() {

    private val appContext: Context = context.applicationContext

    val isSignedIn: Boolean get() = !currentUserId.isNullOrBlank()

    val isOnline: StateFlow<Boolean> = NetworkMonitor.observeIsOnline(appContext)
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS),
            initialValue = NetworkMonitor.isOnline(appContext)
        )

    val pendingOfflineSyncCount: StateFlow<Int> = OfflineQueueStore.observeEntries(appContext)
        .map { entries -> entries.count { !it.syncedToCloud } }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS),
            initialValue = 0
        )

    val userProfile: StateFlow<UserProfile?> = if (currentUserId.isNullOrBlank()) {
        MutableStateFlow<UserProfile?>(null).asStateFlow()
    } else {
        repository.observeUserProfile(currentUserId)
            .catch { error ->
                val fsError = generateSequence(error) { it.cause }
                    .filterIsInstance<FirebaseFirestoreException>()
                    .firstOrNull()
                if (fsError == null && error is CancellationException) throw error
                Log.w(TAG, "Error observing user profile", fsError ?: error)
                emit(null)
            }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS),
                initialValue = null
            )
    }

    private val _localHistory = MutableStateFlow<List<ScanRecord>>(emptyList())

    val scanHistoryState: StateFlow<StreamState<List<ScanRecord>>> = if (currentUserId.isNullOrBlank()) {
        combine(
            _localHistory,
            OfflineQueueStore.observeLocalScanRecords(appContext)
        ) { memRecords, offlineRecords ->
            StreamState.Success((memRecords + offlineRecords).distinctBy { it.id })
        }.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS),
            initialValue = StreamState.Success(emptyList())
        )
    } else {
        combine(
            repository.observeScanHistory(currentUserId)
                .map<List<ScanRecord>, StreamState<List<ScanRecord>>> { StreamState.Success(it) }
                .catch { error ->
                    val fsError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (fsError == null && error is CancellationException) throw error
                    val root = fsError ?: error
                    Log.w(TAG, "Error observing scan history", root)
                    emit(StreamState.Error(root.message ?: "Failed to load scan history"))
                },
            OfflineQueueStore.observeLocalScanRecords(appContext)
        ) { cloudState, offlineRecords ->
            when (cloudState) {
                is StreamState.Success -> {
                    val merged = (offlineRecords + cloudState.data).distinctBy { "${it.contentHash}_${it.inputLabel}" }
                    StreamState.Success(merged)
                }
                else -> cloudState
            }
        }.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS),
            initialValue = StreamState.Loading
        )
    }

    val communityWarningsState: StateFlow<StreamState<List<CommunityWarning>>> =
        if (currentUserId.isNullOrBlank()) {
            flowOf<StreamState<List<CommunityWarning>>>(StreamState.Success(emptyList()))
                .stateIn(
                    scope = viewModelScope,
                    started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS),
                    initialValue = StreamState.Success(emptyList())
                )
        } else {
            repository.observeCommunityWarnings(currentUserId)
                .map<List<CommunityWarning>, StreamState<List<CommunityWarning>>> { StreamState.Success(it) }
                .catch { error ->
                    val fsError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (fsError == null && error is CancellationException) throw error
                    val root = fsError ?: error
                    Log.w(TAG, "Error observing community warnings", root)
                    emit(StreamState.Error(root.message ?: "Failed to load community alerts"))
                }
                .stateIn(
                    scope = viewModelScope,
                    started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS),
                    initialValue = StreamState.Loading
                )
        }

    val humanReviewsState: StateFlow<StreamState<List<HumanReviewTicket>>> =
        if (currentUserId.isNullOrBlank()) {
            flowOf<StreamState<List<HumanReviewTicket>>>(StreamState.Success(emptyList()))
                .stateIn(
                    scope = viewModelScope,
                    started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS),
                    initialValue = StreamState.Success(emptyList())
                )
        } else {
            repository.observeHumanReviews(currentUserId)
                .map<List<HumanReviewTicket>, StreamState<List<HumanReviewTicket>>> { StreamState.Success(it) }
                .catch { error ->
                    val fsError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (fsError == null && error is CancellationException) throw error
                    val root = fsError ?: error
                    Log.w(TAG, "Error observing human reviews", root)
                    emit(StreamState.Error(root.message ?: "Failed to load human review tickets"))
                }
                .stateIn(
                    scope = viewModelScope,
                    started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS),
                    initialValue = StreamState.Loading
                )
        }

    private val _selectedLanguage = MutableStateFlow(initialLanguage)
    val selectedLanguage: StateFlow<AppLanguage> = _selectedLanguage.asStateFlow()

    private val _selectedRegion = MutableStateFlow("Kenya")
    val selectedRegion: StateFlow<String> = _selectedRegion.asStateFlow()

    private val _localTestUnlimited = MutableStateFlow(false)
    val localTestUnlimited: StateFlow<Boolean> = _localTestUnlimited.asStateFlow()

    private val _isProUnlocked = MutableStateFlow(false)
    val isProUnlocked: StateFlow<Boolean> = _isProUnlocked.asStateFlow()

    private val _showProBar = MutableStateFlow(false)
    val showProBar: StateFlow<Boolean> = _showProBar.asStateFlow()

    private val _saveHistoryEnabled = MutableStateFlow(initialSaveHistoryEnabled)
    val saveHistoryEnabled: StateFlow<Boolean> = _saveHistoryEnabled.asStateFlow()

    private val _localChecksToday = MutableStateFlow(initialFreeChecksUsed)
    val localChecksToday: StateFlow<Int> = _localChecksToday.asStateFlow()

    val remainingFreeChecks: StateFlow<Int> = combine(
        userProfile,
        _localChecksToday
    ) { profile, localUsed ->
        val today = todayUtc()
        val cloudUsed = if (profile != null && profile.lastCheckDay == today) {
            profile.dailyChecksUsed.toInt()
        } else {
            0
        }
        val effectiveUsed = maxOf(cloudUsed, localUsed)
        (FREE_DAILY_CHECK_LIMIT - effectiveUsed).coerceAtLeast(0)
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS),
        initialValue = (FREE_DAILY_CHECK_LIMIT - initialFreeChecksUsed).coerceAtLeast(0)
    )

    private val _scanState = MutableStateFlow<ScanUiState>(ScanUiState.Idle)
    val scanState: StateFlow<ScanUiState> = _scanState.asStateFlow()

    private val _botReplyState = MutableStateFlow<BotReplyState>(BotReplyState.Idle)
    val botReplyState: StateFlow<BotReplyState> = _botReplyState.asStateFlow()

    private val _helperChatMessages = MutableStateFlow(listOf(buildWelcomeMessage(initialLanguage)))
    val helperChatMessages: StateFlow<List<HelperChatMessage>> = _helperChatMessages.asStateFlow()

    private val _isHelperChatStreaming = MutableStateFlow(false)
    val isHelperChatStreaming: StateFlow<Boolean> = _isHelperChatStreaming.asStateFlow()

    private val _statusBanner = MutableStateFlow<String?>(null)
    val statusBanner: StateFlow<String?> = _statusBanner.asStateFlow()

    init {
        if (!currentUserId.isNullOrBlank()) {
            viewModelScope.launch {
                repository.ensureUserProfile(initialDisplayName).onSuccess { profile ->
                    _selectedLanguage.value = AppLanguage.fromCode(profile.language)
                    _selectedRegion.value = profile.region.ifBlank { "Kenya" }
                    _localTestUnlimited.value = profile.testUnlimitedEnabled
                }
            }
            viewModelScope.launch {
                userProfile.collect { profile ->
                    if (profile != null) {
                        _selectedLanguage.value = AppLanguage.fromCode(profile.language)
                        if (profile.region.isNotBlank()) _selectedRegion.value = profile.region
                        _localTestUnlimited.value = profile.testUnlimitedEnabled
                    }
                }
            }
            // Auto-sync queued offline scans whenever network comes back online
            viewModelScope.launch {
                isOnline.collect { online ->
                    if (online && _saveHistoryEnabled.value) {
                        val synced = OfflineQueueStore.flushPendingToCloud(appContext, repository)
                        if (synced > 0) {
                            NotificationHelper.showOfflineSyncedNotification(appContext, synced)
                            _statusBanner.value = "Online again! Synced $synced offline scan(s) to cloud."
                        }
                    }
                }
            }
        }
    }

    fun dismissBanner() {
        _statusBanner.value = null
    }

    fun resetScanToIdle() {
        _scanState.value = ScanUiState.Idle
    }

    fun setLanguage(language: AppLanguage) {
        _selectedLanguage.value = language
        if (_helperChatMessages.value.size == 1 && !_helperChatMessages.value.first().isUser) {
            _helperChatMessages.value = listOf(buildWelcomeMessage(language))
        }
        if (!currentUserId.isNullOrBlank()) {
            viewModelScope.launch {
                repository.updateProfilePreferences(language = language)
            }
        }
    }

    fun updateProfileSettings(region: String, phoneNumber: String, testUnlimited: Boolean) {
        _selectedRegion.value = region
        _localTestUnlimited.value = testUnlimited
        if (currentUserId.isNullOrBlank()) {
            _statusBanner.value = "Local settings updated. Sign in with Google to sync to cloud."
            return
        }
        viewModelScope.launch {
            repository.updateProfilePreferences(
                region = region,
                phoneNumber = phoneNumber,
                testUnlimitedEnabled = testUnlimited
            ).onSuccess {
                _statusBanner.value = "Profile & security settings saved."
            }.onFailure { err ->
                _statusBanner.value = err.localizedMessage ?: "Failed to save settings"
            }
        }
    }

    fun setProUnlocked(unlocked: Boolean) {
        _isProUnlocked.value = unlocked
        if (unlocked) {
            _showProBar.value = false
            if (_scanState.value is ScanUiState.LimitReached) {
                _scanState.value = ScanUiState.Idle
            }
        }
    }

    fun openProBar() {
        if (!_isProUnlocked.value) {
            _showProBar.value = true
        }
    }

    fun dismissProBar() {
        _showProBar.value = false
    }

    fun syncLocalFreeChecksUsed(used: Int) {
        if (used > _localChecksToday.value) {
            _localChecksToday.value = used
        }
    }

    private fun todayUtc(): String {
        val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.US).apply {
            timeZone = TimeZone.getTimeZone("UTC")
        }
        return sdf.format(Date())
    }

    fun syncSaveHistoryPreference(enabled: Boolean) {
        _saveHistoryEnabled.value = enabled
    }

    fun setSaveHistoryEnabled(
        enabled: Boolean,
        onComplete: (Boolean, String) -> Unit = { _, _ -> }
    ) {
        _saveHistoryEnabled.value = enabled
        if (!enabled) {
            deleteAllScanHistory(onComplete)
        } else {
            val msg = "Save History turned ON. Future scans will be saved."
            _statusBanner.value = msg
            onComplete(true, msg)
        }
    }

    fun deleteAllScanHistory(onComplete: (Boolean, String) -> Unit = { _, _ -> }) {
        viewModelScope.launch {
            _localHistory.value = emptyList()
            OfflineQueueStore.clearAll(appContext)
            if (currentUserId.isNullOrBlank()) {
                val msg = "Scan history deleted from this device."
                _statusBanner.value = msg
                onComplete(true, msg)
            } else {
                repository.deleteAllUserScans()
                    .onSuccess { deletedCount ->
                        val msg = if (deletedCount > 0) {
                            "Deleted $deletedCount saved scan(s) from your account and device."
                        } else {
                            "Scan history deleted."
                        }
                        _statusBanner.value = msg
                        onComplete(true, msg)
                    }
                    .onFailure { err ->
                        val msg = err.localizedMessage
                            ?: "Cleared device history, but could not delete cloud history right now."
                        _statusBanner.value = msg
                        onComplete(false, msg)
                    }
            }
        }
    }

    fun canRunCheckToday(): Boolean {
        if (_isProUnlocked.value) return true
        val profile = userProfile.value
        if (profile != null && profile.testUnlimitedEnabled) return true
        if (_localTestUnlimited.value) return true
        return remainingFreeChecksToday() > 0
    }

    fun remainingFreeChecksToday(): Int {
        val profile = userProfile.value
        val today = todayUtc()
        val cloudUsed = if (profile != null && profile.lastCheckDay == today) {
            profile.dailyChecksUsed.toInt()
        } else {
            0
        }
        val effectiveUsed = maxOf(cloudUsed, _localChecksToday.value)
        return (FREE_DAILY_CHECK_LIMIT - effectiveUsed).coerceAtLeast(0)
    }

    fun analyzeAnyPickedUri(context: Context, uri: Uri) {
        val mime = context.contentResolver.getType(uri).orEmpty().lowercase(Locale.ROOT)
        val path = uri.toString().lowercase(Locale.ROOT)
        val detectedType = when {
            mime.startsWith("image/") || path.endsWith(".jpg") || path.endsWith(".jpeg") || path.endsWith(".png") || path.endsWith(".webp") ->
                MediaScanType.PHOTO
            mime.startsWith("video/") || path.endsWith(".mp4") || path.endsWith(".mov") || path.endsWith(".mkv") ->
                MediaScanType.VIDEO
            mime.startsWith("audio/") || path.endsWith(".opus") || path.endsWith(".ogg") || path.endsWith(".mp3") || path.endsWith(".m4a") || path.endsWith(".wav") ->
                MediaScanType.AUDIO
            else -> MediaScanType.DOCUMENT
        }
        analyzePickedUri(context, uri, detectedType)
    }

    fun analyzePickedUri(context: Context, uri: Uri, mediaType: MediaScanType) {
        if (!canRunCheckToday()) {
            _showProBar.value = true
            _scanState.value = ScanUiState.LimitReached
            return
        }
        val onlineNow = NetworkMonitor.isOnline(appContext)
        backgroundScanScope.launch {
            _scanState.value = ScanUiState.Checking(
                mediaType = mediaType,
                label = if (onlineNow) mediaType.label else "Offline Mode - Checking with Signs"
            )
            try {
                val payload = LocalMetadataExtractor.prepareUri(appContext, uri, mediaType)
                runForensicPipeline(payload)
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "Failed preparing URI for scan", e)
                _scanState.value = ScanUiState.Error(
                    e.localizedMessage ?: "Could not read selected file."
                )
            }
        }
    }

    fun analyzeTextOrLink(rawText: String, mediaType: MediaScanType) {
        val trimmed = rawText.trim()
        if (trimmed.length < 3) {
            _statusBanner.value = "Please enter a message or link to check."
            return
        }
        if (!canRunCheckToday()) {
            _showProBar.value = true
            _scanState.value = ScanUiState.LimitReached
            return
        }
        val standalonePhone = GlobalPhoneDetector.inspectStandalone(trimmed)
        val effectiveMediaType = if (standalonePhone != null) MediaScanType.PHONE_NUMBER else mediaType
        val onlineNow = NetworkMonitor.isOnline(appContext)
        backgroundScanScope.launch {
            _scanState.value = ScanUiState.Checking(
                mediaType = effectiveMediaType,
                label = when {
                    standalonePhone != null -> "Checking global phone format..."
                    onlineNow -> trimmed.take(40)
                    else -> "Offline Mode - Checking with Signs"
                }
            )
            try {
                val payload = LocalMetadataExtractor.prepareTextOrLink(trimmed, effectiveMediaType)
                runForensicPipeline(payload)
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "Failed preparing text/link for scan", e)
                _scanState.value = ScanUiState.Error(e.localizedMessage ?: "Could not inspect text.")
            }
        }
    }

    fun handleIncomingShareIntent(context: Context, intent: Intent?) {
        if (intent?.action != Intent.ACTION_SEND) return
        val type = intent.type.orEmpty()
        val streamUri: Uri? = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            intent.getParcelableExtra(Intent.EXTRA_STREAM, Uri::class.java)
        } else {
            @Suppress("DEPRECATION")
            intent.getParcelableExtra(Intent.EXTRA_STREAM)
        }
        val sharedText = intent.getStringExtra(Intent.EXTRA_TEXT)

        when {
            streamUri != null && type.startsWith("image/") ->
                analyzePickedUri(context, streamUri, MediaScanType.PHOTO)
            streamUri != null && type.startsWith("video/") ->
                analyzePickedUri(context, streamUri, MediaScanType.VIDEO)
            streamUri != null && type.startsWith("audio/") ->
                analyzePickedUri(context, streamUri, MediaScanType.AUDIO)
            streamUri != null && type == "application/pdf" ->
                analyzePickedUri(context, streamUri, MediaScanType.DOCUMENT)
            !sharedText.isNullOrBlank() -> {
                val detectedType = if (sharedText.contains("http://") || sharedText.contains("https://")) {
                    MediaScanType.LINK
                } else {
                    MediaScanType.TEXT
                }
                analyzeTextOrLink(sharedText, detectedType)
            }
        }
        intent.action = null
    }

    private suspend fun runForensicPipeline(payload: PreparedForensicPayload) {
        try {
            val lang = _selectedLanguage.value
            val region = _selectedRegion.value
            val onlineNow = NetworkMonitor.isOnline(appContext)

            val result: ForensicAnalysisResult
            var savedId: String? = null

            val standalonePhone = GlobalPhoneDetector.inspectStandalone(payload.textInput.orEmpty())
            if (standalonePhone != null || payload.mediaType == MediaScanType.PHONE_NUMBER) {
                // Works identically online & offline for EVERY country — never claims owner is real.
                val inspection = standalonePhone ?: GlobalPhoneDetector.inspectStandalone(payload.inputLabel)
                result = if (inspection != null) {
                    GlobalPhoneDetector.buildStandalonePhoneResult(
                        payload = payload,
                        inspection = inspection,
                        language = lang,
                        isOfflineCheck = !onlineNow
                    )
                } else {
                    aiEngine.analyzeOfflineWithSigns(payload, lang, region)
                }
                val saveHistory = _saveHistoryEnabled.value
                val newLocalUsed = PolicyPreferences.incrementFreeChecksUsedToday(appContext)
                _localChecksToday.value = newLocalUsed
                if (!onlineNow) {
                    if (saveHistory) {
                        savedId = OfflineQueueStore.enqueueOfflineResult(appContext, result)
                    }
                } else if (!currentUserId.isNullOrBlank()) {
                    if (saveHistory) {
                        repository.saveScanResult(result).onSuccess { id -> savedId = id }
                    }
                    repository.incrementDailyCheckUsage(userProfile.value)
                } else if (saveHistory) {
                    val localRecord = ScanRecord(
                        id = "local_${System.currentTimeMillis()}",
                        userId = "local",
                        contentHash = result.contentHash,
                        mediaType = result.mediaType.wireValue,
                        inputLabel = result.inputLabel,
                        verdict = result.verdict.wireValue,
                        aiProbability = result.aiProbability.toLong(),
                        confidenceScore = result.confidenceScore.toLong(),
                        reasons = result.reasons,
                        africanSignsMatched = result.africanSignsMatched,
                        metadataSummary = result.metadataSummary,
                        watermarkStatus = result.watermarkStatus,
                        language = result.language.code
                    )
                    _localHistory.value = listOf(localRecord) + _localHistory.value
                }
            } else if (!onlineNow) {
                // Offline Mode: checks immediately with local metadata + 36 African Signs + local Scam DB, saves & syncs later when Save History is ON
                result = aiEngine.analyzeOfflineWithSigns(payload, lang, region)
                if (_saveHistoryEnabled.value) {
                    savedId = OfflineQueueStore.enqueueOfflineResult(appContext, result)
                }
                val newLocalUsed = PolicyPreferences.incrementFreeChecksUsedToday(appContext)
                _localChecksToday.value = newLocalUsed
            } else {
                val communityMatch = if (!currentUserId.isNullOrBlank()) {
                    repository.lookupCommunityWarningByHash(payload.metadata.contentHash)
                } else null

                result = aiEngine.analyze(payload, lang, region, communityMatch)

                val saveHistory = _saveHistoryEnabled.value
                val newLocalUsed = PolicyPreferences.incrementFreeChecksUsedToday(appContext)
                _localChecksToday.value = newLocalUsed
                if (!currentUserId.isNullOrBlank()) {
                    if (saveHistory) {
                        repository.saveScanResult(result).onSuccess { id -> savedId = id }
                    }
                    repository.incrementDailyCheckUsage(userProfile.value)
                } else if (saveHistory) {
                    val localRecord = ScanRecord(
                        id = "local_${System.currentTimeMillis()}",
                        userId = "local",
                        contentHash = result.contentHash,
                        mediaType = result.mediaType.wireValue,
                        inputLabel = result.inputLabel,
                        verdict = result.verdict.wireValue,
                        aiProbability = result.aiProbability.toLong(),
                        confidenceScore = result.confidenceScore.toLong(),
                        reasons = result.reasons,
                        africanSignsMatched = result.africanSignsMatched,
                        metadataSummary = result.metadataSummary,
                        watermarkStatus = result.watermarkStatus,
                        language = result.language.code
                    )
                    _localHistory.value = listOf(localRecord) + _localHistory.value
                }
            }

            // Fire notification even if user minimized/closed the screen while scan completed
            NotificationHelper.showScanReadyNotification(appContext, result)

            _scanState.value = ScanUiState.ResultReady(
                result = result,
                savedScanId = savedId,
                reportedWrong = false,
                reportedToCommunity = false
            )
        } catch (e: TimeoutCancellationException) {
            Log.e(TAG, "Forensic analysis timed out", e)
            _scanState.value = ScanUiState.Error("Analysis timed out. Please check internet connection and retry.")
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.e(TAG, "Forensic AI analysis failed", e)
            _scanState.value = ScanUiState.Error(
                e.localizedMessage ?: "Forensic engine encountered an error."
            )
        }
    }

    fun reportVerdictWrongAndRequestHumanReview(reason: String) {
        val current = _scanState.value as? ScanUiState.ResultReady ?: return
        if (currentUserId.isNullOrBlank()) {
            _statusBanner.value = "Sign in with Google in Bot & Pro tab to submit Human Review tickets."
            return
        }
        val scanId = current.savedScanId
        if (scanId.isNullOrBlank()) {
            _statusBanner.value = "Scan record not synced yet; please try again."
            return
        }
        viewModelScope.launch {
            repository.flagScanAndRequestHumanReview(
                scanId = scanId,
                contentHash = current.result.contentHash,
                reason = reason
            ).onSuccess {
                _scanState.value = current.copy(reportedWrong = true)
                _statusBanner.value = "Sent for Human Forensic Specialist Review."
            }.onFailure { err ->
                _statusBanner.value = err.localizedMessage ?: "Could not submit review ticket."
            }
        }
    }

    fun reportToCommunityWarning(country: String, customTitle: String) {
        val current = _scanState.value as? ScanUiState.ResultReady ?: return
        if (currentUserId.isNullOrBlank()) {
            _statusBanner.value = "Sign in with Google in Bot & Pro tab to publish Community Scam Alerts."
            return
        }
        val result = current.result
        val category = if (result.scamCategory == "NONE") {
            if (result.verdict == ForensicVerdict.AI_FAKE) "AI_DEEPFAKE" else "FAKE_NEWS"
        } else {
            result.scamCategory
        }
        val title = customTitle.trim().ifBlank { result.headline }.take(120)
        val summary = result.reasons.take(2).joinToString(" • ").ifBlank { result.safetyAdvice }.take(400)

        viewModelScope.launch {
            repository.reportScamToCommunity(
                contentHash = result.contentHash,
                scamCategory = category,
                country = country,
                title = title,
                summary = summary
            ).onSuccess {
                _scanState.value = current.copy(reportedToCommunity = true)
                _statusBanner.value = "Community warning updated! All users will be alerted."
            }.onFailure { err ->
                _statusBanner.value = err.localizedMessage ?: "Could not post community alert."
            }
        }
    }

    fun confirmCommunityWarning(warning: CommunityWarning) {
        if (currentUserId.isNullOrBlank()) {
            _statusBanner.value = "Sign in with Google to confirm community scam alerts."
            return
        }
        viewModelScope.launch {
            repository.reportScamToCommunity(
                contentHash = warning.contentHash,
                scamCategory = warning.scamCategory,
                country = warning.country,
                title = warning.title,
                summary = warning.summary
            ).onSuccess {
                _statusBanner.value = "Confirmed! Alert count increased to ${warning.reportCount + 1}."
            }.onFailure { err ->
                _statusBanner.value = err.localizedMessage ?: "Failed to confirm warning."
            }
        }
    }

    fun testWhatsAppAutoReply(forwardedMessage: String, language: AppLanguage) {
        val trimmed = forwardedMessage.trim()
        if (trimmed.isEmpty()) return
        viewModelScope.launch {
            _botReplyState.value = BotReplyState.Generating
            try {
                val reply = aiEngine.generateWhatsAppAutoReply(trimmed, language)
                _botReplyState.value = BotReplyState.Ready(reply)
            } catch (e: TimeoutCancellationException) {
                _botReplyState.value = BotReplyState.Error("WhatsApp bot reply timed out.")
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "WhatsApp auto-reply generation failed", e)
                _botReplyState.value = BotReplyState.Error(e.localizedMessage ?: "Bot failed to reply.")
            }
        }
    }

    fun sendHelperChatMessage(
        rawText: String,
        onEscalateToAdmin: (question: String, aiReply: String) -> Unit = { _, _ -> }
    ) {
        val trimmed = rawText.trim()
        if (trimmed.isEmpty() || _isHelperChatStreaming.value) return

        val historySnapshot = _helperChatMessages.value
            .drop(1) // exclude local welcome banner from model history
            .filter { !it.isError && it.text.isNotBlank() }
            .map { it.isUser to it.text }

        val userMsgId = "usr_${System.currentTimeMillis()}"
        val botMsgId = "ai_${System.currentTimeMillis() + 1L}"

        _helperChatMessages.value = _helperChatMessages.value + listOf(
            HelperChatMessage(id = userMsgId, isUser = true, text = trimmed),
            HelperChatMessage(
                id = botMsgId,
                isUser = false,
                text = "",
                questionContext = trimmed,
                isStreaming = true
            )
        )
        _isHelperChatStreaming.value = true

        viewModelScope.launch {
            try {
                val reply = aiEngine.streamHelperChatReply(
                    history = historySnapshot,
                    userMessage = trimmed,
                    preferredLanguage = _selectedLanguage.value,
                    region = _selectedRegion.value,
                    onPartialText = { partial ->
                        updateAssistantBubble(botMsgId) {
                            it.copy(text = partial, isStreaming = true)
                        }
                    }
                )
                val finalReply = if (GlobalPhoneDetector.containsAnyPhoneNumber(trimmed) &&
                    !reply.contains("cannot check if the owner is real", ignoreCase = true)
                ) {
                    "$reply\n\n${GlobalPhoneDetector.OWNER_CANNOT_VERIFY_MESSAGE}"
                } else {
                    reply
                }
                val needsAdmin = finalReply.contains("send this to admin", ignoreCase = true) ||
                    finalReply.contains("send to admin", ignoreCase = true)
                updateAssistantBubble(botMsgId) {
                    it.copy(
                        text = finalReply,
                        isStreaming = false,
                        escalateToAdmin = needsAdmin
                    )
                }
                if (needsAdmin) {
                    onEscalateToAdmin(trimmed, finalReply)
                }
            } catch (e: TimeoutCancellationException) {
                Log.e(TAG, "Helper chat timed out", e)
                val errMsg = "Connection timed out. Please try again, or send your question directly to Admin."
                updateAssistantBubble(botMsgId) {
                    it.copy(
                        text = errMsg,
                        isStreaming = false,
                        escalateToAdmin = true,
                        isError = true
                    )
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "Helper chat failed", e)
                val errMsg = "Sorry, I had trouble connecting right now (${e.localizedMessage ?: "error"}). You can retry or send this directly to Admin."
                updateAssistantBubble(botMsgId) {
                    it.copy(
                        text = errMsg,
                        isStreaming = false,
                        escalateToAdmin = true,
                        isError = true
                    )
                }
            } finally {
                _isHelperChatStreaming.value = false
            }
        }
    }

    fun markAdminEmailSent(messageId: String) {
        updateAssistantBubble(messageId) { it.copy(adminEmailOpened = true) }
    }

    fun clearHelperChat() {
        if (_isHelperChatStreaming.value) return
        _helperChatMessages.value = listOf(buildWelcomeMessage(_selectedLanguage.value))
    }

    private fun updateAssistantBubble(
        messageId: String,
        transform: (HelperChatMessage) -> HelperChatMessage
    ) {
        _helperChatMessages.value = _helperChatMessages.value.map { msg ->
            if (msg.id == messageId) transform(msg) else msg
        }
    }

    private fun buildWelcomeMessage(language: AppLanguage): HelperChatMessage {
        val greeting = when (language) {
            AppLanguage.SW -> "Hujambo! Mimi ni CHARLYZON AI. Niulize chochote kuhusu picha za AI au REAL, jinsi ya kutumia app, M-Pesa feki, au habari feki. Swali gumu? Nitatuma kwa Admin."
            AppLanguage.SHENG -> "Sasa! Mimi ni CHARLYZON AI. Uliza chochote kuhusu mbicha za AI vs REAL, kutumia app, M-Pesa scam, au fake news. Kama ni ngumu sana, nitatuma kwa Admin!"
            AppLanguage.FR -> "Bonjour! Je suis CHARLYZON AI. Posez vos questions sur le VRAI vs IA, l'utilisation de l'app, les arnaques Mobile Money ou les fake news. Si c'est complexe, j'envoie à l'Admin."
            AppLanguage.ES -> "¡Hola! Soy CHARLYZON AI. Pregúntame sobre REAL vs IA, cómo usar la app, estafas o noticias falsas en cualquier idioma."
            AppLanguage.AR -> "مرحباً! أنا CHARLYZON AI. اسألني أي شيء عن الحقيقي مقابل الذكاء الاصطناعي أو الاحتيال بأي لغة."
            AppLanguage.HI -> "नमस्ते! मैं CHARLYZON AI हूँ। असली बनाम AI, ऐप उपयोग या धोखाधड़ी के बारे में किसी भी भाषा में पूछें।"
            AppLanguage.ZH -> "你好！我是 CHARLYZON AI。您可以用任何语言询问真伪检测、使用帮助或诈骗识别问题。"
            AppLanguage.PT -> "Olá! Sou o CHARLYZON AI. Pergunte qualquer coisa sobre REAL vs IA, uso do app ou golpes em qualquer idioma."
            AppLanguage.SIMPLE -> "Hello friend! Ask me anything about REAL vs AI, how to use this app, M-Pesa scams, or fake news. If it is very hard, I will send it to Admin!"
            AppLanguage.HA -> "Sannu! Ni ne CHARLYZON AI. Tambaye ni game da gaskiya ko AI, yadda ake amfani da app, yaudarar kudi, ko labaran karya."
            AppLanguage.AM -> "ሰላም! እኔ CHARLYZON AI ነኝ። ስለ እውነተኛ ወይም AI፣ ስለ አፑ አጠቃቀም፣ ስለ ገንዘብ ማጭበርበር ወይም ስለ ሀሰተኛ ዜና ማንኛውንም ይጠይቁኝ።"
            AppLanguage.EN, AppLanguage.OTHER -> "Hello! I'm CHARLYZON AI. Ask me anything about REAL vs AI, how to use this app, scams, or fake news in ANY language (English, Swahili, French, Spanish, Arabic, Hindi, Chinese & more). Hard questions go straight to Admin!"
        }
        return HelperChatMessage(
            id = "welcome_${language.code}",
            isUser = false,
            text = greeting,
            isStreaming = false
        )
    }
}
