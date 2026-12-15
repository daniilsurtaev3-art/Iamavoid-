package com.iamavoid.app

import android.net.Uri
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.media3.common.MediaItem
import androidx.media3.exoplayer.ExoPlayer
import kotlinx.coroutines.launch

private val Bg = Color(0xFF09090D)
private val Panel = Color(0xFF17171F)
private val Panel2 = Color(0xFF22222D)
private val Accent = Color(0xFFB7A0FF)
private val Muted = Color(0xFF9998A6)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { IamavoidApp() }
    }
}

@Composable
fun IamavoidApp() {
    val context = androidx.compose.ui.platform.LocalContext.current
    val player = remember { ExoPlayer.Builder(context).build() }
    var selectedTab by remember { mutableStateOf("Главная") }
    var currentTitle by remember { mutableStateOf("Выбери свой первый трек") }
    var currentUri by remember { mutableStateOf<Uri?>(null) }
    var isPlaying by remember { mutableStateOf(false) }
    var showAccount by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()

    DisposableEffect(Unit) { onDispose { player.release() } }

    val audioPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) {
            try {
                context.contentResolver.takePersistableUriPermission(
                    uri, android.content.Intent.FLAG_GRANT_READ_URI_PERMISSION
                )
            } catch (_: Exception) { }
            currentUri = uri
            currentTitle = uri.lastPathSegment?.substringAfterLast('/')?.substringAfterLast(':')
                ?: "Локальный аудиофайл"
            player.setMediaItem(MediaItem.fromUri(uri))
            player.prepare()
            player.play()
            isPlaying = true
        }
    }

    MaterialTheme(
        colorScheme = darkColorScheme(
            background = Bg, surface = Panel, primary = Accent,
            onBackground = Color.White, onSurface = Color.White
        )
    ) {
        Box(Modifier.fillMaxSize().background(Bg)) {
            Column(Modifier.fillMaxSize()) {
                Row(
                    Modifier.fillMaxWidth().padding(horizontal = 22.dp, vertical = 18.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text("iamavoid.", color = Color.White, fontSize = 27.sp, fontWeight = FontWeight.Black)
                        Text("YOUR MUSIC. YOUR WORLD.", color = Muted, fontSize = 9.sp, letterSpacing = 2.sp)
                    }
                    Box(
                        Modifier.size(42.dp).background(Panel2, CircleShape)
                            .clickable { showAccount = true },
                        contentAlignment = Alignment.Center
                    ) { Text("IA", color = Accent, fontWeight = FontWeight.Bold) }
                }

                when (selectedTab) {
                    "Главная" -> HomeScreen(
                        onOpenFiles = { audioPicker.launch(arrayOf("audio/*")) },
                        onAccount = { showAccount = true }
                    )
                    "Поиск" -> SearchScreen(onOpenFiles = { audioPicker.launch(arrayOf("audio/*")) })
                    "Медиатека" -> LibraryScreen(
                        currentTitle = currentTitle,
                        onOpenFiles = { audioPicker.launch(arrayOf("audio/*")) }
                    )
                    else -> ProfileScreen(onAccount = { showAccount = true })
                }

                Spacer(Modifier.weight(1f))
                MiniPlayer(
                    title = currentTitle,
                    isPlaying = isPlaying,
                    hasTrack = currentUri != null,
                    onPlay = {
                        if (currentUri != null) {
                            if (player.isPlaying) player.pause() else player.play()
                            isPlaying = player.isPlaying
                        } else audioPicker.launch(arrayOf("audio/*"))
                    }
                )
                NavigationBar(containerColor = Color(0xFF111117), contentColor = Muted) {
                    listOf("Главная", "Поиск", "Медиатека", "Профиль").forEach { tab ->
                        NavigationBarItem(
                            selected = selectedTab == tab,
                            onClick = { selectedTab = tab },
                            icon = { Text(
                                when (tab) {
                                    "Главная" -> "⌂"
                                    "Поиск" -> "⌕"
                                    "Медиатека" -> "▤"
                                    else -> "◉"
                                }, fontSize = 20.sp
                            ) },
                            label = { Text(tab, fontSize = 10.sp) },
                            colors = NavigationBarItemDefaults.colors(
                                selectedIconColor = Accent,
                                selectedTextColor = Color.White,
                                indicatorColor = Panel2,
                                unselectedIconColor = Muted,
                                unselectedTextColor = Muted
                            )
                        )
                    }
                }
            }

            if (showAccount) {
                AccountSheet(onClose = { showAccount = false })
            }
        }
    }
}

