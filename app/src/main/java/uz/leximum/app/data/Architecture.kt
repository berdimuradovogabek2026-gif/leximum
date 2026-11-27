package uz.leximum.app.data

/**
 * Kelajakda backend (Firebase yoki boshqa server) ulanganda faqat shu interfeyslarning
 * yangi implementatsiyasi yoziladi, ekranlar o'zgarmaydi.
 */
interface ContentRepository {
    fun categories(): List<Category>
    fun questions(): List<Question>
    fun lessons(): List<Lesson>
    fun documents(): List<LawDoc>
    fun videos(): List<MediaItem>
    fun audios(): List<MediaItem>
}

object LocalContentRepository : ContentRepository {
    override fun categories(): List<Category> = SeedData.categories
    override fun questions(): List<Question> = SeedData.questions
    override fun lessons(): List<Lesson> = SeedData.lessons
    override fun documents(): List<LawDoc> = SeedData.documents
    override fun videos(): List<MediaItem> = SeedData.videos
    override fun audios(): List<MediaItem> = SeedData.audios
}

/** Ro'yxatdan o'tish / login uchun joy. Hozircha ulanmagan. */
interface AuthRepository {
    val isConfigured: Boolean
}

object NotConfiguredAuth : AuthRepository {
    override val isConfigured: Boolean = false
}

/** Global musobaqa reytingi uchun joy. Hozircha server yo'q. */
interface LeaderboardRepository {
    val isConfigured: Boolean
}

object NotConfiguredLeaderboard : LeaderboardRepository {
    override val isConfigured: Boolean = false
}

/**
 * AI yordamchi uchun joy. API kalitlari ilova ichida SAQLANMAYDI:
 * so'rov o'zingizning xavfsiz serveringiz orqali yuborilishi kerak.
 */
interface AiAssistantService {
    val isConfigured: Boolean
}

object NotConfiguredAi : AiAssistantService {
    override val isConfigured: Boolean = false
}

/** Rollar bo'yicha ruxsatlar (admin panel kelajakda shu qoidalarga tayanadi). */
object Permissions {
    fun canManageContent(role: UserRole): Boolean = role == UserRole.ADMIN || role == UserRole.FOUNDER
    fun canManageUsers(role: UserRole): Boolean = role == UserRole.ADMIN || role == UserRole.FOUNDER
    fun canCreateLessons(role: UserRole): Boolean = role != UserRole.USER
}
