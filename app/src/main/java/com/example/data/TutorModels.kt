package com.example.data

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoStories
import androidx.compose.material.icons.rounded.Biotech
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.Calculate
import androidx.compose.material.icons.rounded.Code
import androidx.compose.material.icons.rounded.Explore
import androidx.compose.material.icons.rounded.HistoryEdu
import androidx.compose.material.icons.rounded.Language
import androidx.compose.material.icons.rounded.Public
import androidx.compose.material.icons.rounded.Science
import androidx.compose.material.icons.rounded.Translate
import androidx.compose.ui.graphics.vector.ImageVector
import java.util.Locale

enum class TutorLanguage(
    val code: String,
    val displayName: String,
    val nativeLabel: String,
    val shortBadge: String,
    val localeTag: String
) {
    ENGLISH(
        code = "en",
        displayName = "English",
        nativeLabel = "English",
        shortBadge = "EN",
        localeTag = "en-IN"
    ),
    TELUGU(
        code = "te",
        displayName = "Telugu",
        nativeLabel = "తెలుగు",
        shortBadge = "తెలుగు",
        localeTag = "te-IN"
    ),
    HINDI(
        code = "hi",
        displayName = "Hindi",
        nativeLabel = "हिन्दी",
        shortBadge = "हिन्दी",
        localeTag = "hi-IN"
    );

    fun toLocale(): Locale = Locale.forLanguageTag(localeTag)

    fun greetingMessage(level: LearningLevel): String = when (this) {
        ENGLISH -> buildString {
            append("Hello! Welcome to **Vidya Tutor** — I'm so glad to learn with you today.\n\n")
            append("Which **subject** and **topic** would you like to explore? ")
            if (level == LearningLevel.UNSPECIFIED) {
                append("Also, please let me know which **class or learning level** you are studying in so I can explain everything step by step with simple examples!")
            } else {
                append("I have your level set to **${level.label}**, and you can tap any subject below, type a question, or tap the mic to ask by voice.")
            }
        }

        TELUGU -> buildString {
            append("నమస్కారం! **విద్యా ట్యూటర్ (Vidya Tutor)** కు స్వాగతం — ఈరోజు మీతో కలిసి నేర్చుకోవడం నాకు చాలా ఆనందంగా ఉంది.\n\n")
            append("మీరు ఏ **సబ్జెక్ట్ (Subject)** మరియు ఏ **టాపిక్ (Topic)** నేర్చుకోవాలనుకుంటున్నారు? ")
            if (level == LearningLevel.UNSPECIFIED) {
                append("అలాగే, మీరు ఏ **తరగతి (Class)** లేదా స్థాయిలో చదువుతున్నారో చెబితే, నేను ప్రతి విషయాన్ని సులభమైన ఉదాహరణలతో దశలవారీగా వివరిస్తాను!")
            } else {
                append("మీ స్థాయి **${level.label}** గా సెట్ చేయబడింది. కింద ఉన్న సబ్జెక్ట్ ఎంచుకోండి, మీ ప్రశ్న టైప్ చేయండి లేదా మైక్ నొక్కి మాట్లాడండి.")
            }
        }

        HINDI -> buildString {
            append("नमस्ते! **विद्या ट्यूटर (Vidya Tutor)** में आपका स्वागत है — आज आपके साथ सीखने में मुझे बहुत खुशी हो रही है।\n\n")
            append("आप आज कौन-सा **विषय (Subject)** और **टॉपिक (Topic)** सीखना चाहते हैं? ")
            if (level == LearningLevel.UNSPECIFIED) {
                append("कृपया यह भी बताएं कि आप किस **कक्षा (Class)** या स्तर में पढ़ रहे हैं, ताकि मैं आपको आसान भाषा और उदाहरणों के साथ चरण-दर-चरण समझा सकूँ!")
            } else {
                append("आपका स्तर **${level.label}** सेट है। आप नीचे कोई विषय चुन सकते हैं, अपना प्रश्न टाइप कर सकते हैं या माइक दबाकर बोलकर पूछ सकते हैं।")
            }
        }
    }

    companion object {
        fun fromCode(code: String?): TutorLanguage =
            entries.firstOrNull { it.code == code } ?: ENGLISH
    }
}

