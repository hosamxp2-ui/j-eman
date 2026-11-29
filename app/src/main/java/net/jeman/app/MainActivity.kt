package net.jeman.app

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.lifecycle.viewmodel.compose.viewModel
import coil.compose.AsyncImage
import net.jeman.app.data.*

class MainActivity : ComponentActivity() { override fun onCreate(savedInstanceState: Bundle?) { super.onCreate(savedInstanceState); setContent { JEmanApp() } } }

private val Gold = Color(0xFFA87924)
@Composable fun JEmanApp(vm: AppViewModel = viewModel()) {
    var dark by remember { mutableStateOf(false) }
    MaterialTheme(colorScheme = if (dark) darkColorScheme(primary = Color(0xFFE0B96D)) else lightColorScheme(primary = Gold)) {
        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) { Surface(Modifier.fillMaxSize()) { AppShell(vm, dark) { dark = !dark } } }
    }
}
@Composable private fun AppShell(vm: AppViewModel, dark: Boolean, toggleDark: () -> Unit) {
    var tab by remember { mutableIntStateOf(0) }
    val titles = listOf("الرئيسية", "المحاضرات", "المرئيات", "المقالات", "حول التطبيق")
    Scaffold(topBar = { TopAppBar(title = { Text(titles[tab], fontWeight = FontWeight.Bold) }, actions = { IconButton(toggleDark) { Icon(if (dark) Icons.Default.LightMode else Icons.Default.DarkMode, "الوضع الليلي") } }) }, bottomBar = {
        NavigationBar { listOf(Icons.Default.Home, Icons.Default.Headphones, Icons.Default.PlayCircle, Icons.Default.Article, Icons.Default.Info).forEachIndexed { i, icon -> NavigationBarItem(selected = tab == i, onClick = { tab = i }, icon = { Icon(icon, null) }, label = { Text(titles[i]) }) } }
    }) { p -> Box(Modifier.padding(p)) { when (tab) { 0 -> Home(vm, { tab = 1 }); 1 -> Lectures(vm); 2 -> Videos(vm); 3 -> Articles(vm); else -> About(vm) } } }
}

