@file:OptIn(ExperimentalMaterial3Api::class)

package uz.leximum.app.ui

import android.media.AudioManager
import android.media.ToneGenerator
import android.os.Handler
import android.os.Looper
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.delay
import uz.leximum.app.data.AppState
import uz.leximum.app.data.Level

object SoundFx {
    fun play(ok: Boolean) {
        try {
            val tg = ToneGenerator(AudioManager.STREAM_MUSIC, 60)
            tg.startTone(if (ok) ToneGenerator.TONE_PROP_ACK else ToneGenerator.TONE_PROP_NACK, 150)
            Handler(Looper.getMainLooper()).postDelayed({
                try {
                    tg.release()
                } catch (e: Exception) {
                }
            }, 500)
        } catch (e: Throwable) {
        }
    }
}

@Composable
fun TestsScreen(state: AppState, onStart: (String?, Level?, Int) -> Unit) {
    var cat by remember { mutableStateOf<String?>(null) }
    var level by remember { mutableStateOf<Level?>(null) }
    var count by remember { mutableIntStateOf(10) }
    val all = state.content.questions()
    val pool = all.filter { (cat == null || it.categoryId == cat) && (level == null || it.level == level) }
    val n = minOf(count, pool.size)

    ScreenColumn {
        SectionTitle("Yo'nalishni tanlang")
        CategoryRow("Barcha yo'nalishlar", all.size, cat == null) { cat = null }
        state.content.categories().forEach { c ->
            CategoryRow(c.title, all.count { it.categoryId == c.id }, cat == c.id) { cat = c.id }
        }

        SectionTitle("Daraja")
        Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            FilterChip(selected = level == null, onClick = { level = null }, label = { Text("Hammasi") })
            Level.values().forEach { l ->
                FilterChip(selected = level == l, onClick = { level = l }, label = { Text(l.label) })
            }
        }

        SectionTitle("Savollar soni")
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            listOf(5, 10, 20).forEach { c ->
                FilterChip(selected = count == c, onClick = { count = c }, label = { Text("$c ta") })
            }
        }

        Text(
            if (pool.isEmpty()) "Tanlangan shartlar bo'yicha savol hozircha yo'q." else "Mavjud savollar: ${pool.size}. Test: $n ta savol.",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Button(onClick = { onStart(cat, level, n) }, enabled = pool.isNotEmpty(), modifier = Modifier.fillMaxWidth()) {
            Text("Testni boshlash")
        }
    }
}

