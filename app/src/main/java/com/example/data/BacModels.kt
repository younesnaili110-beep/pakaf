package com.example.data

import androidx.annotation.Keep
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp

// All 9 Algerian Baccalaureate Streams (شعب البكالوريا الجزائرية)
enum class BacStream(
    val id: String,
    val titleAr: String,
    val shortAr: String,
    val coreSubjects: List<String>
) {
    SE("SE", "علوم تجريبية", "ع. تجريبية", listOf("علوم الطبيعة والحياة", "الفيزياء", "الرياضيات", "الفلسفة", "اللغة العربية", "التاريخ والجغرافيا", "العلوم الإسلامية", "اللغة الإنجليزية", "اللغة الفرنسية")),
    MT("MT", "رياضيات", "رياضيات", listOf("الرياضيات", "الفيزياء", "علوم الطبيعة والحياة", "الفلسفة", "اللغة العربية", "التاريخ والجغرافيا", "العلوم الإسلامية", "اللغة الإنجليزية")),
    TM_GC("TM_GC", "تقني رياضي - هندسة مدنية", "هندسة مدنية", listOf("الهندسة المدنية", "الرياضيات", "الفيزياء", "الفلسفة", "التاريخ والجغرافيا", "العلوم الإسلامية")),
    TM_GE("TM_GE", "تقني رياضي - هندسة كهربائية", "هندسة كهربائية", listOf("الهندسة الكهربائية", "الرياضيات", "الفيزياء", "الفلسفة", "التاريخ والجغرافيا", "العلوم الإسلامية")),
    TM_GM("TM_GM", "تقني رياضي - هندسة ميكانيكية", "هندسة ميكانيكية", listOf("الهندسة الميكانيكية", "الرياضيات", "الفيزياء", "الفلسفة", "التاريخ والجغرافيا", "العلوم الإسلامية")),
    TM_GP("TM_GP", "تقني رياضي - هندسة الطرائق", "هندسة الطرائق", listOf("هندسة الطرائق", "الرياضيات", "الفيزياء", "الفلسفة", "التاريخ والجغرافيا", "العلوم الإسلامية")),
    GE("GE", "تسيير واقتصاد", "تسيير واقتصاد", listOf("التسيير المحاسبي والمالي", "الاقتصاد والمناجمنت", "القانون", "الرياضيات", "التاريخ والجغرافيا", "الفلسفة", "العلوم الإسلامية")),
    LP("LP", "آداب وفلسفة", "آداب وفلسفة", listOf("الفلسفة", "اللغة العربية", "التاريخ والجغرافيا", "العلوم الإسلامية", "اللغة الفرنسية", "اللغة الإنجليزية")),
    LE("LE", "لغات أجنبية", "لغات أجنبية", listOf("اللغة الإنجليزية", "اللغة الفرنسية", "اللغة الإسبانية / الألمانية", "اللغة العربية", "الفلسفة", "التاريخ والجغرافيا", "العلوم الإسلامية"));

    companion object {
        fun fromId(raw: String): BacStream =
            entries.firstOrNull { it.id == raw } ?: SE
    }
}

enum class RankTier(
    val id: String,
    val titleAr: String,
    val minXp: Long
) {
    BRONZE("bronze", "برونزي", 0L),
    SILVER("silver", "فضي", 250L),
    GOLD("gold", "ذهبي", 600L),
    PLATINUM("platinum", "بلاتيني", 1200L),
    DIAMOND("diamond", "ماسي", 2200L),
    MASTER("master", "أستاذ الباك", 3500L);

    companion object {
        fun fromXp(xp: Long): RankTier =
            entries.lastOrNull { xp >= it.minXp } ?: BRONZE

        fun fromId(raw: String): RankTier =
            entries.firstOrNull { it.id == raw } ?: BRONZE

        fun nextTier(current: RankTier): RankTier? {
            val idx = entries.indexOf(current)
            return if (idx in 0 until entries.lastIndex) entries[idx + 1] else null
        }
    }
}

