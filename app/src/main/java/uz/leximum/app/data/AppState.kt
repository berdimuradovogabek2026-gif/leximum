package uz.leximum.app.data

import android.content.Context
import android.content.SharedPreferences
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import org.json.JSONArray
import org.json.JSONObject
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.time.format.DateTimeFormatter

/** Ilovaning yagona holati. Barcha ma'lumotlar qurilmaning o'zida (SharedPreferences) saqlanadi. */
class AppState(context: Context) {

    private val prefs: SharedPreferences =
        context.applicationContext.getSharedPreferences("leximum_prefs", Context.MODE_PRIVATE)

    val content: ContentRepository = LocalContentRepository
    val role: UserRole = UserRole.USER

    // ---- Sozlamalar ----
    var themeMode by mutableIntStateOf(prefs.getInt("theme", 0)) // 0 tizim, 1 yorug', 2 tungi
        private set
    var soundOn by mutableStateOf(prefs.getBoolean("sound", true))
        private set
    var musicOn by mutableStateOf(prefs.getBoolean("music", false))
        private set

    // ---- Profil ----
    var userName by mutableStateOf(prefs.getString("name", "") ?: "")
        private set
    var avatarUri by mutableStateOf<String?>(prefs.getString("avatar", null))
        private set

    // ---- Progress ----
    val results = mutableStateListOf<TestResult>()
    var lessonsDone by mutableStateOf(readSet("lessons"))
        private set
    var docsRead by mutableStateOf(readSet("docs"))
        private set
    var videosDone by mutableStateOf(readSet("videos"))
        private set
    var audiosDone by mutableStateOf(readSet("audios"))
        private set
    var taskLog by mutableStateOf(readSet("tasklog"))
        private set
    var userPdfs by mutableStateOf(loadPdfs())
        private set

    // ---- Joriy test ----
    var session by mutableStateOf<QuizSession?>(null)
        private set
    var lastResult by mutableStateOf<TestResult?>(null)
        private set
    private var lastConfig: Triple<String?, Level?, Int>? = null

    init {
        results.addAll(loadResults())
    }

    // ---------- Sozlamalar ----------
    fun setTheme(mode: Int) {
        themeMode = mode
        prefs.edit().putInt("theme", mode).apply()
    }

    fun setSound(on: Boolean) {
        soundOn = on
        prefs.edit().putBoolean("sound", on).apply()
    }

    fun setMusic(on: Boolean) {
        musicOn = on
        prefs.edit().putBoolean("music", on).apply()
    }

    fun setName(name: String) {
        userName = name.trim()
        prefs.edit().putString("name", userName).apply()
    }

    fun setAvatar(uri: String?) {
        avatarUri = uri
        prefs.edit().putString("avatar", uri).apply()
    }

    fun clearAll() {
        prefs.edit().clear().apply()
        themeMode = 0
        soundOn = true
        musicOn = false
        userName = ""
        avatarUri = null
        results.clear()
        lessonsDone = emptySet()
        docsRead = emptySet()
        videosDone = emptySet()
        audiosDone = emptySet()
        taskLog = emptySet()
        userPdfs = emptyList()
        session = null
        lastResult = null
        lastConfig = null
    }

    // ---------- Test ----------
    fun startQuiz(cat: String?, level: Level?, count: Int): Boolean {
        val pool = content.questions().filter {
            (cat == null || it.categoryId == cat) && (level == null || it.level == level)
        }
        if (pool.isEmpty()) return false
        session = QuizSession(cat, level, count.coerceAtLeast(1), pool)
        lastConfig = Triple(cat, level, count)
        return true
    }

    fun retryLast(): Boolean {
        val c = lastConfig ?: return false
        return startQuiz(c.first, c.second, c.third)
    }

    fun finishQuiz() {
        val s = session ?: return
        val r = TestResult(
            System.currentTimeMillis(),
            s.categoryId ?: "all",
            s.questions.size,
            s.correctCount,
            s.elapsedSeconds()
        )
        results.add(r)
        saveResults()
        lastResult = r
        session = null
    }

    fun cancelQuiz() {
        session = null
    }

    fun categoryTitle(id: String): String =
        if (id == "all") "Barcha yo'nalishlar"
        else content.categories().firstOrNull { it.id == id }?.title ?: id

    // ---------- O'rganish ----------
    fun nextLesson(): Lesson? = content.lessons().firstOrNull { it.id !in lessonsDone }

    fun toggleLesson(id: String) {
        lessonsDone = toggled(lessonsDone, id)
        writeSet("lessons", lessonsDone)
    }

    fun toggleDocRead(id: String) {
        docsRead = toggled(docsRead, id)
        writeSet("docs", docsRead)
    }

    fun markDocRead(id: String) {
        if (id !in docsRead) {
            docsRead = docsRead + id
            writeSet("docs", docsRead)
        }
    }

