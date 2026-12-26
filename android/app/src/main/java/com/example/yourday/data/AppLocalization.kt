package com.example.yourday.data

import android.content.Context
import java.util.Calendar

data class AppLanguage(
    val code: String,
    val nativeName: String,
    val englishName: String,
    val sampleVoiceGreeting: String
)

val SUPPORTED_LANGUAGES = listOf(
    AppLanguage(
        code = "en-IN",
        nativeName = "English",
        englishName = "English (India)",
        sampleVoiceGreeting = "Good morning! I am Yourday, powered by Sarvam AI. Let's make steady progress today."
    ),
    AppLanguage(
        code = "hi-IN",
        nativeName = "हिन्दी",
        englishName = "Hindi",
        sampleVoiceGreeting = "सुप्रभात! मैं योरडे हूँ, सर्वम एआई द्वारा संचालित। चलिए आज का दिन शानदार बनाते हैं।"
    ),
    AppLanguage(
        code = "ta-IN",
        nativeName = "தமிழ்",
        englishName = "Tamil",
        sampleVoiceGreeting = "காலை வணக்கம்! நான் உங்கள் யுவர்டே, சர்வம் ஏஐ மூலம் இயங்குகிறேன். இன்று உங்கள் இலக்குகளை முடிப்போம்."
    ),
    AppLanguage(
        code = "te-IN",
        nativeName = "తెలుగు",
        englishName = "Telugu",
        sampleVoiceGreeting = "శుభోదయం! నేను మీ యువర్‌డే, సర్వం ఏఐతో పనిచేస్తున్నాను. ఈరోజు మీ పనులను సులభంగా పూర్తి చేద్దాం."
    ),
    AppLanguage(
        code = "kn-IN",
        nativeName = "ಕನ್ನಡ",
        englishName = "Kannada",
        sampleVoiceGreeting = "ಶುಭೋದಯ! ನಾನು ನಿಮ್ಮ ಯುವರ್‌ಡೇ, ಸರ್ವಂ ಎಐ ನಿಂದ ಚಾಲಿತವಾಗಿದೆ. ಇಂದಿನ ಕೆಲಸಗಳನ್ನು ಸುಲಭವಾಗಿ ಮುಗಿಸೋಣ."
    ),
    AppLanguage(
        code = "ml-IN",
        nativeName = "മലയാളം",
        englishName = "Malayalam",
        sampleVoiceGreeting = "സുപ്രഭാതം! ഞാൻ യുവർഡേ ആണ്, സർവം എഐ പിന്തുണയോടെ. ഇന്നത്തെ ലക്ഷ്യങ്ങൾ നമുക്ക് പൂർത്തിയാക്കാം."
    )
)

data class LocalizedStrings(
    val helloGoodMorning: String,
    val askNameTitle: String,
    val namePlaceholder: String,
    val continueLabel: String,
    val chooseLanguageTitle: String,
    val chooseLanguageSubtitle: String,
    val previewVoice: String,
    val getStarted: String,
    val goodMorningPrefix: String,
    val taglineLine1: String,
    val taglineLine2: String,
    val taglineLine3: String,
    val heroSubtitle: String,
    val aiCoveredPrefix: String,
    val aiCoveredSuffix: String,
    val letsGo: String,
    val listen: String,
    val viewCalendar: String,
    val letsDoIt: String,
    val yourProgress: String,
    val thisWeek: String,
    val homeTab: String,
    val tasksTab: String,
    val chatTab: String,
    val focusTab: String,
    val progressTab: String,
    val calendarTab: String,
    val settingsTab: String
)