@Composable
private fun HomeScreen(onOpenFiles: () -> Unit, onAccount: () -> Unit) {
    LazyColumn(
        modifier = Modifier.fillMaxWidth(),
        contentPadding = PaddingValues(start = 20.dp, end = 20.dp, bottom = 16.dp),
        verticalArrangement = Arrangement.spacedBy(18.dp)
    ) {
        item {
            Text("С возвращением.", color = Color.White, fontSize = 25.sp, fontWeight = FontWeight.Bold)
            Text("Пусть музыка задаёт настроение.", color = Muted, fontSize = 14.sp)
        }
        item {
            Box(
                Modifier.fillMaxWidth().height(185.dp)
                    .background(
                        Brush.linearGradient(listOf(Color(0xFF34264D), Color(0xFF15131D), Color(0xFF501F3B))),
                        RoundedCornerShape(24.dp)
                    ).padding(20.dp)
            ) {
                Column(Modifier.align(Alignment.BottomStart)) {
                    Text("IAMAVOID SELECTS", color = Accent, fontSize = 10.sp, letterSpacing = 2.sp)
                    Spacer(Modifier.height(7.dp))
                    Text("Найди свой\nзвук.", color = Color.White, fontSize = 31.sp, fontWeight = FontWeight.Black, lineHeight = 34.sp)
                    Spacer(Modifier.height(8.dp))
                    Text("Твоя музыка начинается здесь", color = Color.LightGray, fontSize = 12.sp)
                }
            }
        }
        item { SectionTitle("ТВОЯ МУЗЫКА", "Добавь аудио с устройства") }
        item {
            ActionCard(
                title = "Импортировать треки",
                subtitle = "Открой аудиофайлы на телефоне",
                action = "Выбрать",
                onClick = onOpenFiles
            )
        }
        item { SectionTitle("СКОРО В IAMAVOID", "Музыкальный мир станет больше") }
        item {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                FeatureRow("♫", "Персональные рекомендации", "Подборки под твой вкус")
                FeatureRow("↗", "Профили исполнителей", "Музыка, релизы и подписчики")
                FeatureRow("↓", "Офлайн-библиотека", "Сохранённые треки на устройстве")
            }
        }
    }
}

