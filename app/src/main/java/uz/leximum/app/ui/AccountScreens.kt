@file:OptIn(ExperimentalMaterial3Api::class)

package uz.leximum.app.ui

import android.content.Intent
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import uz.leximum.app.data.AppState
import uz.leximum.app.data.Brand

@Composable
fun ProfileScreen(state: AppState) {
    val ctx = LocalContext.current
    var name by remember(state.userName) { mutableStateOf(state.userName) }
    val picker = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri: Uri? ->
        if (uri != null) {
            try {
                ctx.contentResolver.takePersistableUriPermission(uri, Intent.FLAG_GRANT_READ_URI_PERMISSION)
            } catch (e: Exception) {
            }
            state.setAvatar(uri.toString())
        }
    }
    ScreenColumn {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Avatar(state.avatarUri, state.userName, 72.dp)
            Spacer(Modifier.width(16.dp))
            Column {
                Text(
                    if (state.userName.isBlank()) "Foydalanuvchi" else state.userName,
                    style = MaterialTheme.typography.titleLarge,
                    fontFamily = FontFamily.Serif
                )
                Text(state.role.label, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedButton(onClick = { picker.launch(arrayOf("image/*")) }) { Text("Rasm tanlash") }
            if (state.avatarUri != null) {
                TextButton(onClick = { state.setAvatar(null) }) { Text("Rasmni olib tashlash") }
            }
        }
        OutlinedTextField(
            value = name,
            onValueChange = { name = it },
            label = { Text("Ism") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )
        Button(onClick = { state.setName(name) }, modifier = Modifier.fillMaxWidth()) { Text("Saqlash") }

        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            StatBox("Testlar", "${state.results.size}", Modifier.weight(1f))
            StatBox("O'rtacha", "${state.averagePercent()}%", Modifier.weight(1f))
            StatBox("Ball", "${state.points()}", Modifier.weight(1f))
        }

        SectionTitle("Yutuqlar")
        state.achievements().forEach { a ->
            LCard(modifier = Modifier.fillMaxWidth()) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        if (a.unlocked) Icons.Default.Star else Icons.Default.Lock,
                        contentDescription = null,
                        tint = if (a.unlocked) successColor() else MaterialTheme.colorScheme.outline
                    )
                    Spacer(Modifier.width(12.dp))
                    Column {
                        Text(a.title, fontWeight = FontWeight.SemiBold)
                        Text(a.description, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            }
        }
        NoticeCard("Ro'yxatdan o'tish va tizimga kirish hozircha ulanmagan (backend yo'q). Ma'lumotlar faqat shu qurilmada saqlanadi.")
    }
}

@Composable
fun SettingsScreen(state: AppState) {
    var confirmReset by remember { mutableStateOf(false) }
    ScreenColumn {
        SectionTitle("Rejim")
        LCard(modifier = Modifier.fillMaxWidth()) {
            listOf(0 to "Tizim bo'yicha", 1 to "Yorug' rejim", 2 to "Tungi rejim").forEach { (mode, label) ->
                Row(
                    Modifier.fillMaxWidth().clickable { state.setTheme(mode) }.padding(vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    RadioButton(selected = state.themeMode == mode, onClick = null)
                    Spacer(Modifier.width(12.dp))
                    Text(label)
                }
            }
        }

        SectionTitle("Ovoz")
        LCard(modifier = Modifier.fillMaxWidth()) {
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text("Test ovozlari", fontWeight = FontWeight.SemiBold)
                    Text("Javob tekshirilganda qisqa signal", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                Switch(checked = state.soundOn, onCheckedChange = { state.setSound(it) })
            }
            Spacer(Modifier.height(12.dp))
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text("Test paytida musiqa", fontWeight = FontWeight.SemiBold)
                    Text("Sozlama saqlanadi; musiqa fayllari hali qo'shilmagan", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                Switch(checked = state.musicOn, onCheckedChange = { state.setMusic(it) })
            }
        }

        SectionTitle("Ma'lumotlar")
        OutlinedButton(onClick = { confirmReset = true }, modifier = Modifier.fillMaxWidth()) {
            Text("Barcha ma'lumotlarni tozalash")
        }
        Text("LEXIMUM 1.0.0", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
    if (confirmReset) {
        AlertDialog(
            onDismissRequest = { confirmReset = false },
            title = { Text("Ma'lumotlarni tozalash") },
            text = { Text("Test natijalari, progress, profil va sozlamalar o'chiriladi. Bu amalni qaytarib bo'lmaydi.") },
            confirmButton = {
                TextButton(onClick = {
                    state.clearAll()
                    confirmReset = false
                }) { Text("Tozalash") }
            },
            dismissButton = { TextButton(onClick = { confirmReset = false }) { Text("Bekor qilish") } }
        )
    }
}

@Composable
fun HelpScreen() {
    val ctx = LocalContext.current
    ScreenColumn {
        LCard(modifier = Modifier.fillMaxWidth()) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                LogoMark(44.dp)
                Spacer(Modifier.width(12.dp))
                Column {
                    Text(Brand.NAME, style = MaterialTheme.typography.titleLarge, fontFamily = FontFamily.Serif, fontWeight = FontWeight.Bold)
                    Text("Versiya 1.0.0", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
            Spacer(Modifier.height(10.dp))
            Text(Brand.SLOGAN, style = MaterialTheme.typography.bodyMedium)
        }

        SectionTitle("Asoschi")
        LCard(modifier = Modifier.fillMaxWidth()) {
            Text(Brand.FOUNDER, fontWeight = FontWeight.SemiBold)
            Text("LEXIMUM asoschisi", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Spacer(Modifier.height(10.dp))
            Button(onClick = { openUrl(ctx, Brand.FOUNDER_URL) }, modifier = Modifier.fillMaxWidth()) {
                Text("Telegram: ${Brand.FOUNDER_TG}")
            }
            Spacer(Modifier.height(8.dp))
            OutlinedButton(onClick = { openUrl(ctx, Brand.CHANNEL_URL) }, modifier = Modifier.fillMaxWidth()) {
                Text("Telegram kanal: ${Brand.CHANNEL_TG}")
            }
        }

        SectionTitle("Hozirgi holat")
        LCard(modifier = Modifier.fillMaxWidth()) {
            Text("Ishlaydi: testlar, ta'lim, kutubxona, PDF qo'shish, kunlik vazifalar, statistika, profil, Light/Dark rejim (barchasi qurilmada).", style = MaterialTheme.typography.bodyMedium)
            Spacer(Modifier.height(8.dp))
            Text("Hali ulanmagan: server (backend), ro'yxatdan o'tish, video/audio ijrosi, global musobaqa, admin panel, AI yordamchi.", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }

        SectionTitle("Eslatma")
        Text(
            "Ilovadagi kontent o'quv maqsadida tayyorlangan. Qonun hujjatlarining amaldagi matnini har doim rasmiy manba (lex.uz) orqali tekshiring. Bu ilova yuridik maslahat o'rnini bosmaydi.",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}