fun stringsForLanguage(code: String): LocalizedStrings = when (code) {
    "hi-IN" -> LocalizedStrings(
        helloGoodMorning = "नमस्ते और सुप्रभात!",
        askNameTitle = "हम आपको किस नाम से बुलाएँ?",
        namePlaceholder = "अपना नाम लिखें...",
        continueLabel = "आगे बढ़ें →",
        chooseLanguageTitle = "अपनी भाषा चुनें",
        chooseLanguageSubtitle = "Yourday और Sarvam वॉइस एजेंट इसी भाषा में बात करेंगे।",
        previewVoice = "आवाज़ सुनें",
        getStarted = "शुरू करें →",
        goodMorningPrefix = "सुप्रभात",
        taglineLine1 = "आपका दिन.",
        taglineLine2 = "आपकी रफ़्तार.",
        taglineLine3 = "आपकी प्रगति.",
        heroSubtitle = "चलिए आज आपकी योजनाओं को उपलब्धियों में बदलते हैं।",
        aiCoveredPrefix = "मैंने सब संभाल लिया है! आपके पास",
        aiCoveredSuffix = "कार्य हैं। क्या हम शुरू करें?",
        letsGo = "चलिए शुरू करें →",
        listen = "सुनें",
        viewCalendar = "कैलेंडर देखें →",
        letsDoIt = "शुरू करें",
        yourProgress = "आपकी प्रगति",
        thisWeek = "इस सप्ताह",
        homeTab = "होम",
        tasksTab = "कार्य",
        chatTab = "एआई चैट",
        focusTab = "फ़ोकस",
        progressTab = "प्रगति",
        calendarTab = "कैलेंडर",
        settingsTab = "सेटिंग्स"
    )
    "ta-IN" -> LocalizedStrings(
        helloGoodMorning = "வணக்கம், காலை வணக்கம்!",
        askNameTitle = "உங்களை எந்தப் பெயரில் அழைக்கலாம்?",
        namePlaceholder = "உங்கள் பெயரை உள்ளிடவும்...",
        continueLabel = "தொடரவும் →",
        chooseLanguageTitle = "உங்கள் மொழியைத் தேர்ந்தெடுக்கவும்",
        chooseLanguageSubtitle = "Yourday மற்றும் Sarvam குரல் முகவர்கள் இந்த மொழியில் பேசும்.",
        previewVoice = "குரலைக் கேட்க",
        getStarted = "தொடங்கலாம் →",
        goodMorningPrefix = "காலை வணக்கம்",
        taglineLine1 = "உங்கள் நாள்.",
        taglineLine2 = "உங்கள் வேகம்.",
        taglineLine3 = "உங்கள் முன்னேற்றம்.",
        heroSubtitle = "இன்று உங்கள் திட்டங்களை வெற்றிகளாக மாற்றுவோம்.",
        aiCoveredPrefix = "நான் பார்த்துக்கொள்கிறேன்! உங்களுக்கு",
        aiCoveredSuffix = "பணிகள் உள்ளன. தொடங்கலாமா?",
        letsGo = "தொடங்கலாம் →",
        listen = "கேட்க",
        viewCalendar = "நாட்காட்டி →",
        letsDoIt = "செய்வோம்",
        yourProgress = "உங்கள் முன்னேற்றம்",
        thisWeek = "இந்த வாரம்",
        homeTab = "முகப்பு",
        tasksTab = "பணிகள்",
        chatTab = "AI அரட்டை",
        focusTab = "கவனம்",
        progressTab = "முன்னேற்றம்",
        calendarTab = "நாட்காட்டி",
        settingsTab = "அமைப்புகள்"
    )
    "te-IN" -> LocalizedStrings(
        helloGoodMorning = "నమస్కారం & శుభోదయం!",
        askNameTitle = "మిమ్మల్ని ఏ పేరుతో పిలవాలి?",
        namePlaceholder = "మీ పేరు టైప్ చేయండి...",
        continueLabel = "కొనసాగించు →",
        chooseLanguageTitle = "మీ భాషను ఎంచుకోండి",
        chooseLanguageSubtitle = "Yourday మరియు Sarvam వాయిస్ ఏజెంట్లు ఈ భాషలో మాట్లాడతాయి.",
        previewVoice = "వాయిస్ వినండి",
        getStarted = "ప్రారంభించండి →",
        goodMorningPrefix = "శుభోదయం",
        taglineLine1 = "మీ రోజు.",
        taglineLine2 = "మీ వేగం.",
        taglineLine3 = "మీ పురోగతి.",
        heroSubtitle = "ఈరోజు మీ ప్రణాళికలను విజయాలుగా మారుద్దాం.",
        aiCoveredPrefix = "నేను చూసుకుంటాను! మీకు",
        aiCoveredSuffix = "పనులు ఉన్నాయి. ప్రారంభిద్దామా?",
        letsGo = "ప్రారంభిద్దాం →",
        listen = "వినండి",
        viewCalendar = "క్యాలెండర్ →",
        letsDoIt = "చేద్దాం",
        yourProgress = "మీ పురోగతి",
        thisWeek = "ఈ వారం",
        homeTab = "హోమ్",
        tasksTab = "పనులు",
        chatTab = "AI చాట్",
        focusTab = "ఫోకస్",
        progressTab = "పురోగతి",
        calendarTab = "క్యాలెండర్",
        settingsTab = "సెట్టింగ్స్"
    )
    "kn-IN" -> LocalizedStrings(
        helloGoodMorning = "ನಮಸ್ಕಾರ ಮತ್ತು ಶುಭೋದಯ!",
        askNameTitle = "ನಿಮ್ಮನ್ನು ಯಾವ ಹೆಸರಿನಿಂದ ಕರೆಯಬೇಕು?",
        namePlaceholder = "ನಿಮ್ಮ ಹೆಸರನ್ನು ನಮೂದಿಸಿ...",
        continueLabel = "ಮುಂದುವರಿಸಿ →",
        chooseLanguageTitle = "ನಿಮ್ಮ ಭಾಷೆಯನ್ನು ಆಯ್ಕೆಮಾಡಿ",
        chooseLanguageSubtitle = "Yourday ಮತ್ತು Sarvam ಧ್ವನಿ ಏಜೆಂಟ್‌ಗಳು ಈ ಭಾಷೆಯಲ್ಲಿ ಮಾತನಾಡುತ್ತವೆ.",
        previewVoice = "ಧ್ವನಿ ಕೇಳಿ",
        getStarted = "ಪ್ರಾರಂಭಿಸಿ →",
        goodMorningPrefix = "ಶುಭೋದಯ",
        taglineLine1 = "ನಿಮ್ಮ ದಿನ.",
        taglineLine2 = "ನಿಮ್ಮ ವೇಗ.",
        taglineLine3 = "ನಿಮ್ಮ ಪ್ರಗತಿ.",
        heroSubtitle = "ಇಂದು ನಿಮ್ಮ ಯೋಜನೆಗಳನ್ನು ಸಾಧನೆಗಳನ್ನಾಗಿ ಮಾಡೋಣ.",
        aiCoveredPrefix = "ನಾನು ನೋಡಿಕೊಳ್ಳುತ್ತೇನೆ! ನಿಮಗೆ",
        aiCoveredSuffix = "ಕೆಲಸಗಳಿವೆ. ಪ್ರಾರಂಭಿಸೋಣವೇ?",
        letsGo = "ಹೋಗೋಣ →",
        listen = "ಕೇಳಿ",
        viewCalendar = "ಕ್ಯಾಲೆಂಡರ್ →",
        letsDoIt = "ಮಾಡೋಣ",
        yourProgress = "ನಿಮ್ಮ ಪ್ರಗತಿ",
        thisWeek = "ಈ ವಾರ",
        homeTab = "ಹೋಮ್",
        tasksTab = "ಕೆಲಸಗಳು",
        chatTab = "AI ಚಾಟ್",
        focusTab = "ಫೋಕಸ್",
        progressTab = "ಪ್ರಗತಿ",
        calendarTab = "ಕ್ಯಾಲೆಂಡರ್",
        settingsTab = "ಸೆಟ್ಟಿಂಗ್ಸ್"
    )
    "ml-IN" -> LocalizedStrings(
        helloGoodMorning = "നമസ്കാരം & സുപ്രഭാതം!",
        askNameTitle = "നിങ്ങളെ എന്താണ് വിളിക്കേണ്ടത്?",
        namePlaceholder = "നിങ്ങളുടെ പേര് നൽകുക...",
        continueLabel = "തുടരുക →",
        chooseLanguageTitle = "നിങ്ങളുടെ ഭാഷ തിരഞ്ഞെടുക്കുക",
        chooseLanguageSubtitle = "Yourday ഉം Sarvam വോയ്‌സ് ഏജന്റുകളും ഈ ഭാഷയിൽ സംസാരിക്കും.",
        previewVoice = "ശബ്ദം കേൾക്കൂ",
        getStarted = "ആരംഭിക്കുക →",
        goodMorningPrefix = "സുപ്രഭാതം",
        taglineLine1 = "നിങ്ങളുടെ ദിവസം.",
        taglineLine2 = "നിങ്ങളുടെ വേഗത.",
        taglineLine3 = "നിങ്ങളുടെ പുരോഗതി.",
        heroSubtitle = "ഇന്ന് നിങ്ങളുടെ പദ്ധതികൾ നേട്ടങ്ങളാക്കി മാറ്റാം.",
        aiCoveredPrefix = "ഞാൻ കൂടെയുണ്ട്! നിങ്ങൾക്ക്",
        aiCoveredSuffix = "ടാസ്ക്കുകൾ ഉണ്ട്. തുടങ്ങാമോ?",
        letsGo = "തുടങ്ങാം →",
        listen = "കേൾക്കുക",
        viewCalendar = "കലണ്ടർ →",
        letsDoIt = "ചെയ്യാം",
        yourProgress = "നിങ്ങളുടെ പുരോഗതി",
        thisWeek = "ഈ ആഴ്ച",
        homeTab = "ഹോം",
        tasksTab = "ടാസ്ക്കുകൾ",
        chatTab = "AI ചാറ്റ്",
        focusTab = "ഫോക്കസ്",
        progressTab = "പുരോഗതി",
        calendarTab = "കലണ്ടർ",
        settingsTab = "ക്രമീകരണങ്ങൾ"
    )
    else -> LocalizedStrings(
        helloGoodMorning = "Hello & Good Morning!",
        askNameTitle = "What should we call you?",
        namePlaceholder = "Type your name...",
        continueLabel = "Continue →",
        chooseLanguageTitle = "Select your language",
        chooseLanguageSubtitle = "Yourday & Sarvam voice agents will speak and plan with you in this language.",
        previewVoice = "Preview Voice",
        getStarted = "Get Started →",
        goodMorningPrefix = "Good Morning",
        taglineLine1 = "Your Day.",
        taglineLine2 = "Your Pace.",
        taglineLine3 = "Your Progress.",
        heroSubtitle = "Let's turn your plans into accomplishments today.",
        aiCoveredPrefix = "I've got you covered! You have",
        aiCoveredSuffix = "tasks, an event, and an upcoming deadline. Shall we get started?",
        letsGo = "Let's go →",
        listen = "Listen",
        viewCalendar = "View calendar →",
        letsDoIt = "Let's do it",
        yourProgress = "Your Progress",
        thisWeek = "This week",
        homeTab = "Home",
        tasksTab = "Tasks",
        chatTab = "Yourday AI",
        focusTab = "Focus",
        progressTab = "Progress",
        calendarTab = "Calendar",
        settingsTab = "Settings"
    )
}

