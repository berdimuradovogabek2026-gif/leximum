package uz.leximum.app.data

enum class Level(val label: String) {
    EASY("Oson"),
    MEDIUM("O'rta"),
    HARD("Murakkab")
}

data class Category(val id: String, val title: String)

data class Question(
    val id: String,
    val categoryId: String,
    val topic: String,
    val level: Level,
    val text: String,
    val options: List<String>,
    val correctIndex: Int,
    val explanation: String
)

data class Lesson(val id: String, val categoryId: String, val title: String, val body: String)

data class LawDoc(val id: String, val kind: String, val title: String, val summary: String, val url: String)

data class MediaItem(val id: String, val category: String, val title: String, val duration: String)

data class UserPdf(val uri: String, val name: String)

data class TestResult(
    val timestamp: Long,
    val categoryId: String,
    val total: Int,
    val correct: Int,
    val seconds: Int
) {
    val percent: Int get() = if (total == 0) 0 else correct * 100 / total
}

data class DailyTask(val id: String, val title: String, val hint: String)

data class Achievement(val title: String, val description: String, val unlocked: Boolean)

enum class UserRole(val label: String) {
    USER("Oddiy foydalanuvchi"),
    TEACHER("Ta'lim beruvchi"),
    ADMIN("Administrator"),
    FOUNDER("Asoschi")
}

object Brand {
    const val NAME = "LEXIMUM"
    const val SLOGAN = "Yuridik tafakkurni shakllantirish yo‘lidagi shaxsiy ta’lim maydoni."
    const val FOUNDER = "Og'abek Berdimuradov"
    const val FOUNDER_TG = "@leximumfounder"
    const val CHANNEL_TG = "@leximum"
    const val FOUNDER_URL = "https://t.me/leximumfounder"
    const val CHANNEL_URL = "https://t.me/leximum"
}

object DailyTasks {
    val all = listOf(
        DailyTask("test20", "20 ta test yechish", "Testlar bo'limida savollarga javob bering"),
        DailyTask("article", "1 ta qonun moddasini o'qish", "Qonunchilik kutubxonasidan istalgan hujjatni oching"),
        DailyTask("topic", "1 ta huquqiy mavzuni o'rganish", "Ta'lim materiallaridan mavzu tanlang"),
        DailyTask("lesson", "1 ta dars ko'rish yoki tinglash", "Video yoki audio darslardan birini tanlang"),
        DailyTask("review", "O'tilgan materialni takrorlash", "Oldingi mavzu yoki test xatolarini qayta ko'rib chiqing")
    )
}