enum class LearningLevel(
    val id: String,
    val label: String,
    val shortLabel: String,
    val description: String
) {
    UNSPECIFIED(
        id = "unspecified",
        label = "Select Class",
        shortLabel = "Class?",
        description = "Tell Vidya Tutor your grade for tailored lessons"
    ),
    PRIMARY_1_5(
        id = "primary",
        label = "Classes 1–5 (Primary)",
        shortLabel = "Class 1–5",
        description = "Story-like explanations, fun everyday examples"
    ),
    MIDDLE_6_8(
        id = "middle",
        label = "Classes 6–8 (Middle)",
        shortLabel = "Class 6–8",
        description = "Clear foundational concepts with visual steps"
    ),
    HIGH_9_10(
        id = "high",
        label = "Classes 9–10 (High School)",
        shortLabel = "Class 9–10",
        description = "Board-exam clarity, derivations & practice"
    ),
    SENIOR_11_12(
        id = "senior",
        label = "Classes 11–12 (Intermediate)",
        shortLabel = "Class 11–12",
        description = "In-depth formulas, mechanisms & applications"
    ),
    COLLEGE_EXAM(
        id = "college",
        label = "College / Competitive",
        shortLabel = "College",
        description = "Analytical problem-solving & core intuition"
    ),
    SELF_LEARNER(
        id = "self",
        label = "Curious Self-Learner",
        shortLabel = "Self-Learner",
        description = "Intuitive, jargon-free conceptual mastery"
    );

    companion object {
        val selectableLevels: List<LearningLevel> = entries.filter { it != UNSPECIFIED }

        fun fromId(id: String?): LearningLevel =
            entries.firstOrNull { it.id == id } ?: UNSPECIFIED
    }
}

enum class SubjectTone {
    INDIGO, SAFFRON, SAGE, TERRACOTTA
}

data class TutorSubject(
    val id: String,
    val name: String,
    val teluguName: String,
    val hindiName: String,
    val tagline: String,
    val icon: ImageVector,
    val tone: SubjectTone,
    val sampleTopics: List<String>,
    val isCustom: Boolean = false
) {
    fun localizedSubtitle(language: TutorLanguage): String = when (language) {
        TutorLanguage.ENGLISH -> tagline
        TutorLanguage.TELUGU -> teluguName
        TutorLanguage.HINDI -> hindiName
    }
}

object SubjectCatalog {
    val allSubjects: List<TutorSubject> = listOf(
        TutorSubject(
            id = "math",
            name = "Mathematics",
            teluguName = "గణితం",
            hindiName = "गणित",
            tagline = "Numbers, Algebra & Geometry",
            icon = Icons.Rounded.Calculate,
            tone = SubjectTone.INDIGO,
            sampleTopics = listOf(
                "Fractions & Decimals",
                "Linear & Quadratic Equations",
                "Pythagoras Theorem & Triangles",
                "Trigonometry Basics",
                "Probability & Statistics"
            )
        ),
        TutorSubject(
            id = "physics",
            name = "Physics",
            teluguName = "భౌతిక శాస్త్రం",
            hindiName = "भौतिक विज्ञान",
            tagline = "Motion, Light & Electricity",
            icon = Icons.Rounded.Bolt,
            tone = SubjectTone.SAFFRON,
            sampleTopics = listOf(
                "Newton's Laws of Motion",
                "Reflection & Refraction of Light",
                "Ohm's Law & Electric Circuits",
                "Work, Energy & Power",
                "Gravitation & Orbits"
            )
        ),
        TutorSubject(
            id = "chemistry",
            name = "Chemistry",
            teluguName = "రసాయన శాస్త్రం",
            hindiName = "रसायन विज्ञान",
            tagline = "Atoms, Reactions & Elements",
            icon = Icons.Rounded.Science,
            tone = SubjectTone.SAGE,
            sampleTopics = listOf(
                "Atoms, Molecules & Valency",
                "Acids, Bases & Salts",
                "Balancing Chemical Equations",
                "Periodic Table Trends",
                "Carbon & Its Compounds"
            )
        ),
        TutorSubject(
            id = "biology",
            name = "Biology",
            teluguName = "జీవ శాస్త్రం",
            hindiName = "जीव विज्ञान",
            tagline = "Cells, Plants & Human Body",
            icon = Icons.Rounded.Biotech,
            tone = SubjectTone.SAGE,
            sampleTopics = listOf(
                "Cell Structure & Organelles",
                "Photosynthesis Step by Step",
                "Human Digestive & Circulatory System",
                "Genetics & Heredity",
                "Ecosystems & Food Chains"
            )
        ),
        TutorSubject(
            id = "english",
            name = "English",
            teluguName = "ఇంగ్లీష్",
            hindiName = "अंग्रेज़ी",
            tagline = "Grammar, Writing & Literature",
            icon = Icons.Rounded.AutoStories,
            tone = SubjectTone.INDIGO,
            sampleTopics = listOf(
                "Tenses Made Simple",
                "Active & Passive Voice",
                "Essay & Paragraph Writing",
                "Parts of Speech",
                "Reading Comprehension Tips"
            )
        ),
        TutorSubject(
            id = "telugu",
            name = "Telugu",
            teluguName = "తెలుగు భాష & వ్యాకరణం",
            hindiName = "तेलुगु भाषा",
            tagline = "తెలుగు వ్యాకరణం & సాహిత్యం",
            icon = Icons.Rounded.Translate,
            tone = SubjectTone.SAFFRON,
            sampleTopics = listOf(
                "సంధులు (Sandhulu)",
                "సమాసాలు (Samasalu)",
                "అలంకారాలు (Alankaralu)",
                "తెలుగు పద్యాలు & భావాలు",
                "వ్యాస రచన (Essay Writing)"
            )
        ),
        TutorSubject(
            id = "hindi",
            name = "Hindi",
            teluguName = "హిందీ భాష",
            hindiName = "हिन्दी व्याकरण एवं साहित्य",
            tagline = "हिन्दी व्याकरण, लेखन और कविता",
            icon = Icons.Rounded.Language,
            tone = SubjectTone.TERRACOTTA,
            sampleTopics = listOf(
                "संधि और समास (Sandhi & Samas)",
                "काल और क्रिया (Tenses & Verbs)",
                "मुहावरे और लोकोक्तियाँ",
                "पत्र एवं अनुच्छेद लेखन",
                "अलंकार परिचय"
            )
        ),
        TutorSubject(
            id = "history",
            name = "History",
            teluguName = "చరిత్ర",
            hindiName = "इतिहास",
            tagline = "Civilizations, Empires & Freedom",
            icon = Icons.Rounded.HistoryEdu,
            tone = SubjectTone.TERRACOTTA,
            sampleTopics = listOf(
                "Indus Valley Civilization",
                "Indian Freedom Movement",
                "Mauryan & Gupta Empires",
                "Industrial Revolution",
                "World History Timelines"
            )
        ),
        TutorSubject(
            id = "geography",
            name = "Geography",
            teluguName = "భూగోళ శాస్త్రం",
            hindiName = "भूगोल",
            tagline = "Earth, Climate, Rivers & Maps",
            icon = Icons.Rounded.Public,
            tone = SubjectTone.SAGE,
            sampleTopics = listOf(
                "Indian Monsoons & Climate",
                "Layers of Earth & Plate Tectonics",
                "Major Rivers & Soil Types",
                "Latitudes, Longitudes & Time Zones",
                "Water Cycle & Conservation"
            )
        ),
        TutorSubject(
            id = "cs",
            name = "Computer Science",
            teluguName = "కంప్యూటర్ సైన్స్",
            hindiName = "कंप्यूटर विज्ञान",
            tagline = "Logic, Coding & Data Structures",
            icon = Icons.Rounded.Code,
            tone = SubjectTone.INDIGO,
            sampleTopics = listOf(
                "Binary Numbers & Logic Gates",
                "Python Basics & Loops",
                "Algorithms & Flowcharts",
                "How the Internet Works",
                "SQL & Database Fundamentals"
            )
        ),
        TutorSubject(
            id = "other",
            name = "Other Subjects",
            teluguName = "ఇతర సబ్జెక్టులు",
            hindiName = "अन्य विषय",
            tagline = "Economics, Civics, Arts & More",
            icon = Icons.Rounded.Explore,
            tone = SubjectTone.SAFFRON,
            sampleTopics = listOf(
                "Indian Constitution & Civics",
                "Basic Economics: Supply & Demand",
                "Environmental Studies",
                "General Knowledge & Astronomy"
            ),
            isCustom = true
        )
    )
}

