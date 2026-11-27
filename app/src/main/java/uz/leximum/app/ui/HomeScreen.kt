@file:OptIn(ExperimentalMaterial3Api::class)

package uz.leximum.app.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import uz.leximum.app.data.AppState
import uz.leximum.app.data.Brand
import uz.leximum.app.data.DailyTasks

@Composable
fun HomeScreen(state: AppState, go: (String) -> Unit) {
    val total = DailyTasks.all.size
    val done = state.doneCountToday()
    val lessons = state.content.lessons()
    val next = state.nextLesson()
    val unlocked = state.achievements().count { it.unlocked }

    ScreenColumn {
        Row(verticalAlignment = Alignment.CenterVertically) {
            LogoMark(48.dp)
            Spacer(Modifier.width(12.dp))
            Column {
                Text(
                    Brand.NAME,
                    style = MaterialTheme.typography.headlineSmall,
                    fontFamily = FontFamily.Serif,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )
                Text(Brand.SLOGAN, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }

        Text(
            if (state.userName.isBlank()) "Assalomu alaykum!" else "Assalomu alaykum, ${state.userName}!",
            style = MaterialTheme.typography.titleLarge,
            fontFamily = FontFamily.Serif
        )

        LCard {
            Text("Kunlik maqsad", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
            LinearProgressIndicator(
                progress = { done.toFloat() / total },
                modifier = Modifier.fillMaxWidth().padding(vertical = 10.dp)
            )
            Text("$done / $total vazifa bajarildi", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Spacer(Modifier.padding(4.dp))
            OutlinedButton(onClick = { go(Routes.DAILY) }) { Text("Vazifalarni ko'rish") }
        }

        Button(onClick = { go(Routes.TESTS) }, modifier = Modifier.fillMaxWidth()) {
            Text("Testni boshlash")
        }

        LCard(onClick = { go(Routes.LEARN) }) {
            Text("O'rganishni davom ettirish", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
            Text(
                if (next != null) next.title else "Barcha mavzular o'tilgan. Yangi mavzular qo'shilganda shu yerda ko'rinadi.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            StatBox("Testlar", "${state.results.size}", Modifier.weight(1f))
            StatBox("O'rtacha natija", "${state.averagePercent()}%", Modifier.weight(1f))
            StatBox("O'tilgan mavzu", "${state.lessonsDone.size}/${lessons.size}", Modifier.weight(1f))
        }

        LCard(onClick = { go(Routes.PROFILE) }) {
            Text("Yutuqlar", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
            Text("Ochilgan yutuqlar: $unlocked / ${state.achievements().size}", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }

        NoticeCard("E'lon: hozirgi savollar va darslar namunaviy to'plam. To'liq baza keyinchalik administrator orqali qo'shiladi.")
    }
}
