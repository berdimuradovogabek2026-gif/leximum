@file:OptIn(ExperimentalMaterial3Api::class)

package uz.leximum.app.ui

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.DrawerValue
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalDrawerSheet
import androidx.compose.material3.ModalNavigationDrawer
import androidx.compose.material3.NavigationDrawerItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.rememberDrawerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import kotlinx.coroutines.launch
import uz.leximum.app.data.AppState
import uz.leximum.app.data.Brand

object Routes {
    const val HOME = "home"
    const val TESTS = "tests"
    const val LEARN = "learn"
    const val LIBRARY = "library"
    const val PDF = "pdf"
    const val VIDEO = "video"
    const val AUDIO = "audio"
    const val DAILY = "daily"
    const val CONTESTS = "contests"
    const val STATS = "stats"
    const val PROFILE = "profile"
    const val SETTINGS = "settings"
    const val HELP = "help"
    const val QUIZ = "quiz"
    const val RESULT = "result"

    data class Item(val route: String, val label: String)

    val drawerItems = listOf(
        Item(HOME, "Bosh sahifa"),
        Item(TESTS, "Testlar"),
        Item(LEARN, "Ta'lim materiallari"),
        Item(LIBRARY, "Qonunchilik kutubxonasi"),
        Item(PDF, "PDF materiallar"),
        Item(VIDEO, "Video darslar"),
        Item(AUDIO, "Audio darslar"),
        Item(DAILY, "Kunlik vazifalar"),
        Item(CONTESTS, "Musobaqalar"),
        Item(STATS, "Statistika va natijalar"),
        Item(PROFILE, "Profil"),
        Item(SETTINGS, "Sozlamalar"),
        Item(HELP, "Yordam va aloqa")
    )
}

@Composable
fun LeximumApp(state: AppState) {
    val nav = rememberNavController()
    val drawerState = rememberDrawerState(DrawerValue.Closed)
    val scope = rememberCoroutineScope()
    val backEntry by nav.currentBackStackEntryAsState()
    val route = backEntry?.destination?.route ?: Routes.HOME
    val isMain = Routes.drawerItems.any { it.route == route }
    var confirmExit by remember { mutableStateOf(false) }

    val go: (String) -> Unit = { r ->
        nav.navigate(r) {
            popUpTo(Routes.HOME)
            launchSingleTop = true
        }
    }

    BackHandler(enabled = route == Routes.QUIZ) { confirmExit = true }

    val title = Routes.drawerItems.firstOrNull { it.route == route }?.label ?: when (route) {
        Routes.QUIZ -> "Test"
        Routes.RESULT -> "Natija"
        else -> Brand.NAME
    }

    ModalNavigationDrawer(
        drawerState = drawerState,
        gesturesEnabled = isMain,
        drawerContent = {
            ModalDrawerSheet {
                Column(Modifier.verticalScroll(rememberScrollState())) {
                    Row(Modifier.padding(horizontal = 24.dp, vertical = 20.dp), verticalAlignment = Alignment.CenterVertically) {
                        LogoMark(40.dp)
                        Spacer(Modifier.width(12.dp))
                        Column {
                            Text(Brand.NAME, style = MaterialTheme.typography.titleLarge, fontFamily = FontFamily.Serif, fontWeight = FontWeight.Bold)
                            Text("Huquqiy ta'lim", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                    Routes.drawerItems.forEach { item ->
                        NavigationDrawerItem(
                            label = { Text(item.label) },
                            selected = route == item.route,
                            onClick = {
                                scope.launch { drawerState.close() }
                                go(item.route)
                            },
                            modifier = Modifier.padding(horizontal = 12.dp)
                        )
                    }
                    Spacer(Modifier.height(16.dp))
                }
            }
        }
    ) {
        Scaffold(
            containerColor = MaterialTheme.colorScheme.background,
            topBar = {
                TopAppBar(
                    title = { Text(title, fontFamily = FontFamily.Serif, fontWeight = FontWeight.SemiBold) },
                    navigationIcon = {
                        if (isMain) {
                            IconButton(onClick = { scope.launch { drawerState.open() } }) {
                                Icon(Icons.Default.Menu, contentDescription = "Menyu")
                            }
                        } else {
                            IconButton(onClick = {
                                if (route == Routes.QUIZ) confirmExit = true else nav.popBackStack()
                            }) {
                                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Orqaga")
                            }
                        }
                    },
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = MaterialTheme.colorScheme.background,
                        titleContentColor = MaterialTheme.colorScheme.onBackground,
                        navigationIconContentColor = MaterialTheme.colorScheme.onBackground
                    )
                )
            }
        ) { padding ->
            NavHost(navController = nav, startDestination = Routes.HOME, modifier = Modifier.padding(padding)) {
                composable(Routes.HOME) { HomeScreen(state, go) }
                composable(Routes.TESTS) {
                    TestsScreen(state) { cat, level, n ->
                        if (state.startQuiz(cat, level, n)) nav.navigate(Routes.QUIZ)
                    }
                }
                composable(Routes.QUIZ) {
                    QuizScreen(
                        state,
                        onFinished = {
                            nav.navigate(Routes.RESULT) { popUpTo(Routes.QUIZ) { inclusive = true } }
                        },
                        onExit = { nav.popBackStack() }
                    )
                }
                composable(Routes.RESULT) {
                    ResultScreen(
                        state,
                        onRetry = {
                            if (state.retryLast()) {
                                nav.navigate(Routes.QUIZ) { popUpTo(Routes.RESULT) { inclusive = true } }
                            }
                        },
                        onBack = { nav.popBackStack() }
                    )
                }
                composable(Routes.LEARN) { LearnScreen(state) }
                composable(Routes.LIBRARY) { LibraryScreen(state) }
                composable(Routes.PDF) { PdfScreen(state) }
                composable(Routes.VIDEO) { MediaScreen(state, video = true) }
                composable(Routes.AUDIO) { MediaScreen(state, video = false) }
                composable(Routes.DAILY) { DailyScreen(state) }
                composable(Routes.CONTESTS) { ContestsScreen(state) }
                composable(Routes.STATS) { StatsScreen(state) }
                composable(Routes.PROFILE) { ProfileScreen(state) }
                composable(Routes.SETTINGS) { SettingsScreen(state) }
                composable(Routes.HELP) { HelpScreen() }
            }
        }
    }

    if (confirmExit) {
        AlertDialog(
            onDismissRequest = { confirmExit = false },
            title = { Text("Testni to'xtatish") },
            text = { Text("Joriy test yakunlanmasdan yopiladi va natija saqlanmaydi.") },
            confirmButton = {
                TextButton(onClick = {
                    confirmExit = false
                    state.cancelQuiz()
                    nav.popBackStack()
                }) { Text("To'xtatish") }
            },
            dismissButton = { TextButton(onClick = { confirmExit = false }) { Text("Davom etish") } }
        )
    }
}
