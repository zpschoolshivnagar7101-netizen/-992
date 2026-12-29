package com.example.data

import android.content.Context
import com.squareup.moshi.Moshi
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.withContext

class VachanaiRepository(
    private val context: Context,
    private val dao: VachanaiDao
) {
    private var cachedData: VachanaiData? = null

    val allCompleted: Flow<List<CompletedItemEntity>> = dao.observeAllCompleted()
    val totalStars: Flow<Int> = dao.observeTotalStars()
    val swarCount: Flow<Int> = dao.observeCountByCategory("swar")
    val wordCount: Flow<Int> = dao.observeCountByCategory("word")
    val sentenceCount: Flow<Int> = dao.observeCountByCategory("sentence")
    val passageCount: Flow<Int> = dao.observeCountByCategory("passage")
    val gameCount: Flow<Int> = dao.observeCountByCategory("game")
    val soundEnabledPref: Flow<String?> = dao.observePref("sound_enabled")

    suspend fun loadCurriculum(): VachanaiData = withContext(Dispatchers.IO) {
        cachedData?.let { return@withContext it }
        val json = context.assets.open("data.json").bufferedReader(Charsets.UTF_8).use { it.readText() }
        val moshi = Moshi.Builder()
            .addLast(KotlinJsonAdapterFactory())
            .build()
        val adapter = moshi.adapter(VachanaiData::class.java)
        val parsed = requireNotNull(adapter.fromJson(json)) { "Could not parse data.json" }
        cachedData = parsed
        parsed
    }

    /**
     * Awards stars only the first time an item is completed so kids earn genuine progression
     * across new letters, words, sentences, passages, and games.
     * Returns true if new stars were awarded.
     */
    suspend fun markCompleted(itemKey: String, category: String, stars: Int): Boolean {
        val existing = dao.getItem(itemKey)
        if (existing != null) {
            return false
        }
        dao.upsertCompleted(
            CompletedItemEntity(
                itemKey = itemKey,
                category = category,
                starsEarned = stars
            )
        )
        return true
    }

    suspend fun setSoundEnabled(enabled: Boolean) {
        dao.setPref(UserPreferenceEntity("sound_enabled", enabled.toString()))
    }

    suspend fun resetProgress() {
        dao.resetAllProgress()
    }
}
