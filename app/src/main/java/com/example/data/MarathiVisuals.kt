package com.example.data

import com.example.R

/**
 * Provides instant, joyful cartoon emoji visuals for Marathi vowels, words, sentences,
 * and thematic pre-bundled header artwork for all 100 stories in Vachanai.
 */
object MarathiVisuals {

    fun vowelEmoji(vowelId: String): String = when (vowelId) {
        "a" -> "🍯"
        "aa" -> "👩‍👦"
        "i" -> "🏢"
        "ii" -> "🌙"
        "u" -> "🥣"
        "uu" -> "🎋"
        "ru" -> "🧘"
        "e" -> "🍌"
        "ai" -> "🥭"
        "o" -> "🦚"
        "au" -> "💊"
        "am" -> "💍"
        "ah" -> "✨"
        "ae" -> "🏏"
        "ao" -> "⚽"
        else -> "⭐"
    }

    private val wordEmojiMap = mapOf(
        // Nature & Weather
        "कमळ" to "🪷", "गुलाब" to "🌹", "फूल" to "🌸", "फुले" to "💐", "चाफा" to "🌼", "मोगरा" to "🌸", "झेंडू" to "🌼",
        "झाड" to "🌳", "वृक्ष" to "🌳", "पान" to "🍃", "गवत" to "🌿", "जंगल" to "🌲", "डोंगर" to "⛰️", "पर्वत" to "🏔️",
        "पाऊस" to "🌧️", "ढग" to "☁️", "वारा" to "💨", "वीज" to "⚡", "इंद्रधनुष्य" to "🌈", "ऊन" to "☀️", "सूर्य" to "☀️",
        "चंद्र" to "🌙", "चांदोबा" to "🌕", "चांदणी" to "⭐", "तारे" to "✨", "आकाश" to "🌤️", "नदी" to "🌊", "समुद्र" to "🏖️",
        "पाणी" to "💧", "धबधबा" to "🏞️", "पृथ्वी" to "🌍", "थंडी" to "❄️", "बर्फ" to "🧊", "सूर्यास्त" to "🌅",
        "आग" to "🔥", "दिवा" to "🪔", "पणती" to "🪔", "वाळू" to "🏜️", "निसर्ग" to "🏞️", "समुद्रकिनारा" to "🏖️",
        // Fruits & Food
        "आंबा" to "🥭", "सफरचंद" to "🍎", "केळे" to "🍌", "केळी" to "🍌", "द्राक्षे" to "🍇", "संत्री" to "🍊",
        "लिंबू" to "🍋", "पेरू" to "🍐", "पपई" to "🍈", "डाळिंब" to "🍎", "खरबूज" to "🍈", "अंजीर" to "🫐",
        "फळ" to "🍎", "भाजी" to "🥦", "बटाटा" to "🥔", "टमाटा" to "🍅", "कांदा" to "🧅", "कोबी" to "🥬",
        "मिरची" to "🌶️", "भेंडी" to "🥒", "मुळा" to "🥕", "गाजर" to "🥕", "पालक" to "🥬", "मटार" to "🫛",
        "दूध" to "🥛", "चहा" to "🍵", "कॉफी" to "☕", "लाडू" to "🍬", "मोदक" to "🥟", "पेढा" to "🍬",
        "भाकरी" to "🫓", "पोळी" to "🫓", "भात" to "🍚", "सरबत" to "🧃", "मध" to "🍯", "केक" to "🎂",
        "साखर" to "🧂", "मीठ" to "🧂", "तूप" to "🧈", "दही" to "🥣", "ताक" to "🥛", "आईस्क्रीम" to "🍦",
        "आइसक्रीम" to "🍦", "पॉपकॉर्न" to "🍿", "खाऊ" to "🍪", "चिवडा" to "🍿", "भेळ" to "🥗", "जेवण" to "🍽️",
        "ऊस" to "🎋", "जांभळे" to "🫐", "तांदूळ" to "🍚", "गहू" to "🌾", "अन्न" to "🍛", "पाणीपुरी" to "🥟",
        // Animals & Birds
        "हत्ती" to "🐘", "गज" to "🐘", "वाघ" to "🐅", "सिंह" to "🦁", "माकड" to "🐒", "ससा" to "🐇",
        "कासव" to "🐢", "गाय" to "🐄", "बैल" to "🐂", "घोडा" to "🐴", "कुत्रा" to "🐶", "मांजर" to "🐱",
        "शेळी" to "🐐", "मेंढी" to "🐑", "अस्वल" to "🐻", "कोल्हा" to "🦊", "लांडगा" to "🐺", "जिराफ" to "🦒",
        "हरीण" to "🦌", "हरिण" to "🦌", "उंट" to "🐪", "उंदीर" to "🐭", "साप" to "🐍", "अजगर" to "🐍",
        "मगर" to "🐊", "बेडूक" to "🐸", "मासा" to "🐟", "खारुताई" to "🐿️", "म्हैस" to "🐃", "डुक्कर" to "🐖",
        "मोर" to "🦚", "पोपट" to "🦜", "चिमणी" to "🐦", "कावळा" to "🐦‍⬛", "कोंबडा" to "🐓", "कोंबडी" to "🐔",
        "बदक" to "🦆", "कबुतर" to "🕊️", "हंस" to "🦢", "घुबड" to "🦉", "पक्षी" to "🕊️", "कोकिळा" to "🐦",
        "फुलपाखरू" to "🦋", "मधमाशी" to "🐝", "मुंगी" to "🐜", "कोळी" to "🕷️", "नाकतोडा" to "🦗",
        // Vehicles & Tech
        "विमान" to "✈️", "रेल्वे" to "🚆", "ट्रेन" to "🚆", "बस" to "🚌", "कार" to "🚗", "सायकल" to "🚲",
        "रिक्षा" to "🛺", "ट्रक" to "🚚", "जहाज" to "🚢", "नौका" to "⛵", "होडी" to "🚣", "बैलगाडी" to "🛞",
        "ट्रॅक्टर" to "🚜", "टॅक्सी" to "🚕", "मोटर" to "🚗", "रथ" to "🛞", "कॅमेरा" to "📷", "कॉम्प्युटर" to "💻",
        "लॅपटॉप" to "💻", "मोबाईल" to "📱", "घड्याळ" to "⌚", "फॅन" to "🪭", "पंखा" to "🪭", "रॉकेट" to "🚀",
        // School, Books & Sports
        "पुस्तक" to "📚", "पुस्तके" to "📚", "दप्तर" to "🎒", "शाळा" to "🏫", "शाळेत" to "🏫", "पेन" to "🖊️",
        "पेन्सिल" to "✏️", "खडू" to "🖍️", "फळा" to "🧑‍🏫", "शिक्षक" to "🧑‍🏫", "मुलगा" to "👦", "मुलगी" to "👧",
        "मुले" to "🧒", "बाळ" to "👶", "आई" to "👩", "बाबा" to "👨", "आजी" to "👵", "आजोबा" to "👴",
        "बॅट" to "🏏", "बॉल" to "⚽", "चेंडू" to "⚽", "क्रिकेट" to "🏏", "फुटबॉल" to "⚽", "हॉकी" to "🏑",
        "पतंग" to "🪁", "फुगा" to "🎈", "बाहुली" to "🪆", "कॅरम" to "🎯", "बुद्धिबळ" to "♟️", "खेळ" to "🎮",
        // Home, Objects & Festivals
        "घर" to "🏠", "किल्ला" to "🏰", "मंदिर" to "🛕", "ग्रंथालय" to "🏛️", "दवाखाना" to "🏥", "हॉटेल" to "🏨",
        "दिवाळी" to "🪔", "रांगोळी" to "🎨", "झेंडा" to "🇮🇳", "तिरंगा" to "🇮🇳", "भारत" to "🇮🇳",
        "अंगठी" to "💍", "छत्री" to "☂️", "चष्मा" to "👓", "कप" to "☕", "कुलूप" to "🔒", "चावी" to "🔑",
        "घंटा" to "🔔", "शंख" to "🐚", "डमरू" to "🥁", "तबला" to "🥁", "ढोलकी" to "🥁", "बासरी" to "🪈",
        "पैसा" to "💰", "सोन्याची" to "🪙", "हृदय" to "❤️", "डोळा" to "👁️", "कान" to "👂", "हात" to "✋",
        "पाय" to "🦶", "नाक" to "👃", "तोंड" to "👄", "सैनिक" to "🪖", "शेतकरी" to "🧑‍🌾", "डॉक्टर" to "🧑‍⚕️",
        "कॅसेट" to "📼", "कपडे" to "👕", "शर्ट" to "👕", "साडी" to "🥻", "फ्रॉक" to "👗", "बॅग" to "👜",
        "चप्पल" to "🩴", "सॉक्स" to "🧦", "रुमाल" to "🧣", "टोपी" to "🧢", "फोटो" to "🖼️", "रंग" to "🎨",
        "बोट" to "⛵", "ओठ" to "👄", "कैची" to "✂️", "औषध" to "💊", "काच" to "🪟", "पिशवी" to "🛍️",
        "बांबू" to "🎍", "विहीर" to "🪣", "वाचन" to "📖", "गाणे" to "🎵", "संगीत" to "🎶", "हसले" to "😄",
        "नमस्कार" to "🙏", "यश" to "🏆", "स्टार" to "⭐", "तारा" to "⭐", "राजा" to "👑", "राणी" to "👸",
        "ताज" to "👑", "चतुर" to "💡", "प्रार्थना" to "🙏", "व्यायाम" to "🤸", "स्वच्छता" to "✨", "कचरा" to "🗑️",
        "पाच" to "5️⃣", "दोन" to "2️⃣", "चार" to "4️⃣", "सात" to "7️⃣", "एक" to "1️⃣"
    )