@Composable
private fun SearchScreen(onOpenFiles: () -> Unit) {
    Column(Modifier.fillMaxWidth().padding(20.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
        Text("Поиск", color = Color.White, fontSize = 27.sp, fontWeight = FontWeight.Bold)
        OutlinedTextField(
            value = "", onValueChange = {},
            modifier = Modifier.fillMaxWidth(),
            enabled = false,
            placeholder = { Text("Поиск появится после подключения каталога", color = Muted) },
            shape = RoundedCornerShape(16.dp),
            colors = OutlinedTextFieldDefaults.colors(
                disabledBorderColor = Panel2, disabledTextColor = Color.White
            )
        )
        ActionCard("Слушать свои файлы", "Выбрать аудио с устройства", "Открыть", onOpenFiles)
        Text("Поиск по онлайн-каталогам подключим на следующем этапе.", color = Muted, fontSize = 13.sp)
    }
}

@Composable
private fun LibraryScreen(currentTitle: String, onOpenFiles: () -> Unit) {
    Column(Modifier.fillMaxWidth().padding(20.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
        Text("Медиатека", color = Color.White, fontSize = 27.sp, fontWeight = FontWeight.Bold)
        Text("ТВОЯ КОЛЛЕКЦИЯ", color = Muted, fontSize = 10.sp, letterSpacing = 2.sp)
        ActionCard("Локальная музыка", currentTitle, "Добавить", onOpenFiles)
        FeatureRow("♡", "Любимые треки", "Список появится после настройки библиотеки")
        FeatureRow("▤", "Плейлисты", "Создавай собственные подборки")
        FeatureRow("↓", "Загрузки", "Офлайн-раздел будет подключён к каталогу")
    }
}

@Composable
private fun ProfileScreen(onAccount: () -> Unit) {
    Column(Modifier.fillMaxWidth().padding(20.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
        Text("Профиль", color = Color.White, fontSize = 27.sp, fontWeight = FontWeight.Bold)
        Box(Modifier.size(72.dp).background(Panel2, CircleShape), contentAlignment = Alignment.Center) {
            Text("IA", color = Accent, fontSize = 25.sp, fontWeight = FontWeight.Black)
        }
        Text("Гость iamavoid", color = Color.White, fontSize = 20.sp, fontWeight = FontWeight.Bold)
        Text("Войди, чтобы синхронизировать библиотеку и профиль.", color = Muted)
        ActionCard("Аккаунт", "Telegram или Google", "Войти", onAccount)
    }
}

@Composable
private fun AccountSheet(onClose: () -> Unit) {
    Box(
        Modifier.fillMaxSize().background(Color(0xCC000000)).clickable { onClose() },
        contentAlignment = Alignment.Center
    ) {
        Column(
            Modifier.fillMaxWidth().padding(24.dp).background(Panel, RoundedCornerShape(24.dp))
                .clickable(enabled = false) {}.padding(22.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Text("Твой iamavoid", color = Color.White, fontSize = 23.sp, fontWeight = FontWeight.Bold)
            Text("Выбери способ входа. Для активации авторизации нужно подключить OAuth-проект и серверные ключи.", color = Muted, fontSize = 13.sp)
            Button(onClick = onClose, modifier = Modifier.fillMaxWidth(), colors = ButtonDefaults.buttonColors(containerColor = Panel2)) {
                Text("Google — подключим на этапе авторизации")
            }
            OutlinedButton(onClick = onClose, modifier = Modifier.fillMaxWidth()) {
                Text("Telegram — подключим на этапе авторизации")
            }
            TextButton(onClick = onClose, modifier = Modifier.align(Alignment.End)) { Text("Закрыть", color = Muted) }
        }
    }
}

@Composable
private fun MiniPlayer(title: String, isPlaying: Boolean, hasTrack: Boolean, onPlay: () -> Unit) {
    Row(
        Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 6.dp)
            .background(Panel, RoundedCornerShape(15.dp)).clickable { onPlay() }
            .padding(horizontal = 12.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(Modifier.size(42.dp).background(
            Brush.linearGradient(listOf(Color(0xFF654C91), Color(0xFF282036))),
            RoundedCornerShape(10.dp)
        ), contentAlignment = Alignment.Center) { Text("IA", color = Color.White, fontWeight = FontWeight.Black) }
        Column(Modifier.weight(1f).padding(horizontal = 11.dp)) {
            Text(title, color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.SemiBold, maxLines = 1, overflow = TextOverflow.Ellipsis)
            Text(if (hasTrack) "Локальный трек" else "Нажми, чтобы добавить музыку", color = Muted, fontSize = 10.sp)
        }
        Text(if (isPlaying) "Ⅱ" else "▶", color = Accent, fontSize = 20.sp, modifier = Modifier.padding(horizontal = 8.dp))
    }
}

@Composable
private fun SectionTitle(title: String, subtitle: String) {
    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Text(title, color = Muted, fontSize = 10.sp, letterSpacing = 2.sp, fontWeight = FontWeight.Bold)
        Text(subtitle, color = Color.White, fontSize = 17.sp, fontWeight = FontWeight.SemiBold)
    }
}

@Composable
private fun ActionCard(title: String, subtitle: String, action: String, onClick: () -> Unit) {
    Row(
        Modifier.fillMaxWidth().background(Panel, RoundedCornerShape(18.dp))
            .clickable { onClick() }.padding(16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(title, color = Color.White, fontWeight = FontWeight.SemiBold)
            Text(subtitle, color = Muted, fontSize = 12.sp)
        }
        Text(action, color = Accent, fontSize = 12.sp, fontWeight = FontWeight.Bold)
    }
}

@Composable
private fun FeatureRow(symbol: String, title: String, subtitle: String) {
    Row(
        Modifier.fillMaxWidth().background(Panel, RoundedCornerShape(16.dp)).padding(14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(Modifier.size(38.dp).background(Panel2, RoundedCornerShape(11.dp)), contentAlignment = Alignment.Center) {
            Text(symbol, color = Accent, fontSize = 19.sp)
        }
        Column(Modifier.padding(start = 12.dp)) {
            Text(title, color = Color.White, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
            Text(subtitle, color = Muted, fontSize = 11.sp)
        }
    }
}
