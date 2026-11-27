package uz.leximum.app.data

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue

class QuizSession(
    val categoryId: String?,
    val level: Level?,
    requested: Int,
    source: List<Question>
) {
    val questions: List<Question> = source.shuffled().take(requested).map { shuffleOptions(it) }

    var index by mutableIntStateOf(0)
        private set
    var selected by mutableIntStateOf(-1)
        private set
    var checked by mutableStateOf(false)
        private set
    var correctCount by mutableIntStateOf(0)
        private set

    val startedAt: Long = System.currentTimeMillis()

    val current: Question get() = questions[index]
    val isLast: Boolean get() = index == questions.lastIndex

    fun select(i: Int) {
        if (!checked) selected = i
    }

    /** true = to'g'ri, false = noto'g'ri, null = hali javob tanlanmagan */
    fun check(): Boolean? {
        if (checked || selected < 0) return null
        checked = true
        val ok = selected == current.correctIndex
        if (ok) correctCount++
        return ok
    }

    fun next() {
        if (!isLast) {
            index++
            selected = -1
            checked = false
        }
    }

    fun elapsedSeconds(): Int = ((System.currentTimeMillis() - startedAt) / 1000).toInt()

    private fun shuffleOptions(q: Question): Question {
        val order = q.options.indices.shuffled()
        return q.copy(
            options = order.map { q.options[it] },
            correctIndex = order.indexOf(q.correctIndex)
        )
    }
}