    private val categoryFallbackEmoji = mapOf(
        "a" to "🌟", "aa" to "🌞", "i" to "💡", "ii" to "✨", "u" to "🌼",
        "uu" to "🌈", "e" to "🎈", "ai" to "🎨", "o" to "🦚", "au" to "🌿",
        "am" to "🔔", "ah" to "🙏", "ae" to "🏏", "ao" to "⚽",
        "jodakshare" to "🧩", "rakaar" to "🚀", "raphaar" to "🌅",
        "rukaar" to "🌳", "shra" to "👑"
    )

    fun emojiForWord(word: String, categoryId: String? = null): String {
        val clean = word.trim().trimEnd('.', ',', '!', '?', '\'', '"')
        val direct = wordEmojiMap[clean]
        if (direct != null && direct != "Waterfall") return direct
        if (direct == "Waterfall") return "🏞️"
        // Match substring keyword for compound Marathi words (e.g., गुलाबाच्या -> गुलाब)
        wordEmojiMap.entries.firstOrNull { (k, _) -> k.length >= 3 && clean.contains(k) }?.let {
            return if (it.value == "Waterfall") "🏞️" else it.value
        }
        return categoryFallbackEmoji[categoryId] ?: "📖"
    }

    fun emojiForSentence(text: String): String {
        val words = text.split(Regex("[\\s,.!?'\"]+")).filter { it.isNotBlank() }
        for (w in words) {
            val found = wordEmojiMap[w]
            if (found != null) return if (found == "Waterfall") "🏞️" else found
        }
        for (w in words) {
            wordEmojiMap.entries.firstOrNull { (k, _) -> k.length >= 3 && w.contains(k) }?.let {
                return if (it.value == "Waterfall") "🏞️" else it.value
            }
        }
        return "📝"
    }