@Composable private fun Home(vm: AppViewModel, goLectures: () -> Unit) {
    val state by vm.home.collectAsState(); var showSearch by remember { mutableStateOf(false) }
    if (showSearch) SearchScreen(vm, onClose = { showSearch = false }) else when { state.loading -> Loading(); state.error != null -> ErrorState(state.error!!, vm::refresh); else -> LazyColumn(contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        item { Column { Text("مرحباً بك في J-Eman", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold); Text("زادك من العلم والإيمان", color = MaterialTheme.colorScheme.onSurfaceVariant); Spacer(Modifier.height(12.dp)); OutlinedButton(onClick = { showSearch = true }, modifier = Modifier.fillMaxWidth()) { Icon(Icons.Default.Search, null); Spacer(Modifier.width(8.dp)); Text("ابحث في المحتوى") } } }
        item { SectionTitle("أحدث المحاضرات") { goLectures() } }
        items(state.lectures.take(4), key = { it.id }) { AudioRow(it, vm) }
        item { SectionTitle("أحدث المقالات") {} }
        items(state.articles.take(3), key = { it.id }) { ArticleRow(it) }
    }
}
@Composable private fun Lectures(vm: AppViewModel) { val s by vm.home.collectAsState(); when { s.loading -> Loading(); s.error != null -> ErrorState(s.error!!, vm::refresh); s.lectures.isEmpty() -> EmptyState("لا توجد محاضرات حالياً"); else -> LazyColumn(PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) { items(s.lectures, key = { it.id }) { AudioRow(it, vm) } } } }
@Composable private fun Videos(vm: AppViewModel) { val s by vm.home.collectAsState(); when { s.loading -> Loading(); s.error != null -> ErrorState(s.error!!, vm::refresh); s.videos.isEmpty() -> EmptyState("لا توجد مرئيات حالياً"); else -> LazyColumn(PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) { items(s.videos, key = { it.id }) { VideoRow(it) } } } }
@Composable private fun Articles(vm: AppViewModel) { val s by vm.home.collectAsState(); when { s.loading -> Loading(); s.error != null -> ErrorState(s.error!!, vm::refresh); s.articles.isEmpty() -> EmptyState("لا توجد مقالات حالياً"); else -> LazyColumn(PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) { items(s.articles, key = { it.id }) { ArticleRow(it) } } } }

@Composable private fun AudioRow(item: AudioLecture, vm: AppViewModel) { val context = LocalContext.current; val favorite by vm.favorites.collectAsState(); Card(Modifier.fillMaxWidth()) { Row(Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) { IconButton({ item.url?.let { context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(it))) } }) { Icon(Icons.Default.PlayArrow, "تشغيل") }; Column(Modifier.weight(1f)) { Text(item.title, fontWeight = FontWeight.SemiBold, textAlign = TextAlign.Right, modifier = Modifier.fillMaxWidth()); Text(item.category ?: item.date.orEmpty(), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant, textAlign = TextAlign.Right, modifier = Modifier.fillMaxWidth()) }; IconButton({ vm.toggleFavorite(item.id) }) { Icon(if (item.id in favorite) Icons.Default.Favorite else Icons.Default.FavoriteBorder, "مفضلة") } } } }
@Composable private fun VideoRow(item: VideoLesson) { val context = LocalContext.current; Card(Modifier.fillMaxWidth().clickable { item.url?.let { context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(it))) } }) { Column { if (item.thumbnail != null) AsyncImage(model = item.thumbnail, contentDescription = null, modifier = Modifier.fillMaxWidth().height(170.dp)); Row(Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) { Icon(Icons.Default.PlayCircle, null, tint = Gold); Spacer(Modifier.width(10.dp)); Text(item.title, fontWeight = FontWeight.SemiBold, modifier = Modifier.weight(1f)) } } } }
@Composable private fun ArticleRow(item: Article) { Card(Modifier.fillMaxWidth()) { Column(Modifier.padding(14.dp)) { if (item.image != null) AsyncImage(model = item.image, contentDescription = null, modifier = Modifier.fillMaxWidth().height(150.dp)); Text(item.title, fontWeight = FontWeight.Bold); item.brief?.let { Text(it, maxLines = 3, color = MaterialTheme.colorScheme.onSurfaceVariant) }; Text(item.date.orEmpty(), style = MaterialTheme.typography.labelSmall, color = Gold) } } }
@Composable private fun SearchScreen(vm: AppViewModel, onClose: () -> Unit) { var q by remember { mutableStateOf("") }; val results by vm.search.collectAsState(); Column(Modifier.padding(16.dp)) { Row(verticalAlignment = Alignment.CenterVertically) { IconButton(onClose) { Icon(Icons.Default.ArrowBack, "عودة") }; OutlinedTextField(q, { q = it; vm.search(it) }, Modifier.weight(1f), placeholder = { Text("ابحث في المقالات") }, singleLine = true) }; Spacer(Modifier.height(12.dp)); LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp)) { items(results, key = { it.id }) { ArticleRow(it) } } } }
@Composable private fun About(vm: AppViewModel) { val context = LocalContext.current; Column(Modifier.padding(24.dp), horizontalAlignment = Alignment.CenterHorizontally) { Text("J-Eman", style = MaterialTheme.typography.displaySmall, color = Gold, fontWeight = FontWeight.Bold); Text("منصة إيمانية وعلمية", style = MaterialTheme.typography.titleLarge); Spacer(Modifier.height(16.dp)); Text("تطبيق مفتوح للوصول إلى المحاضرات والمرئيات والمقالات من موقع جيمان. المحتوى يُحمّل مباشرة من واجهة الموقع الرسمية.", textAlign = TextAlign.Center); Spacer(Modifier.height(24.dp)); Button({ context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse("https://j-eman.net/"))) }) { Text("زيارة الموقع") } } }
@Composable private fun SectionTitle(text: String, action: () -> Unit) { Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) { Text(text, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f)); TextButton(action) { Text("عرض الكل") } } }
@Composable private fun Loading() { Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) { CircularProgressIndicator() } }
@Composable private fun ErrorState(message: String, retry: () -> Unit) { Box(Modifier.fillMaxSize().padding(24.dp), contentAlignment = Alignment.Center) { Column(horizontalAlignment = Alignment.CenterHorizontally) { Text(message, textAlign = TextAlign.Center); Spacer(Modifier.height(12.dp)); Button(retry) { Text("إعادة المحاولة") } } } }
@Composable private fun EmptyState(message: String) { Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) { Text(message, color = MaterialTheme.colorScheme.onSurfaceVariant) } }