data class ChatMessage(
    val id: String,
    val isFromTutor: Boolean,
    val text: String,
    val subjectTag: String? = null,
    val isStreaming: Boolean = false,
    val isGreeting: Boolean = false,
    val timestampMs: Long = System.currentTimeMillis()
)

enum class QuizDifficulty(val label: String) {
    FOUNDATIONAL("Foundational"),
    STANDARD("Standard"),
    CHALLENGE("Challenge")
}

data class QuizQuestion(
    val id: Int,
    val question: String,
    val options: List<String>,
    val correctOptionIndex: Int,
    val hint: String,
    val explanation: String,
    val commonMistakeNote: String
)

data class QuizSession(
    val subject: String,
    val topic: String,
    val language: TutorLanguage,
    val level: LearningLevel,
    val difficulty: QuizDifficulty,
    val questions: List<QuizQuestion>
)

sealed interface QuizUiState {
    data object Setup : QuizUiState
    data class Loading(val subject: String, val topic: String) : QuizUiState
    data class Active(
        val session: QuizSession,
        val currentIndex: Int = 0,
        val selectedAnswers: Map<Int, Int> = emptyMap(),
        val showHint: Boolean = false,
        val isCompleted: Boolean = false
    ) : QuizUiState {
        val currentQuestion: QuizQuestion
            get() = session.questions[currentIndex]

        val selectedOptionForCurrent: Int?
            get() = selectedAnswers[currentIndex]

        val correctCount: Int
            get() = session.questions.indices.count { index ->
                selectedAnswers[index] == session.questions[index].correctOptionIndex
            }
    }

    data class Error(val message: String, val subject: String, val topic: String) : QuizUiState
}

enum class TutorTab {
    CHAT,
    SUBJECTS,
    QUIZ
}
