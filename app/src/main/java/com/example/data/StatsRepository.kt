package com.example.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.model.PlayerStats
import com.example.model.RunSummary
import com.example.model.SensitivityLevel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.giroFlipDataStore: DataStore<Preferences> by preferencesDataStore(name = "giroflip_prefs")

class StatsRepository(context: Context) {
    private val dataStore = context.applicationContext.giroFlipDataStore

    private object Keys {
        val HIGH_SCORE = intPreferencesKey("high_score")
        val BEST_STREAK = intPreferencesKey("best_streak")
        val TOTAL_TRICKS = intPreferencesKey("total_tricks")
        val TOTAL_BAILS = intPreferencesKey("total_bails")
        val TRICK_COUNTS = stringPreferencesKey("trick_counts")
        val RECENT_RUNS = stringPreferencesKey("recent_runs")
        val SOUND_ENABLED = booleanPreferencesKey("sound_enabled")
        val HAPTICS_ENABLED = booleanPreferencesKey("haptics_enabled")
        val SENSITIVITY = stringPreferencesKey("sensitivity")
        val SAFETY_TIP_DISMISSED = booleanPreferencesKey("safety_tip_dismissed")
    }

    val statsFlow: Flow<PlayerStats> = dataStore.data.map { prefs ->
        val sensitivityName = prefs[Keys.SENSITIVITY] ?: SensitivityLevel.MEDIUM.name
        val sensitivity = runCatching { SensitivityLevel.valueOf(sensitivityName) }
            .getOrDefault(SensitivityLevel.MEDIUM)

        PlayerStats(
            highScore = prefs[Keys.HIGH_SCORE] ?: 0,
            bestStreak = prefs[Keys.BEST_STREAK] ?: 0,
            totalTricks = prefs[Keys.TOTAL_TRICKS] ?: 0,
            totalBails = prefs[Keys.TOTAL_BAILS] ?: 0,
            trickCounts = decodeTrickCounts(prefs[Keys.TRICK_COUNTS].orEmpty()),
            recentRuns = decodeRuns(prefs[Keys.RECENT_RUNS].orEmpty()),
            soundEnabled = prefs[Keys.SOUND_ENABLED] ?: true,
            hapticsEnabled = prefs[Keys.HAPTICS_ENABLED] ?: true,
            sensitivity = sensitivity,
            safetyTipDismissed = prefs[Keys.SAFETY_TIP_DISMISSED] ?: false
        )
    }

    suspend fun recordTrickLanded(trickId: String, currentRunScore: Int, currentStreak: Int) {
        dataStore.edit { prefs ->
            val currentHigh = prefs[Keys.HIGH_SCORE] ?: 0
            if (currentRunScore > currentHigh) prefs[Keys.HIGH_SCORE] = currentRunScore

            val currentBestStreak = prefs[Keys.BEST_STREAK] ?: 0
            if (currentStreak > currentBestStreak) prefs[Keys.BEST_STREAK] = currentStreak

            prefs[Keys.TOTAL_TRICKS] = (prefs[Keys.TOTAL_TRICKS] ?: 0) + 1

            val counts = decodeTrickCounts(prefs[Keys.TRICK_COUNTS].orEmpty()).toMutableMap()
            counts[trickId] = (counts[trickId] ?: 0) + 1
            prefs[Keys.TRICK_COUNTS] = encodeTrickCounts(counts)
        }
    }

    suspend fun recordBail(runSummary: RunSummary) {
        dataStore.edit { prefs ->
            prefs[Keys.TOTAL_BAILS] = (prefs[Keys.TOTAL_BAILS] ?: 0) + 1
            val currentHigh = prefs[Keys.HIGH_SCORE] ?: 0
            if (runSummary.score > currentHigh) prefs[Keys.HIGH_SCORE] = runSummary.score

            val currentBestStreak = prefs[Keys.BEST_STREAK] ?: 0
            if (runSummary.bestStreak > currentBestStreak) prefs[Keys.BEST_STREAK] = runSummary.bestStreak

            if (runSummary.score > 0 || runSummary.tricksLanded > 0) {
                val updated = listOf(runSummary) + decodeRuns(prefs[Keys.RECENT_RUNS].orEmpty())
                prefs[Keys.RECENT_RUNS] = encodeRuns(updated.take(12))
            }
        }
    }

    suspend fun setSoundEnabled(enabled: Boolean) {
        dataStore.edit { it[Keys.SOUND_ENABLED] = enabled }
    }

    suspend fun setHapticsEnabled(enabled: Boolean) {
        dataStore.edit { it[Keys.HAPTICS_ENABLED] = enabled }
    }

    suspend fun setSensitivity(level: SensitivityLevel) {
        dataStore.edit { it[Keys.SENSITIVITY] = level.name }
    }

    suspend fun dismissSafetyTip() {
        dataStore.edit { it[Keys.SAFETY_TIP_DISMISSED] = true }
    }

    suspend fun resetAllRecords() {
        dataStore.edit { prefs ->
            prefs.remove(Keys.HIGH_SCORE)
            prefs.remove(Keys.BEST_STREAK)
            prefs.remove(Keys.TOTAL_TRICKS)
            prefs.remove(Keys.TOTAL_BAILS)
            prefs.remove(Keys.TRICK_COUNTS)
            prefs.remove(Keys.RECENT_RUNS)
        }
    }

    private fun encodeTrickCounts(map: Map<String, Int>): String =
        map.entries.joinToString(",") { "${it.key}:${it.value}" }

    private fun decodeTrickCounts(raw: String): Map<String, Int> {
        if (raw.isBlank()) return emptyMap()
        return raw.split(",")
            .mapNotNull { token ->
                val parts = token.split(":")
                if (parts.size == 2) {
                    val count = parts[1].toIntOrNull()
                    if (count != null && count > 0) parts[0] to count else null
                } else null
            }
            .toMap()
    }

    private fun encodeRuns(runs: List<RunSummary>): String =
        runs.joinToString(";") { "${it.score}|${it.tricksLanded}|${it.bestStreak}|${it.timestampMs}" }

    private fun decodeRuns(raw: String): List<RunSummary> {
        if (raw.isBlank()) return emptyList()
        return raw.split(";")
            .mapNotNull { entry ->
                val p = entry.split("|")
                if (p.size == 4) {
                    val s = p[0].toIntOrNull() ?: return@mapNotNull null
                    val t = p[1].toIntOrNull() ?: return@mapNotNull null
                    val b = p[2].toIntOrNull() ?: return@mapNotNull null
                    val ts = p[3].toLongOrNull() ?: return@mapNotNull null
                    RunSummary(score = s, tricksLanded = t, bestStreak = b, timestampMs = ts)
                } else null
            }
    }
}
