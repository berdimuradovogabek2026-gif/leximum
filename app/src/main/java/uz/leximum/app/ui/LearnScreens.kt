@file:OptIn(ExperimentalMaterial3Api::class)

package uz.leximum.app.ui

import android.net.Uri
import android.content.Intent
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import uz.leximum.app.data.AppState
import uz.leximum.app.data.LawDoc

@Composable
fun LearnScreen(state: AppState) {
    val lessons = state.content.lessons()
    val doneCount = lessons.count { it.id in state.lessonsDone }
    var openId by remember { mutableStateOf<String?>(state.nextLesson()?.id) }

    ScreenColumn {
        Text("O'tilgan mavzular: $doneCount / ${lessons.size}", fontWeight = FontWeight.SemiBold)
        LinearProgressIndicator(
            progress = { if (lessons.isEmpty()) 0f else doneCount.toFloat() / lessons.size },
            modifier = Modifier.fillMaxWidth()
        )
        state.content.categories().forEach { c ->
            val ls = lessons.filter { it.categoryId == c.id }
            if (ls.isNotEmpty()) {
                SectionTitle(c.title)
                ls.forEach { l ->
                    val done = l.id in state.lessonsDone
                    val open = openId == l.id
                    LCard(modifier = Modifier.fillMaxWidth(), onClick = { openId = if (open) null else l.id }) {
                        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                            Text(l.title, modifier = Modifier.weight(1f), fontWeight = FontWeight.SemiBold)
                            if (done) Icon(Icons.Default.Check, contentDescription = "O'tilgan", tint = successColor())
                        }
                        if (open) {
                            Spacer(Modifier.height(8.dp))
                            Text(l.body, style = MaterialTheme.typography.bodyMedium)
                            Spacer(Modifier.height(12.dp))
                            if (done) {
                                OutlinedButton(onClick = { state.toggleLesson(l.id) }) { Text("Belgini olib tashlash") }
                            } else {
                                Button(onClick = { state.toggleLesson(l.id) }) { Text("O'tildi deb belgilash") }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun LibraryScreen(state: AppState) {
    val ctx = LocalContext.current
    var query by remember { mutableStateOf("") }
    var kind by remember { mutableStateOf<String?>(null) }
    var opened by remember { mutableStateOf<LawDoc?>(null) }
    val docs = state.content.documents()
    val kinds = docs.map { it.kind }.distinct()
    val shown = docs.filter {
        (kind == null || it.kind == kind) &&
            (query.isBlank() || it.title.contains(query, true) || it.summary.contains(query, true))
    }

    Column(Modifier.fillMaxSize().padding(horizontal = 16.dp)) {
        OutlinedTextField(
            value = query,
            onValueChange = { query = it },
            label = { Text("Qidiruv") },
            leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )
        Row(
            Modifier.horizontalScroll(rememberScrollState()).padding(vertical = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            FilterChip(selected = kind == null, onClick = { kind = null }, label = { Text("Hammasi") })
            kinds.forEach { k -> FilterChip(selected = kind == k, onClick = { kind = k }, label = { Text(k) }) }
        }
        if (shown.isEmpty()) {
            Text("Hech narsa topilmadi.", color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp), contentPadding = androidx.compose.foundation.layout.PaddingValues(bottom = 16.dp)) {
            items(shown, key = { it.id }) { d ->
                val read = d.id in state.docsRead
                LCard(modifier = Modifier.fillMaxWidth(), onClick = { opened = d }) {
                    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                        Text(d.title, modifier = Modifier.weight(1f), fontWeight = FontWeight.SemiBold)
                        if (read) Icon(Icons.Default.Check, contentDescription = "O'qilgan", tint = successColor())
                    }
                    Text(d.kind, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary)
                }
            }
        }
    }

    val d = opened
    if (d != null) {
        val read = d.id in state.docsRead
        AlertDialog(
            onDismissRequest = { opened = null },
            title = { Text(d.title) },
            text = {
                Column {
                    Text(d.summary)
                    Spacer(Modifier.height(8.dp))
                    Text(
                        "Hujjatning to'liq va amaldagi matni rasmiy manbada (lex.uz) mavjud.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    state.markDocRead(d.id)
                    openUrl(ctx, d.url)
                }) { Text("Rasmiy matn") }
            },
            dismissButton = {
                Row {
                    TextButton(onClick = { state.toggleDocRead(d.id) }) { Text(if (read) "O'qilmagan" else "O'qildi") }
                    TextButton(onClick = { opened = null }) { Text("Yopish") }
                }
            }
        )
    }
}

@Composable
fun PdfScreen(state: AppState) {
    val ctx = LocalContext.current
    var query by remember { mutableStateOf("") }
    val launcher = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri: Uri? ->
        if (uri != null) {
            try {
                ctx.contentResolver.takePersistableUriPermission(uri, Intent.FLAG_GRANT_READ_URI_PERMISSION)
            } catch (e: Exception) {
            }
            state.addPdf(uri.toString(), displayName(ctx, uri))
        }
    }
    val shown = state.userPdfs.filter { query.isBlank() || it.name.contains(query, true) }

    Column(Modifier.fillMaxSize().padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        NoticeCard("Qurilmangizdagi PDF hujjatlarni (qonun, qo'llanma, konspekt) qo'shib, shu yerdan ochishingiz mumkin. Administrator orqali yuklanadigan PDF'lar keyinchalik server ulangach shu yerda paydo bo'ladi.")
        Button(onClick = { launcher.launch(arrayOf("application/pdf")) }, modifier = Modifier.fillMaxWidth()) {
            Text("PDF qo'shish")
        }
        if (state.userPdfs.isNotEmpty()) {
            OutlinedTextField(
                value = query,
                onValueChange = { query = it },
                label = { Text("Qidiruv") },
                leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
        }
        if (state.userPdfs.isEmpty()) {
            Text("Hali PDF qo'shilmagan.", color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            items(shown, key = { it.uri }) { p ->
                val read = "pdf:${p.uri}" in state.docsRead
                LCard(modifier = Modifier.fillMaxWidth()) {
                    Text(p.name, fontWeight = FontWeight.SemiBold)
                    if (read) Text("O'qilgan", style = MaterialTheme.typography.labelMedium, color = successColor())
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.padding(top = 8.dp)) {
                        Button(onClick = {
                            state.markDocRead("pdf:${p.uri}")
                            openPdf(ctx, p.uri)
                        }) { Text("Ochish") }
                        OutlinedButton(onClick = { state.removePdf(p.uri) }) { Text("O'chirish") }
                    }
                }
            }
        }
    }
}

@Composable
fun MediaScreen(state: AppState, video: Boolean) {
    val items = if (video) state.content.videos() else state.content.audios()
    val done = if (video) state.videosDone else state.audiosDone
    var cat by remember { mutableStateOf<String?>(null) }
    val cats = items.map { it.category }.distinct()
    val shown = items.filter { cat == null || it.category == cat }
    val doneWord = if (video) "Ko'rilgan" else "Eshitilgan"

    ScreenColumn {
        NoticeCard(
            "Media fayllar serverga hali ulanmagan, shuning uchun dars ijro etilmaydi. " +
                "Hozir ro'yxat, kategoriya va \"$doneWord\" deb belgilash ishlaydi; ijro etish server ulangach qo'shiladi."
        )
        Text("$doneWord: ${items.count { it.id in done }} / ${items.size}", fontWeight = FontWeight.SemiBold)
        Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            FilterChip(selected = cat == null, onClick = { cat = null }, label = { Text("Hammasi") })
            cats.forEach { c -> FilterChip(selected = cat == c, onClick = { cat = c }, label = { Text(c) }) }
        }
        shown.forEach { m ->
            val isDone = m.id in done
            LCard(modifier = Modifier.fillMaxWidth()) {
                Text(m.title, fontWeight = FontWeight.SemiBold)
                Text(m.category, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary)
                Spacer(Modifier.height(8.dp))
                if (isDone) {
                    OutlinedButton(onClick = { if (video) state.toggleVideo(m.id) else state.toggleAudio(m.id) }) {
                        Text("$doneWord — belgini olib tashlash")
                    }
                } else {
                    Button(onClick = { if (video) state.toggleVideo(m.id) else state.toggleAudio(m.id) }) {
                        Text("$doneWord deb belgilash")
                    }
                }
            }
        }
    }
}
