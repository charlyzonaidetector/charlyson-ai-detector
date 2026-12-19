package com.example.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.model.AppLanguage
import com.example.model.ForensicAnalysisResult
import com.example.model.ForensicVerdict
import com.example.model.MediaScanType
import com.example.model.ScanRecord
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import org.json.JSONArray
import org.json.JSONObject

private val Context.offlineQueueDataStore: DataStore<Preferences> by preferencesDataStore(name = "charlyzon_offline_queue")

data class OfflineQueuedEntry(
    val queueId: String,
    val result: ForensicAnalysisResult,
    val syncedToCloud: Boolean,
    val savedAtMs: Long
)

object OfflineQueueStore {
    private val KEY_OFFLINE_ENTRIES = stringPreferencesKey("offline_scan_entries_json")

    fun observeEntries(context: Context): Flow<List<OfflineQueuedEntry>> =
        context.applicationContext.offlineQueueDataStore.data.map { prefs ->
            decodeEntries(prefs[KEY_OFFLINE_ENTRIES].orEmpty())
        }

    fun observeLocalScanRecords(context: Context): Flow<List<ScanRecord>> =
        observeEntries(context).map { list ->
            list.sortedByDescending { it.savedAtMs }.map { entry ->
                val res = entry.result
                ScanRecord(
                    id = entry.queueId,
                    userId = "offline_local",
                    contentHash = res.contentHash,
                    mediaType = res.mediaType.wireValue,
                    inputLabel = res.inputLabel,
                    verdict = res.verdict.wireValue,
                    aiProbability = res.aiProbability.toLong(),
                    confidenceScore = res.confidenceScore.toLong(),
                    reasons = res.reasons,
                    africanSignsMatched = res.africanSignsMatched,
                    metadataSummary = res.metadataSummary,
                    watermarkStatus = res.watermarkStatus,
                    language = res.language.code
                )
            }
        }

    suspend fun enqueueOfflineResult(context: Context, result: ForensicAnalysisResult): String {
        val id = "offline_${System.currentTimeMillis()}"
        context.applicationContext.offlineQueueDataStore.edit { prefs ->
            val current = decodeEntries(prefs[KEY_OFFLINE_ENTRIES].orEmpty())
            val next = (listOf(
                OfflineQueuedEntry(
                    queueId = id,
                    result = result,
                    syncedToCloud = false,
                    savedAtMs = System.currentTimeMillis()
                )
            ) + current).take(40)
            prefs[KEY_OFFLINE_ENTRIES] = encodeEntries(next)
        }
        return id
    }

    suspend fun flushPendingToCloud(
        context: Context,
        repository: ForensicRepository
    ): Int {
        val snapshot = observeEntries(context).first()
        val pending = snapshot.filter { !it.syncedToCloud }
        if (pending.isEmpty()) return 0

        val syncedIds = mutableSetOf<String>()
        for (item in pending) {
            val res = repository.saveScanResult(item.result)
            if (res.isSuccess) {
                syncedIds += item.queueId
            }
        }

        if (syncedIds.isNotEmpty()) {
            context.applicationContext.offlineQueueDataStore.edit { prefs ->
                val current = decodeEntries(prefs[KEY_OFFLINE_ENTRIES].orEmpty())
                val updated = current.map { entry ->
                    if (entry.queueId in syncedIds) entry.copy(syncedToCloud = true) else entry
                }
                prefs[KEY_OFFLINE_ENTRIES] = encodeEntries(updated)
            }
        }
        return syncedIds.size
    }

    suspend fun clearAll(context: Context) {
        context.applicationContext.offlineQueueDataStore.edit { prefs ->
            prefs.remove(KEY_OFFLINE_ENTRIES)
        }
    }

    private fun encodeEntries(entries: List<OfflineQueuedEntry>): String {
        val arr = JSONArray()
        entries.forEach { entry ->
            val r = entry.result
            val obj = JSONObject().apply {
                put("queueId", entry.queueId)
                put("synced", entry.syncedToCloud)
                put("savedAtMs", entry.savedAtMs)
                put("contentHash", r.contentHash)
                put("mediaType", r.mediaType.wireValue)
                put("inputLabel", r.inputLabel)
                put("verdict", r.verdict.wireValue)
                put("aiProbability", r.aiProbability)
                put("confidenceScore", r.confidenceScore)
                put("headline", r.headline)
                put("reasons", JSONArray(r.reasons))
                put("signs", JSONArray(r.africanSignsMatched))
                put("scamCategory", r.scamCategory)
                put("safetyAdvice", r.safetyAdvice)
                put("spokenSummary", r.spokenSummary)
                put("metadataSummary", r.metadataSummary)
                put("watermarkStatus", r.watermarkStatus)
                put("language", r.language.code)
                put("knownScamTitle", r.knownScamTitle ?: "")
                put("isOfflineCheck", r.isOfflineCheck)
            }
            arr.put(obj)
        }
        return arr.toString()
    }

    private fun decodeEntries(raw: String): List<OfflineQueuedEntry> {
        if (raw.isBlank()) return emptyList()
        return runCatching {
            val arr = JSONArray(raw)
            buildList {
                for (i in 0 until arr.length()) {
                    val o = arr.optJSONObject(i) ?: continue
                    val reasonsArr = o.optJSONArray("reasons")
                    val reasons = buildList {
                        if (reasonsArr != null) {
                            for (j in 0 until reasonsArr.length()) add(reasonsArr.optString(j))
                        }
                    }
                    val signsArr = o.optJSONArray("signs")
                    val signs = buildList {
                        if (signsArr != null) {
                            for (j in 0 until signsArr.length()) add(signsArr.optString(j))
                        }
                    }
                    val knownScam = o.optString("knownScamTitle").ifBlank { null }
                    add(
                        OfflineQueuedEntry(
                            queueId = o.optString("queueId", "offline_$i"),
                            syncedToCloud = o.optBoolean("synced", false),
                            savedAtMs = o.optLong("savedAtMs", 0L),
                            result = ForensicAnalysisResult(
                                contentHash = o.optString("contentHash", "offline_hash"),
                                mediaType = MediaScanType.fromWire(o.optString("mediaType")),
                                inputLabel = o.optString("inputLabel", "Offline check"),
                                verdict = ForensicVerdict.fromWire(o.optString("verdict")),
                                aiProbability = o.optInt("aiProbability", 50),
                                confidenceScore = o.optInt("confidenceScore", 70),
                                headline = o.optString("headline", "Offline Sign Check"),
                                reasons = reasons,
                                africanSignsMatched = signs,
                                scamCategory = o.optString("scamCategory", "NONE"),
                                safetyAdvice = o.optString("safetyAdvice", ""),
                                spokenSummary = o.optString("spokenSummary", ""),
                                metadataSummary = o.optString("metadataSummary", ""),
                                watermarkStatus = o.optString("watermarkStatus", ""),
                                language = AppLanguage.fromCode(o.optString("language")),
                                knownScamTitle = knownScam,
                                isOfflineCheck = o.optBoolean("isOfflineCheck", true)
                            )
                        )
                    )
                }
            }
        }.getOrDefault(emptyList())
    }
}