data class SarvamSpeaker(
    val id: String,
    val displayName: String,
    val style: String
)

val SARVAM_SPEAKERS = listOf(
    SarvamSpeaker("priya", "Priya", "Warm & Natural"),
    SarvamSpeaker("shubh", "Shubh", "Calm & Clear"),
    SarvamSpeaker("kavya", "Kavya", "Friendly"),
    SarvamSpeaker("aditya", "Aditya", "Crisp"),
    SarvamSpeaker("ishita", "Ishita", "Expressive"),
    SarvamSpeaker("rohan", "Rohan", "Steady")
)

fun timeOfDayGreeting(
    languageCode: String,
    hourOfDay: Int = Calendar.getInstance().get(Calendar.HOUR_OF_DAY)
): String {
    val slot = when (hourOfDay) {
        in 5..11 -> 0 // Morning
        in 12..16 -> 1 // Afternoon
        in 17..20 -> 2 // Evening
        else -> 3 // Night
    }
    return when (languageCode) {
        "hi-IN" -> listOf("सुप्रभात", "शुभ दोपहर", "शुभ संध्या", "शुभ रात्रि")[slot]
        "ta-IN" -> listOf("காலை வணக்கம்", "மதிய வணக்கம்", "மாலை வணக்கம்", "இனிய இரவு")[slot]
        "te-IN" -> listOf("శుభోదయం", "శుభ మధ్యాహ్నం", "శుభ సాయంత్రం", "శుభ రాత్రి")[slot]
        "kn-IN" -> listOf("ಶುಭೋದಯ", "ಶುಭ ಮಧ್ಯಾಹ್ನ", "ಶುಭ ಸಂಜೆ", "ಶುಭ ರಾತ್ರಿ")[slot]
        "ml-IN" -> listOf("സുപ്രഭാതം", "ശുഭ ഉച്ചയ്ക്ക്", "ശുഭ സന്ധ്യ", "ശുഭ രാത്രി")[slot]
        else -> listOf("Good Morning", "Good Afternoon", "Good Evening", "Good Night")[slot]
    }
}