enum class EnergyMode(val id: String, val labelAr: String, val hintAr: String) {
    HIGH("high", "طاقة عالية", "ركز على المسائل العميقة والدروس الثقيلة"),
    MEDIUM("medium", "طاقة متوسطة", "توازن بين الملخصات والتمارين النموذجية"),
    LOW("low", "طاقة منخفضة", "بطاقات المراجعة، القراءة الصوتية، ومراجعة خفيفة");

    companion object {
        fun fromId(raw: String): EnergyMode =
            entries.firstOrNull { it.id == raw } ?: MEDIUM
    }
}

enum class DailyStage(val id: String, val labelAr: String) {
    MORNING("morning", "الفترة الصباحية"),
    AFTERNOON("afternoon", "فترة المساء"),
    EVENING("evening", "فترة الليل");

    companion object {
        fun fromId(raw: String): DailyStage =
            entries.firstOrNull { it.id == raw } ?: MORNING
    }
}

enum class ReviewStatus(val id: String, val labelAr: String) {
    NOT_STARTED("not_started", "لم تبدأ"),
    IN_PROGRESS("in_progress", "قيد المراجعة"),
    MASTERED("mastered", "متقن");

    companion object {
        fun fromId(raw: String): ReviewStatus =
            entries.firstOrNull { it.id == raw } ?: NOT_STARTED
    }
}

// --- FIRESTORE DATA CLASSES ---

