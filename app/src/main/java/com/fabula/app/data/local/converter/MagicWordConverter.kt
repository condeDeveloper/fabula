package com.fabula.app.data.local.converter

import androidx.room.ProvidedTypeConverter
import androidx.room.TypeConverter
import com.fabula.app.domain.model.MagicWord
import kotlinx.serialization.Serializable
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import javax.inject.Inject

/**
 * Room TypeConverter for [List]<[MagicWord]> ↔ JSON String.
 *
 * Annotated with [@ProvidedTypeConverter] so Room does NOT try to instantiate it
 * with a no-arg constructor. Instead the DI-provided instance is passed to the
 * database builder via [androidx.room.RoomDatabase.Builder.addTypeConverter].
 *
 * Using the same [Json] instance as the rest of the app avoids duplicate config.
 */
@ProvidedTypeConverter
class MagicWordConverter @Inject constructor(
    private val json: Json,
) {

    @TypeConverter
    fun fromMagicWords(list: List<MagicWord>): String =
        json.encodeToString(list.map { MagicWordJson(it.word, it.meaning) })

    @TypeConverter
    fun toMagicWords(value: String): List<MagicWord> =
        json.decodeFromString<List<MagicWordJson>>(value)
            .map { MagicWord(word = it.word, meaning = it.meaning) }
}

/** Private JSON surrogate — keeps [MagicWord] free of serialization annotations. */
@Serializable
private data class MagicWordJson(val word: String, val meaning: String)