fun conciseVoiceGreeting(
    languageCode: String,
    userName: String,
    pendingCount: Int,
    hourOfDay: Int = Calendar.getInstance().get(Calendar.HOUR_OF_DAY)
): String {
    val name = userName.ifBlank { "Friend" }
    val greet = timeOfDayGreeting(languageCode, hourOfDay)
    return when (languageCode) {
        "hi-IN" -> "$greet, $name! आज आपके पास $pendingCount काम हैं। चलिए 5 मिनट में शुरुआत करते हैं।"
        "ta-IN" -> "$greet, $name! இன்று உங்களுக்கு $pendingCount பணிகள் உள்ளன. 5 நிமிடத்தில் தொடங்கலாமா?"
        "te-IN" -> "$greet, $name! ఈరోజు మీకు $pendingCount పనులు ఉన్నాయి. 5 నిమిషాలతో ప్రారంభిద్దామా?"
        "kn-IN" -> "$greet, $name! ಇಂದು ನಿಮಗೆ $pendingCount ಕೆಲಸಗಳಿವೆ. 5 ನಿಮಿಷದೊಂದಿಗೆ ಪ್ರಾರಂಭಿಸೋಣವೇ?"
        "ml-IN" -> "$greet, $name! ഇന്ന് നിങ്ങൾക്ക് $pendingCount ടാസ്ക്കുകൾ ഉണ്ട്. 5 മിനിറ്റ് കൊണ്ട് തുടങ്ങാമോ?"
        else -> "$greet, $name! You have $pendingCount tasks lined up. Ready for a quick 5-minute start?"
    }
}

class AppPreferences(context: Context) {
    private val prefs = context.getSharedPreferences("yourday_prefs", Context.MODE_PRIVATE)

    var userName: String
        get() = prefs.getString("user_name", "") ?: ""
        set(value) = prefs.edit().putString("user_name", value.trim()).apply()

    var languageCode: String
        get() = prefs.getString("language_code", "en-IN") ?: "en-IN"
        set(value) = prefs.edit().putString("language_code", value).apply()

    var speakerId: String
        get() = prefs.getString("speaker_id", "priya") ?: "priya"
        set(value) = prefs.edit().putString("speaker_id", value).apply()

    var isVoiceMuted: Boolean
        get() = prefs.getBoolean("voice_muted", false)
        set(value) = prefs.edit().putBoolean("voice_muted", value).apply()

    var onboardingCompleted: Boolean
        get() = prefs.getBoolean("onboarding_completed", false)
        set(value) = prefs.edit().putBoolean("onboarding_completed", value).apply()
}