@Composable
private fun CategoryRow(title: String, count: Int, selected: Boolean, onClick: () -> Unit) {
    LCard(
        modifier = Modifier.fillMaxWidth(),
        onClick = onClick,
        container = if (selected) MaterialTheme.colorScheme.primaryContainer else null
    ) {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
            Text(title, fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal)
            Text(
                if (count == 0) "Tez orada" else "$count ta savol",
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
fun QuizScreen(state: AppState, onFinished: () -> Unit, onExit: () -> Unit) {
    val s = state.session
    if (s == null) {
        LaunchedEffect(Unit) { onExit() }
        return
    }
    var now by remember { mutableLongStateOf(System.currentTimeMillis()) }
    LaunchedEffect(Unit) {
        while (true) {
            delay(1000)
            now = System.currentTimeMillis()
        }
    }
    val seconds = ((now - s.startedAt) / 1000).toInt().coerceAtLeast(0)
    val q = s.current
    val cs = MaterialTheme.colorScheme
    val good = successColor()

    Column(Modifier.fillMaxSize().padding(horizontal = 16.dp)) {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
            Text("Savol ${s.index + 1} / ${s.questions.size}", fontWeight = FontWeight.SemiBold)
            Text(fmtDuration(seconds), color = cs.onSurfaceVariant)
        }
        LinearProgressIndicator(
            progress = { (s.index + (if (s.checked) 1 else 0)).toFloat() / s.questions.size },
            modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp)
        )
        Column(
            Modifier.weight(1f).verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text("${q.topic} · ${q.level.label}", style = MaterialTheme.typography.labelMedium, color = cs.primary)
            Text(q.text, style = MaterialTheme.typography.titleMedium, fontFamily = FontFamily.Serif)
            q.options.forEachIndexed { i, opt ->
                val bg = when {
                    s.checked && i == q.correctIndex -> good.copy(alpha = 0.18f)
                    s.checked && i == s.selected -> cs.error.copy(alpha = 0.18f)
                    i == s.selected -> cs.primaryContainer
                    else -> cs.surface
                }
                val line = when {
                    s.checked && i == q.correctIndex -> good
                    s.checked && i == s.selected -> cs.error
                    i == s.selected -> cs.primary
                    else -> cs.outline.copy(alpha = 0.5f)
                }
                Surface(
                    modifier = Modifier.fillMaxWidth().clickable(enabled = !s.checked) { s.select(i) },
                    shape = RoundedCornerShape(14.dp),
                    color = bg,
                    border = BorderStroke(1.5.dp, line)
                ) {
                    Text("${'A' + i}. $opt", modifier = Modifier.padding(14.dp), color = cs.onSurface)
                }
            }
            if (s.checked) {
                val ok = s.selected == q.correctIndex
                LCard(container = (if (ok) good else cs.error).copy(alpha = 0.10f)) {
                    Text(
                        if (ok) "To'g'ri" else "Noto'g'ri",
                        fontWeight = FontWeight.Bold,
                        color = if (ok) good else cs.error
                    )
                    Text(q.explanation, style = MaterialTheme.typography.bodyMedium)
                }
            }
        }
        Row(Modifier.fillMaxWidth().padding(vertical = 12.dp), verticalAlignment = Alignment.CenterVertically) {
            TextButton(onClick = { state.setSound(!state.soundOn) }) {
                Text(if (state.soundOn) "Ovoz: yoqilgan" else "Ovoz: o'chiq")
            }
            Spacer(Modifier.weight(1f))
            Button(
                onClick = {
                    if (!s.checked) {
                        val ok = s.check()
                        if (ok != null && state.soundOn) SoundFx.play(ok)
                    } else if (!s.isLast) {
                        s.next()
                    } else {
                        state.finishQuiz()
                        onFinished()
                    }
                },
                enabled = s.checked || s.selected >= 0
            ) {
                Text(if (!s.checked) "Tekshirish" else if (s.isLast) "Yakunlash" else "Keyingi savol")
            }
        }
    }
}

@Composable
fun ResultScreen(state: AppState, onRetry: () -> Unit, onBack: () -> Unit) {
    val r = state.lastResult
    if (r == null) {
        ScreenColumn {
            Text("Natija topilmadi.")
            Button(onClick = onBack) { Text("Testlarga qaytish") }
        }
        return
    }
    val grade = when {
        r.percent >= 90 -> "A'lo"
        r.percent >= 75 -> "Yaxshi"
        r.percent >= 55 -> "Qoniqarli"
        else -> "Ko'proq mashq qiling"
    }
    ScreenColumn {
        Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
            Box(contentAlignment = Alignment.Center) {
                CircularProgressIndicator(
                    progress = { r.percent / 100f },
                    modifier = Modifier.size(140.dp),
                    strokeWidth = 10.dp,
                    trackColor = MaterialTheme.colorScheme.surfaceVariant
                )
                Text("${r.percent}%", style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold)
            }
        }
        Text(grade, style = MaterialTheme.typography.titleLarge, fontFamily = FontFamily.Serif, modifier = Modifier.fillMaxWidth())
        LCard {
            ResultLine("Yo'nalish", state.categoryTitle(r.categoryId))
            ResultLine("Jami savollar", "${r.total}")
            ResultLine("To'g'ri javoblar", "${r.correct}")
            ResultLine("Noto'g'ri javoblar", "${r.total - r.correct}")
            ResultLine("Vaqt", fmtDuration(r.seconds))
        }
        Button(onClick = onRetry, modifier = Modifier.fillMaxWidth()) { Text("Qayta ishlash") }
        OutlinedButton(onClick = onBack, modifier = Modifier.fillMaxWidth()) { Text("Testlarga qaytish") }
    }
}

@Composable
private fun ResultLine(label: String, value: String) {
    Row(Modifier.fillMaxWidth().padding(vertical = 4.dp), horizontalArrangement = Arrangement.SpaceBetween) {
        Text(label, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Text(value, fontWeight = FontWeight.SemiBold)
    }
}
