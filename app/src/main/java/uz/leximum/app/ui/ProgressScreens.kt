@file:OptIn(ExperimentalMaterial3Api::class)

package uz.leximum.app.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Checkbox
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import uz.leximum.app.data.AppState
import uz.leximum.app.data.DailyTasks

@Composable
fun DailyScreen(state: AppState) {
    val tasks = DailyTasks.all
    val done = state.doneCountToday()
    ScreenColumn {
        LCard(modifier = Modifier.fillMaxWidth()) {
            Text("Bugungi progress", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
            LinearProgressIndicator(
                progress = { done.toFloat() / tasks.size },
                modifier = Modifier.fillMaxWidth().padding(vertical = 10.dp)
            )
            Text("$done / ${tasks.size} vazifa bajarildi", color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        tasks.forEach { t ->
            val checked = state.isTaskDone(t.id)
            LCard(modifier = Modifier.fillMaxWidth(), onClick = { state.toggleTask(t.id) }) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Checkbox(checked = checked, onCheckedChange = { state.toggleTask(t.id) })
                    Column {
                        Text(t.title, fontWeight = FontWeight.SemiBold)
                        Text(
                            if (t.id == "test20") "Bugun yechilgan savollar: ${state.answeredToday()} / 20" else t.hint,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }
        SectionTitle("Vazifalar tarixi")
        val history = state.taskHistory()
        if (history.isEmpty()) {
            Text("Hali bajarilgan vazifa yo'q.", color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        history.forEach { (date, n) ->
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text(date)
                Text("$n / ${tasks.size}", fontWeight = FontWeight.SemiBold)
            }
        }
    }
}

@Composable
fun ContestsScreen(state: AppState) {
    val points = state.points()
    val rank = when {
        points >= 1000 -> "Ekspert"
        points >= 500 -> "Ilg'or"
        points >= 150 -> "O'rta daraja"
        else -> "Boshlovchi"
    }
    val top = state.results.sortedByDescending { it.percent * 1000 + it.correct }.take(5)
    ScreenColumn {
        NoticeCard("Umumiy musobaqa va global reyting serverga ulanmagan. Hozir faqat shaxsiy ballaringiz va eng yaxshi natijalaringiz hisoblanadi.")
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            StatBox("Ballaringiz", "$points", Modifier.weight(1f))
            StatBox("Daraja", rank, Modifier.weight(1f))
        }
        Text("Har bir to'g'ri javob 10 ball beradi.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        SectionTitle("Shaxsiy eng yaxshi natijalar")
        if (top.isEmpty()) {
            Text("Hali test yechilmagan. Natijalar testdan so'ng shu yerda paydo bo'ladi.", color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        top.forEachIndexed { i, r ->
            LCard(modifier = Modifier.fillMaxWidth()) {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text("${i + 1}. ${state.categoryTitle(r.categoryId)}", fontWeight = FontWeight.SemiBold)
                    Text("${r.percent}%", fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                }
                Text("${r.correct}/${r.total} · ${fmtDate(r.timestamp)}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
    }
}

@Composable
fun StatsScreen(state: AppState) {
    val lessons = state.content.lessons().size
    val act = state.activityLast7()
    val maxN = (act.maxOfOrNull { it.second } ?: 0).coerceAtLeast(1)
    ScreenColumn {
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            StatBox("Testlar", "${state.results.size}", Modifier.weight(1f))
            StatBox("O'rtacha", "${state.averagePercent()}%", Modifier.weight(1f))
        }
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            StatBox("To'g'ri javoblar", "${state.totalCorrect()}", Modifier.weight(1f))
            StatBox("Noto'g'ri javoblar", "${state.totalWrong()}", Modifier.weight(1f))
        }
        LCard(modifier = Modifier.fillMaxWidth()) {
            Text("O'rganish progressi", fontWeight = FontWeight.SemiBold)
            Text("Mavzular: ${state.lessonsDone.size} / $lessons", color = MaterialTheme.colorScheme.onSurfaceVariant)
            Text("O'qilgan hujjatlar: ${state.docsRead.size}", color = MaterialTheme.colorScheme.onSurfaceVariant)
            Text("Ko'rilgan videolar: ${state.videosDone.size}", color = MaterialTheme.colorScheme.onSurfaceVariant)
            Text("Eshitilgan audiolar: ${state.audiosDone.size}", color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        SectionTitle("Oxirgi 7 kun faolligi (savollar)")
        LCard(modifier = Modifier.fillMaxWidth()) {
            Row(Modifier.fillMaxWidth().height(110.dp), horizontalArrangement = Arrangement.SpaceEvenly, verticalAlignment = Alignment.Bottom) {
                act.forEach { (label, n) ->
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("$n", style = MaterialTheme.typography.labelSmall)
                        val h: Dp = maxOf(2.dp, (56.dp * n) / maxN)
                        Box(Modifier.width(20.dp).height(h).clip(RoundedCornerShape(4.dp)).background(MaterialTheme.colorScheme.primary))
                        Text(label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            }
        }
        SectionTitle("Test tarixi")
        if (state.results.isEmpty()) {
            Text("Hali test yechilmagan.", color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        state.results.reversed().take(20).forEach { r ->
            LCard(modifier = Modifier.fillMaxWidth()) {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text(state.categoryTitle(r.categoryId), fontWeight = FontWeight.SemiBold, modifier = Modifier.weight(1f))
                    Text("${r.percent}%", fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                }
                HorizontalDivider(Modifier.padding(vertical = 6.dp))
                Text(
                    "${r.correct}/${r.total} to'g'ri · ${fmtDuration(r.seconds)} · ${fmtDate(r.timestamp)}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}