    fun toggleVideo(id: String) {
        videosDone = toggled(videosDone, id)
        writeSet("videos", videosDone)
    }

    fun toggleAudio(id: String) {
        audiosDone = toggled(audiosDone, id)
        writeSet("audios", audiosDone)
    }

    fun addPdf(uri: String, name: String) {
        if (userPdfs.any { it.uri == uri }) return
        userPdfs = userPdfs + UserPdf(uri, name)
        savePdfs()
    }

    fun removePdf(uri: String) {
        userPdfs = userPdfs.filter { it.uri != uri }
        savePdfs()
    }

    // ---------- Kunlik vazifalar ----------
    private fun today(): String = LocalDate.now().toString()

    fun isTaskDone(id: String): Boolean = "${today()}|$id" in taskLog

    fun toggleTask(id: String) {
        taskLog = toggled(taskLog, "${today()}|$id")
        writeSet("tasklog", taskLog)
    }

    fun doneCountToday(): Int = DailyTasks.all.count { isTaskDone(it.id) }

    fun answeredToday(): Int {
        val t = LocalDate.now()
        return results.filter { dayOf(it.timestamp) == t }.sumOf { it.total }
    }

    fun taskHistory(): List<Pair<String, Int>> =
        taskLog.map { it.substringBefore('|') }
            .groupingBy { it }.eachCount()
            .toList().sortedByDescending { it.first }.take(7)

    private fun fullDaysCount(): Int =
        taskLog.map { it.substringBefore('|') }.groupingBy { it }.eachCount()
            .count { it.value >= DailyTasks.all.size }

    // ---------- Statistika ----------
    fun totalQuestions(): Int = results.sumOf { it.total }
    fun totalCorrect(): Int = results.sumOf { it.correct }
    fun totalWrong(): Int = totalQuestions() - totalCorrect()
    fun averagePercent(): Int = if (totalQuestions() == 0) 0 else totalCorrect() * 100 / totalQuestions()
    fun points(): Int = totalCorrect() * 10

    fun activityLast7(): List<Pair<String, Int>> {
        val today = LocalDate.now()
        val fmt = DateTimeFormatter.ofPattern("dd.MM")
        return (6 downTo 0).map { d ->
            val day = today.minusDays(d.toLong())
            day.format(fmt) to results.filter { dayOf(it.timestamp) == day }.sumOf { it.total }
        }
    }

    fun achievements(): List<Achievement> = listOf(
        Achievement("Birinchi qadam", "Birinchi testni yakunlang", results.isNotEmpty()),
        Achievement("Qat'iyatli", "10 ta testni yakunlang", results.size >= 10),
        Achievement("A'lo natija", "Testda 90% va undan yuqori natija oling", results.any { it.percent >= 90 }),
        Achievement("Mustaqil o'rganuvchi", "3 ta mavzuni o'tilgan deb belgilang", lessonsDone.size >= 3),
        Achievement("Kunlik intizom", "Bir kunda barcha vazifalarni bajaring", fullDaysCount() > 0)
    )

    // ---------- Saqlash yordamchilari ----------
    private fun dayOf(t: Long): LocalDate =
        Instant.ofEpochMilli(t).atZone(ZoneId.systemDefault()).toLocalDate()

    private fun readSet(key: String): Set<String> =
        prefs.getStringSet(key, emptySet())?.toSet() ?: emptySet()

    private fun writeSet(key: String, set: Set<String>) {
        prefs.edit().putStringSet(key, HashSet(set)).apply()
    }

    private fun toggled(set: Set<String>, id: String): Set<String> =
        if (id in set) set - id else set + id

    private fun loadResults(): List<TestResult> = try {
        val arr = JSONArray(prefs.getString("results", "[]") ?: "[]")
        (0 until arr.length()).map {
            val o = arr.getJSONObject(it)
            TestResult(o.getLong("t"), o.getString("c"), o.getInt("n"), o.getInt("k"), o.getInt("s"))
        }
    } catch (e: Exception) {
        emptyList()
    }

    private fun saveResults() {
        val arr = JSONArray()
        results.forEach {
            arr.put(
                JSONObject()
                    .put("t", it.timestamp).put("c", it.categoryId)
                    .put("n", it.total).put("k", it.correct).put("s", it.seconds)
            )
        }
        prefs.edit().putString("results", arr.toString()).apply()
    }

    private fun loadPdfs(): List<UserPdf> = try {
        val arr = JSONArray(prefs.getString("pdfs", "[]") ?: "[]")
        (0 until arr.length()).map {
            val o = arr.getJSONObject(it)
            UserPdf(o.getString("u"), o.getString("n"))
        }
    } catch (e: Exception) {
        emptyList()
    }

    private fun savePdfs() {
        val arr = JSONArray()
        userPdfs.forEach { arr.put(JSONObject().put("u", it.uri).put("n", it.name)) }
        prefs.edit().putString("pdfs", arr.toString()).apply()
    }
}
