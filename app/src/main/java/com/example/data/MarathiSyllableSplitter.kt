package com.example.data

/**
 * Splits Marathi (Devanagari) words into readable aksharas/syllables while keeping matras,
 * anusvara, visarga, halant conjuncts, and repha attached properly.
 */
object MarathiSyllableSplitter {

    private const val HALANT = '\u094D'
    private const val NUKTA = '\u093C'

    private val combiningMarks = setOf(
        '\u093E', // ा
        '\u093F', // ि
        '\u0940', // ी
        '\u0941', // ु
        '\u0942', // ू
        '\u0943', // ृ
        '\u0944', // ॄ
        '\u0945', // ॅ
        '\u0946', // े
        '\u0947', // े
        '\u0948', // ै
        '\u0949', // ॉ
        '\u094A', // ो
        '\u094B', // ो
        '\u094C', // ौ
        '\u0901', // ँ
        '\u0902', // ं
        '\u0903', // ः
        '\u093C', // ़
        '\u094E',
        '\u094F'
    )

    // Friendly pedagogical splits for commonly studied Marathi conjunct words
    private val explicitSplits = mapOf(
        "सूर्यास्त" to listOf("सू", "र्या", "स्त"),
        "प्रार्थना" to listOf("प्रा", "र्थ", "ना"),
        "विद्यार्थी" to listOf("वि", "द्या", "र्थी"),
        "आशीर्वाद" to listOf("आ", "शी", "र्वा", "द"),
        "महाराष्ट्र" to listOf("म", "हा", "रा", "ष्ट्र"),
        "स्वातंत्र्य" to listOf("स्वा", "तं", "त्र्य"),
        "पर्यावरण" to listOf("प", "र्या", "व", "र", "ण"),
        "संस्कृत" to listOf("सं", "स्कृ", "त"),
        "दप्तर" to listOf("द", "प्त", "र"),
        "पुस्तक" to listOf("पु", "स्त", "क"),
        "स्वच्छता" to listOf("स्व", "च्छ", "ता"),
        "ईश्वरसेवा" to listOf("ई", "श्व", "र", "से", "वा"),
        "प्रामाणिकपणा" to listOf("प्रा", "मा", "णि", "क", "प", "णा"),
        "अभ्यास" to listOf("अ", "भ्या", "स"),
        "शिस्तप्रिय" to listOf("शि", "स्त", "प्रि", "य"),
        "इंद्रधनुष्य" to listOf("इं", "द्र", "ध", "नु", "ष्य"),
        "गुरुत्वाकर्षण" to listOf("गु", "रु", "त्वा", "क", "र्ष", "ण"),
        "सर्वोत्कृष्ट" to listOf("स", "र्वो", "त्कृ", "ष्ट"),
        "शिष्यवृत्ती" to listOf("शि", "ष्य", "वृ", "त्ती"),
        "सूर्यनमस्कार" to listOf("सू", "र्य", "न", "म", "स्का", "र"),
        "पृथ्वी" to listOf("पृ", "थ्वी"),
        "सूर्य" to listOf("सू", "र्य"),
        "चंद्र" to listOf("चं", "द्र"),
        "निसर्ग" to listOf("नि", "स", "र्ग"),
        "वृक्ष" to listOf("वृ", "क्ष"),
        "श्रवण" to listOf("श्र", "व", "ण"),
        "आश्रम" to listOf("आ", "श्र", "म"),
        "परिश्रम" to listOf("प", "रि", "श्र", "म"),
        "राष्ट्रगीत" to listOf("रा", "ष्ट्र", "गी", "त"),
        "राष्ट्रपती" to listOf("रा", "ष्ट्र", "प", "ती"),
        "राष्ट्रध्वज" to listOf("रा", "ष्ट्र", "ध्व", "ज"),
        "शेतकरी" to listOf("शे", "त", "क", "री"),
        "शाळेत" to listOf("शा", "ळे", "त"),
        "व्यायाम" to listOf("व्या", "या", "म"),
        "क्रिकेट" to listOf("क्रि", "के", "ट"),
        "बैलगाडी" to listOf("बै", "ल", "गा", "डी"),
        "दिवाळी" to listOf("दि", "वा", "ळी"),
        "पाऊस" to listOf("पा", "ऊ", "स"),
        "आकाश" to listOf("आ", "का", "श"),
        "किल्ला" to listOf("कि", "ल्ला"),
        "चप्पल" to listOf("च", "प्प", "ल"),
        "शब्द" to listOf("श", "ब्द"),
        "मित्र" to listOf("मि", "त्र")
    )

    fun split(word: String): List<String> {
        val cleaned = word.trim().trimEnd('.', ',', '!', '?', '\'', '"')
        if (cleaned.isEmpty()) return emptyList()
        explicitSplits[cleaned]?.let { return it }

        val result = mutableListOf<String>()
        val sb = StringBuilder()
        var i = 0
        while (i < cleaned.length) {
            val ch = cleaned[i]
            sb.append(ch)
            i++

            // Keep nukta attached to base consonant
            if (i < cleaned.length && cleaned[i] == NUKTA) {
                sb.append(cleaned[i])
                i++
            }

            // If followed by halant + consonant (conjunct), keep building the same akshara
            while (i + 1 < cleaned.length && cleaned[i] == HALANT && !cleaned[i + 1].isWhitespace()) {
                sb.append(cleaned[i]) // halant
                sb.append(cleaned[i + 1]) // next consonant
                i += 2
                if (i < cleaned.length && cleaned[i] == NUKTA) {
                    sb.append(cleaned[i])
                    i++
                }
            }

            // Trailing lone halant at end of word (e.g., स्वतः / तत्त्व)
            if (i < cleaned.length && cleaned[i] == HALANT) {
                sb.append(cleaned[i])
                i++
            }

            // Attach all following combining marks (matras, anusvara, visarga)
            while (i < cleaned.length && cleaned[i] in combiningMarks) {
                sb.append(cleaned[i])
                i++
            }

            result.add(sb.toString())
            sb.clear()
        }
        return result
    }

    /**
     * Generates the full Barakhadi / Chaudakhadi sequence for a given Marathi consonant.
     * Note: ऋ uses matra ृ only conceptually; standard Marathi barakhadi shows अ..अः, ॲ, ऑ.
     */
    fun buildBarakhadi(consonant: String, vowels: List<VowelItem>): List<BarakhadiCell> {
        return vowels.map { vowel ->
            val combined = when (vowel.id) {
                "a" -> consonant
                "am" -> "$consonant${vowel.matra}"
                "ah" -> "$consonant${vowel.matra}"
                else -> "$consonant${vowel.matra}"
            }
            BarakhadiCell(
                consonant = consonant,
                vowelLetter = vowel.letter,
                matra = vowel.matra,
                matraName = vowel.matraName,
                combined = combined,
                color = vowel.color
            )
        }
    }
}