    fun emojiForPassage(title: String, level: Int): String {
        val direct = emojiForSentence(title)
        if (direct != "📝") return direct
        return when {
            title.contains("शाळा") || title.contains("शिक्षक") || title.contains("पुस्तक") || title.contains("ग्रंथालय") -> "📚"
            title.contains("शिवाजी") || title.contains("संभाजी") || title.contains("तानाजी") || title.contains("राणी") || title.contains("किल्ल") -> "🏰"
            title.contains("चांद्रयान") || title.contains("कलाम") || title.contains("संगणक") || title.contains("विज्ञान") -> "🚀"
            title.contains("पाऊस") || title.contains("इंद्रधनुष्य") -> "🌈"
            title.contains("नदी") || title.contains("पाणी") || title.contains("समुद्र") -> "🌊"
            title.contains("झाड") || title.contains("जंगल") || title.contains("वृक्ष") || title.contains("निसर्ग") -> "🌳"
            title.contains("दिवाळी") || title.contains("गणेश") || title.contains("संक्रांत") || title.contains("सण") -> "🪔"
            title.contains("क्रिकेट") || title.contains("खेळ") || title.contains("व्यायाम") -> "🏏"
            title.contains("वाघ") || title.contains("सिंह") || title.contains("पक्षी") -> "🦚"
            title.contains("शेतकरी") -> "🧑‍🌾"
            title.contains("आंबेडकर") || title.contains("गांधी") || title.contains("सावित्री") || title.contains("तुकाराम") -> "🙏"
            level == 1 -> "🌱"
            level == 2 -> "🌼"
            else -> "🏆"
        }
    }

    /** Picks the matching custom generated cartoon header illustration for each passage. */
    fun storyBannerRes(title: String, text: String): Int {
        val combined = "$title $text"
        return when {
            title.contains("शिवाजी") || title.contains("संभाजी") || title.contains("तानाजी") ||
                title.contains("लक्ष्मीबाई") || title.contains("किल्ल") || title.contains("आंबेडकर") ||
                title.contains("सावित्रीबाई") || title.contains("गांधीजी") || title.contains("तिरंगा") ||
                title.contains("तुकाराम") || title.contains("भारत") -> R.drawable.img_story_history

            title.contains("चांद्रयान") || title.contains("कलाम") || title.contains("संगणक") ||
                title.contains("विज्ञान") || title.contains("अवकाश") || title.contains("मोबाईल") ||
                title.contains("चंद्र") || title.contains("वेळेचे") || title.contains("वाहतूक") ||
                combined.contains("ISRO") -> R.drawable.img_story_science

            else -> R.drawable.img_story_nature
        }
    }
}