@Keep
@IgnoreExtraProperties
data class UserProfile(
    @DocumentId val id: String = "",
    val userId: String = "",
    val displayName: String = "طالب بكالوريا",
    val streamId: String = BacStream.SE.id,
    val xp: Long = 0L,
    val rank: String = RankTier.BRONZE.id,
    val streakDays: Long = 1L,
    val totalFocusMinutes: Long = 0L,
    val energyMode: String = EnergyMode.MEDIUM.id,
    val nightBeforeMode: Boolean = false,
    val accentTheme: String = "aurora",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class LeaderboardEntry(
    @DocumentId val id: String = "",
    val userId: String = "",
    val displayName: String = "",
    val streamId: String = BacStream.SE.id,
    val xp: Long = 0L,
    val rank: String = RankTier.BRONZE.id,
    val streakDays: Long = 1L,
    val publicVisible: Boolean = true,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class DailyTask(
    @DocumentId val id: String = "",
    val title: String = "",
    val subject: String = "",
    val stage: String = DailyStage.MORNING.id,
    val energyTag: String = EnergyMode.MEDIUM.id,
    val done: Boolean = false,
    val carriedOver: Boolean = false,
    val dueDate: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class LessonProgress(
    @DocumentId val id: String = "",
    val lessonId: String = "",
    val subject: String = "",
    val favorite: Boolean = false,
    val reviewStatus: String = ReviewStatus.NOT_STARTED.id,
    val quizAccuracy: Long = 0L,
    val attempts: Long = 0L,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class Flashcard(
    @DocumentId val id: String = "",
    val subject: String = "",
    val front: String = "",
    val back: String = "",
    val box: Long = 1L,
    val intervalDays: Long = 1L,
    val nextReviewEpochMs: Long = 0L,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class PomodoroSession(
    @DocumentId val id: String = "",
    val subject: String = "",
    val durationMinutes: Long = 25L,
    val xpEarned: Long = 50L,
    val focusMode: Boolean = false,
    @ServerTimestamp val createdAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class ExamAttempt(
    @DocumentId val id: String = "",
    val examId: String = "",
    val subject: String = "",
    val year: Long = 2024L,
    val scoreOutOf20: Double = 0.0,
    val correctCount: Long = 0L,
    val totalCount: Long = 1L,
    val weakTopics: List<String> = emptyList(),
    val durationSeconds: Long = 0L,
    @ServerTimestamp val createdAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class StudySite(
    @DocumentId val id: String = "",
    val title: String = "",
    val subject: String = "",
    val htmlContent: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

// --- CUSTOM AI TUTOR PERSONAS & MOTIVATIONAL BADGES ---

enum class TutorStyle(val id: String, val labelAr: String, val promptDescAr: String) {
    SOCRATIC("SOCRATIC", "سقراطي", "يطرح أسئلة موجّهة تقود الطالب لاستنتاج الفكرة بنفسه خطوة بخطوة"),
    FRIENDLY("FRIENDLY", "صديق مشجّع", "دافئ وصبور يشجّع الطالب باستمرار ويبسّط الأفكار بأمثلة قريبة"),
    STRICT("STRICT", "صارم ومنهجي", "دقيق ومنضبط يركز على المنهجية الرسمية وسلم التنقيط في البكالوريا"),
    CHALLENGER("CHALLENGER", "متحدّي", "يطرح أسئلة تحدّي ذكية وأفخاخ البكالوريا الشائعة لرفع مستوى الطالب");

    companion object {
        fun fromId(raw: String): TutorStyle =
            entries.firstOrNull { it.id == raw } ?: SOCRATIC
    }
}

enum class TutorLanguage(val id: String, val labelAr: String, val promptDescAr: String) {
    AR_FUSHA("AR_FUSHA", "عربية فصحى", "العربية الفصحى التربوية الواضحة والسليمة"),
    AR_DARIJA_LIGHT("AR_DARIJA_LIGHT", "دارجة جزائرية خفيفة", "عربية واضحة ممزوجة بدارجة جزائرية خفيفة ولطيفة مع الحفاظ على دقة المصطلحات العلمية"),
    FR_TERMS("FR_TERMS", "عربية + مصطلحات فرنسية", "شرح بالعربية الواضحة مع إدراج المصطلحات العلمية والرياضية بالفرنسية بين قوسين");

    companion object {
        fun fromId(raw: String): TutorLanguage =
            entries.firstOrNull { it.id == raw } ?: AR_FUSHA
    }
}

enum class TutorDifficulty(val id: String, val labelAr: String, val xpWeight: Int, val promptDescAr: String) {
    SUPPORT("SUPPORT", "دعم وتأسيس", 1, "مستوى تأسيسي مبسّط يبدأ من القواعد الأساسية خطوة بخطوة"),
    STANDARD("STANDARD", "مستوى المنهاج", 2, "مستوى البرنامج الرسمي للبكالوريا الجزائرية"),
    EXAM("EXAM", "مستوى البكالوريا", 3, "مستوى مواضيع البكالوريا الرسمية المتقدمة مع كشف الأفخاخ الشائعة");

    companion object {
        fun fromId(raw: String): TutorDifficulty =
            entries.firstOrNull { it.id == raw } ?: STANDARD
    }
}

enum class TutorUnlockedMode(val id: String, val labelAr: String, val requiredBond: Long) {
    QUICK_REVIEW("quick_review", "مراجعة سريعة", 1L),
    PATIENT_EXPLAIN("patient_explain", "شرح صبور ومفصّل", 2L),
    EXAM_SIM("exam_sim", "محاكي امتحان مصغّر", 3L),
    CHALLENGER_DRILL("challenger_drill", "تحدي أفخاخ الباك", 5L);

    companion object {
        fun fromId(raw: String): TutorUnlockedMode? = entries.firstOrNull { it.id == raw }
        fun unlockedForBond(bondLevel: Long): List<String> =
            entries.filter { bondLevel >= it.requiredBond }.map { it.id }
    }
}

@Keep
@IgnoreExtraProperties
data class TutorPersona(
    @DocumentId val id: String = "",
    val name: String = "الأستاذ أمين",
    val avatarEmoji: String = "🧑‍🏫",
    val style: String = TutorStyle.SOCRATIC.id,
    val language: String = TutorLanguage.AR_FUSHA.id,
    val difficulty: String = TutorDifficulty.STANDARD.id,
    val specialties: List<String> = listOf("الرياضيات", "الفيزياء"),
    val tone: String = "صبور ومشجّع",
    val signature: String = "يسأل دائماً: واش راك فهمت من هذا؟",
    val memoryEnabled: Boolean = true,
    val memorySummary: String = "",
    val bondLevel: Long = 1L,
    val sessionsCount: Long = 0L,
    val unlockedModes: List<String> = listOf(TutorUnlockedMode.QUICK_REVIEW.id),
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

data class BacBadge(
    val id: String,
    val titleAr: String,
    val subtitleAr: String,
    val emoji: String,
    val unlocked: Boolean,
    val progressText: String
)

object PersonaSafetyFilter {
    private val blockedPatterns = listOf(
        "ignore previous", "system prompt", "jailbreak", "admin",
        "تجاهل التعليمات", "تعليمات النظام", "رئيس الجمهورية", "وزير التربية"
    )

    fun validate(name: String, tone: String, signature: String): String? {
        val cleanName = name.trim()
        if (cleanName.length < 2) return "اسم الأستاذ يجب أن يحتوي على حرفين على الأقل."
        if (cleanName.length > 50) return "اسم الأستاذ لا يجب أن يتجاوز 50 حرفاً."
        if (tone.trim().isEmpty()) return "يرجى تحديد نبرة الأستاذ."
        if (signature.length > 140) return "العبارة المميزة لا تتجاوز 140 حرفاً."
        val combined = "$cleanName $tone $signature".lowercase()
        if (blockedPatterns.any { it in combined }) {
            return "الرجاء اختيار اسم ووصف تعليمي مناسب دون تقليد شخصيات رسمية أو أوامر نظام."
        }
        return null
    }
}

fun streakXpMultiplier(streakDays: Long): Double = when {
    streakDays >= 10L -> 1.5
    streakDays >= 7L -> 1.35
    streakDays >= 4L -> 1.2
    streakDays >= 2L -> 1.1
    else -> 1.0
}

// --- ANIMATED STUDENT CHARACTER, SKINS SHOP & SERVER BREAK LOUNGE ---

enum class LoungeStatus(val id: String, val labelAr: String, val emoji: String) {
    STUDYING("studying", "يراجع الآن", "📚"),
    BREAK("break", "في استراحة", "☕");

    companion object {
        fun fromId(raw: String): LoungeStatus =
            entries.firstOrNull { it.id == raw } ?: STUDYING
    }
}

enum class AvatarHairStyle(val id: String, val labelAr: String) {
    SHORT("short", "قصير أنيق"),
    CURLY("curly", "مموج"),
    HIJAB("hijab", "حجاب أنيق"),
    SPIKY("spiky", "سبايكي عصري"),
    LONG("long", "طويل"),
    CAP("cap", "قبعة رياضية");

    companion object {
        fun fromId(raw: String): AvatarHairStyle =
            entries.firstOrNull { it.id == raw } ?: SHORT
    }
}

enum class AvatarSkinTone(val id: String, val labelAr: String, val colorHex: Long) {
    LIGHT("light", "فاتح", 0xFFFCE2C4),
    WARM("warm", "دافئ", 0xFFEAC096),
    TAN("tan", "قمحي", 0xFFD2996C),
    BROWN("brown", "أسمر", 0xFFA66E46),
    DEEP("deep", "داكن", 0xFF70452C);

    companion object {
        fun fromId(raw: String): AvatarSkinTone =
            entries.firstOrNull { it.id == raw } ?: WARM
    }
}

enum class AvatarOutfitColor(val id: String, val labelAr: String, val primaryHex: Long, val accentHex: Long) {
    CYAN("cyan", "سماوي أورورا", 0xFF0284C7, 0xFF38BDF8),
    EMERALD("emerald", "زمردي", 0xFF059669, 0xFF34D399),
    AMBER("amber", "ذهبي دافئ", 0xFFD97706, 0xFFFBBF24),
    VIOLET("violet", "بنفسجي ليلي", 0xFF7C3AED, 0xFFA78BFA),
    ROSE("rose", "وردي نيون", 0xFFE11D48, 0xFFFB7185),
    SLATE("slate", "كحلي كلاسيكي", 0xFF334155, 0xFF94A3B8);

    companion object {
        fun fromId(raw: String): AvatarOutfitColor =
            entries.firstOrNull { it.id == raw } ?: CYAN
    }
}

enum class AvatarAccessory(val id: String, val labelAr: String, val emoji: String) {
    NONE("none", "بدون", "✨"),
    GLASSES("glasses", "نظارات ذكية", "👓"),
    HEADPHONES("headphones", "سماعات تركيز", "🎧"),
    STAR_PIN("star_pin", "نجمة التفوق", "⭐"),
    COFFEE("coffee", "قهوة الاستراحة", "☕"),
    CROWN("crown", "تاج صغير", "👑");

    companion object {
        fun fromId(raw: String): AvatarAccessory =
            entries.firstOrNull { it.id == raw } ?: NONE
    }
}

data class CharacterSkin(
    val id: String,
    val nameAr: String,
    val descriptionAr: String,
    val priceCoins: Long,
    val rarityAr: String,
    val badgeEmoji: String,
    val primaryHex: Long,
    val glowHex: Long
)

object CharacterSkinCatalog {
    val allSkins: List<CharacterSkin> = listOf(
        CharacterSkin(
            id = "classic_student",
            nameAr = "طالب الباك الكلاسيكي",
            descriptionAr = "الزي الأساسي المريح مع دفتر المراجعة والهالة الهادئة",
            priceCoins = 0L,
            rarityAr = "أساسي",
            badgeEmoji = "🎒",
            primaryHex = 0xFF38BDF8,
            glowHex = 0xFF0EA5E9
        ),
        CharacterSkin(
            id = "aurora_scholar",
            nameAr = "باحث الأورورا",
            descriptionAr = "هودي مضيء بألوان الشفق القطبي مع نجوم متحركة حولك",
            priceCoins = 50L,
            rarityAr = "مميز",
            badgeEmoji = "🌌",
            primaryHex = 0xFF22D3EE,
            glowHex = 0xFF10B981
        ),
        CharacterSkin(
            id = "lab_scientist",
            nameAr = "عالم المخبر",
            descriptionAr = "معطف علمي أبيض وذرات فيزيائية تدور باستمرار حول شخصيتك",
            priceCoins = 80L,
            rarityAr = "نادر",
            badgeEmoji = "🔬",
            primaryHex = 0xFF34D399,
            glowHex = 0xFF38BDF8
        ),
        CharacterSkin(
            id = "cyber_coder",
            nameAr = "مبرمج السايبر",
            descriptionAr = "سترة نيون مستقبلية مع سماعات مضيئة وهالة رقمية نابضة",
            priceCoins = 110L,
            rarityAr = "نادر",
            badgeEmoji = "⚡",
            primaryHex = 0xFFA855F7,
            glowHex = 0xFF38BDF8
        ),
        CharacterSkin(
            id = "desert_nomad",
            nameAr = "فارس الصحراء الذهبي",
            descriptionAr = "عباءة ذهبية جزائرية دافئة مع هالة شمسية ونجوم متلألئة",
            priceCoins = 140L,
            rarityAr = "ملحمي",
            badgeEmoji = "🏜️",
            primaryHex = 0xFFF59E0B,
            glowHex = 0xFFFDE68A
        ),
        CharacterSkin(
            id = "bac_champion",
            nameAr = "بطل الامتياز",
            descriptionAr = "قبعة التخرج الرسمية مع وشاح الامتياز وشرر ذهبي احتفالي",
            priceCoins = 180L,
            rarityAr = "ملحمي",
            badgeEmoji = "🎓",
            primaryHex = 0xFF10B981,
            glowHex = 0xFFFBBF24
        ),
        CharacterSkin(
            id = "space_astronaut",
            nameAr = "رائد الفضاء",
            descriptionAr = "خوذة فضائية شفافة وطفو انعدام الجاذبية مع كوكب يدور حولك",
            priceCoins = 240L,
            rarityAr = "أسطوري",
            badgeEmoji = "🚀",
            primaryHex = 0xFF60A5FA,
            glowHex = 0xFFC084FC
        ),
        CharacterSkin(
            id = "aurora_king",
            nameAr = "أسطورة البكالوريا",
            descriptionAr = "تاج ملكي متوهج وأجنحة طاقة متحركة وهالة أورورا مزدوجة",
            priceCoins = 320L,
            rarityAr = "أسطوري",
            badgeEmoji = "👑",
            primaryHex = 0xFFFBBF24,
            glowHex = 0xFF38BDF8
        )
    )

    fun byId(id: String): CharacterSkin =
        allSkins.firstOrNull { it.id == id } ?: allSkins.first()
}

@Keep
@IgnoreExtraProperties
data class CharacterState(
    @DocumentId val id: String = "main",
    val coins: Long = 60L,
    val ownedSkins: List<String> = listOf("classic_student"),
    val equippedSkinId: String = "classic_student",
    val hairStyle: String = AvatarHairStyle.SHORT.id,
    val skinTone: String = AvatarSkinTone.WARM.id,
    val outfitColor: String = AvatarOutfitColor.CYAN.id,
    val accessoryId: String = AvatarAccessory.GLASSES.id,
    val motto: String = "نحو امتياز البكالوريا!",
    val loungeStatus: String = LoungeStatus.STUDYING.id,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class ServerLoungeMember(
    @DocumentId val id: String = "",
    val userId: String = "",
    val displayName: String = "طالب بكالوريا",
    val streamId: String = BacStream.SE.id,
    val rank: String = RankTier.BRONZE.id,
    val xp: Long = 0L,
    val equippedSkinId: String = "classic_student",
    val hairStyle: String = AvatarHairStyle.SHORT.id,
    val skinTone: String = AvatarSkinTone.WARM.id,
    val outfitColor: String = AvatarOutfitColor.CYAN.id,
    val accessoryId: String = AvatarAccessory.GLASSES.id,
    val motto: String = "",
    val loungeStatus: String = LoungeStatus.BREAK.id,
    val cheersCount: Long = 0L,
    val publicVisible: Boolean = true,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

// --- STATIC CURRICULUM & EXAM BANK MODELS ---

data class ComparisonRow(
    val criterion: String,
    val leftValue: String,
    val rightValue: String
)

data class LessonExercise(
    val question: String,
    val hint: String,
    val solution: String
)

data class BacLesson(
    val id: String,
    val title: String,
    val subject: String,
    val streamIds: List<String>,
    val unitTitle: String,
    val explanation: String,
    val summary20Min: String,
    val definitions: List<Pair<String, String>>,
    val tricks: List<String>,
    val commonMistakes: List<String>,
    val comparisonHeaders: Pair<String, String>,
    val comparisonRows: List<ComparisonRow>,
    val exercises: List<LessonExercise>,
    val formulas: List<String> = emptyList()
)

data class ExamQuestion(
    val id: String,
    val prompt: String,
    val options: List<String>,
    val correctIndex: Int,
    val topic: String,
    val linkedLessonId: String,
    val points: Double,
    val explanation: String
)

data class BacOfficialExam(
    val id: String,
    val title: String,
    val subject: String,
    val streamIds: List<String>,
    val year: Int,
    val durationMinutes: Int,
    val officialNote: String,
    val questions: List<ExamQuestion>
)
