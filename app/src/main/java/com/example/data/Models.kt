package com.example.data

import com.squareup.moshi.JsonClass

@JsonClass(generateAdapter = true)
data class VachanaiData(
    val appTitle: String,
    val vowels: List<VowelItem>,
    val consonants: List<String>,
    val wordCategories: List<WordCategory>,
    val sentences: List<SentenceItem>,
    val passages: List<PassageItem>,
    val games: GamesData,
    val badges: List<BadgeDefinition>
)

@JsonClass(generateAdapter = true)
data class VowelItem(
    val id: String,
    val letter: String,
    val matra: String,
    val matraName: String,
    val exampleWord: String,
    val color: String,
    val soundText: String
)

@JsonClass(generateAdapter = true)
data class WordCategory(
    val id: String,
    val title: String,
    val subtitle: String,
    val isSpecial: Boolean,
    val groups: List<WordGroup>
)

@JsonClass(generateAdapter = true)
data class WordGroup(
    val label: String,
    val words: List<String>
)

@JsonClass(generateAdapter = true)
data class SentenceItem(
    val id: String,
    val wordCount: Int,
    val difficulty: String, // "easy" | "medium" | "hard"
    val text: String
)

@JsonClass(generateAdapter = true)
data class PassageItem(
    val id: Int,
    val level: Int, // 1 | 2 | 3
    val title: String,
    val text: String
)

@JsonClass(generateAdapter = true)
data class GamesData(
    val scrambleWords: List<ScrambleWord>,
    val fillBlanks: List<FillBlankQuestion>,
    val passageQuizzes: List<PassageQuiz>
)

@JsonClass(generateAdapter = true)
data class ScrambleWord(
    val word: String,
    val hint: String,
    val syllables: List<String>
)

@JsonClass(generateAdapter = true)
data class FillBlankQuestion(
    val sentence: String,
    val answer: String,
    val options: List<String>
)

@JsonClass(generateAdapter = true)
data class PassageQuiz(
    val passageId: Int,
    val passageTitle: String,
    val question: String,
    val options: List<String>,
    val correctIndex: Int
)

@JsonClass(generateAdapter = true)
data class BadgeDefinition(
    val id: String,
    val title: String,
    val description: String,
    val requiredStars: Int,
    val icon: String
)

data class BarakhadiCell(
    val consonant: String,
    val vowelLetter: String,
    val matra: String,
    val matraName: String,
    val combined: String,
    val color: String
)
