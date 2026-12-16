package id.web.ibuku.radio

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import androidx.lifecycle.viewmodel.compose.viewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        if (Build.VERSION.SDK_INT >= 33 &&
            ContextCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS)
            != PackageManager.PERMISSION_GRANTED) {
            ActivityCompat.requestPermissions(this, arrayOf(Manifest.permission.POST_NOTIFICATIONS), 1)
        }
        setContent {
            val vm: RadioViewModel = viewModel()
            RadioTheme(tema = vm.tema, paletIdx = vm.palet) {
                AplikasiRadio(vm)
            }
        }
    }
}

@Composable
fun AplikasiRadio(vm: RadioViewModel) {
    var tab by remember { mutableStateOf(0) }
    var detailFeed by remember { mutableStateOf<String?>(null) }
    var pemutarBuka by remember { mutableStateOf(false) }
    val snackbar = remember { SnackbarHostState() }

    LaunchedEffect(vm.pesan) {
        vm.pesan?.let { snackbar.showSnackbar(it); vm.pesan = null }
    }
    BackHandler(enabled = detailFeed != null) { detailFeed = null }

    val detailPod = detailFeed?.let { f -> vm.langganan.firstOrNull { it.feed == f } }

    Scaffold(
        modifier = Modifier.imePadding(),
        containerColor = MaterialTheme.colorScheme.background,
        snackbarHost = { SnackbarHost(snackbar) },
        topBar = {
            Row(
                Modifier.fillMaxWidth().statusBarsPadding()
                    .padding(horizontal = 20.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(Modifier.size(52.dp).clip(RoundedCornerShape(16.dp))
                    .background(Color(0xFFC1272D)), contentAlignment = Alignment.Center) {
                    Icon(Ikon.GraphicEq, contentDescription = null, tint = Color.White,
                        modifier = Modifier.size(30.dp))
                }
                Spacer(Modifier.width(14.dp))
                Column(Modifier.weight(1f)) {
                    Row {
                        Text("Radio ", style = MaterialTheme.typography.headlineSmall)
                        Text("iBuku", style = MaterialTheme.typography.headlineSmall,
                            color = MaterialTheme.colorScheme.primary)
                    }
                    Text(t("Redaksi Membaca dan podcast favoritmu", "Redaksi Membaca and your favorite podcasts"),
                        style = MaterialTheme.typography.bodySmall, maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                FilledTonalIconButton(onClick = { vm.segarkanSemua() }) {
                    if (vm.memuat) CircularProgressIndicator(Modifier.size(20.dp))
                    else Icon(Ikon.Refresh, contentDescription = t("Segarkan feed", "Refresh feeds"))
                }
            }
        },
        bottomBar = {
            Column(Modifier.navigationBarsPadding().padding(horizontal = 14.dp, vertical = 8.dp)) {
                // mini player
                vm.episodeKini?.let { ep ->
                    Card(
                        Modifier.fillMaxWidth().clickable { pemutarBuka = true },
                        shape = RoundedCornerShape(24.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.surfaceVariant),
                        elevation = CardDefaults.cardElevation(defaultElevation = 6.dp),
                    ) {
                        Column {
                            Row(Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically) {
                                Cover(ep.cover, 48.dp, 12)
                                Spacer(Modifier.width(12.dp))
                                Column(Modifier.weight(1f)) {
                                    Text(ep.judul, style = MaterialTheme.typography.titleMedium,
                                        maxLines = 1, overflow = TextOverflow.Ellipsis)
                                    Text(ep.podcast, style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1,
                                        overflow = TextOverflow.Ellipsis)
                                }
                                FilledIconButton(onClick = { vm.toggleMain() },
                                    modifier = Modifier.size(52.dp)) {
                                    if (vm.buffering) CircularProgressIndicator(Modifier.size(22.dp),
                                        color = MaterialTheme.colorScheme.onPrimary)
                                    else Icon(
                                        if (vm.sedangMain) Ikon.Pause else Ikon.PlayArrow,
                                        contentDescription = if (vm.sedangMain) t("Jeda", "Pause") else t("Putar", "Play"))
                                }
                            }
                            val fraksi = if (vm.durasiMs > 0)
                                (vm.posisiMs.toFloat() / vm.durasiMs).coerceIn(0f, 1f) else 0f
                            LinearProgressIndicator(progress = { fraksi },
                                modifier = Modifier.fillMaxWidth().height(3.dp))
                        }
                    }
                    Spacer(Modifier.height(8.dp))
                }
                // navigasi bawah melayang
                Surface(shape = RoundedCornerShape(32.dp),
                    color = MaterialTheme.colorScheme.surface,
                    shadowElevation = 8.dp) {
                    Row(Modifier.fillMaxWidth().padding(8.dp),
                        horizontalArrangement = Arrangement.SpaceEvenly) {
                        val menu = listOf(
                            Triple(t("Beranda", "Home"), Ikon.Home, 0),
                            Triple(t("Jelajahi", "Explore"), Ikon.Search, 1),
                            Triple(t("Pustaka", "Library"), Ikon.LibraryBooks, 2),
                            Triple(t("Atur", "Settings"), Ikon.Settings, 3),
                        )
                        menu.forEach { (label, ikon, idx) ->
                            val aktif = tab == idx && detailPod == null
                            Column(
                                Modifier.weight(1f).clip(RoundedCornerShape(24.dp))
                                    .background(if (aktif) MaterialTheme.colorScheme.primaryContainer
                                                else Color.Transparent)
                                    .clickable { tab = idx; detailFeed = null }
                                    .padding(vertical = 8.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Icon(ikon, contentDescription = label,
                                    tint = if (aktif) MaterialTheme.colorScheme.primary
                                           else MaterialTheme.colorScheme.onSurfaceVariant)
                                Text(label, style = MaterialTheme.typography.bodySmall, maxLines = 1,
                                    softWrap = false,
                                    fontWeight = if (aktif) FontWeight.Bold else FontWeight.Normal,
                                    color = if (aktif) MaterialTheme.colorScheme.primary
                                            else MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                        }
                    }
                }
            }
        }
    ) { padding ->
        Box(Modifier.padding(padding).fillMaxSize()) {
            if (detailPod != null) {
                LayarPodcast(vm, detailPod) { detailFeed = null }
            } else when (tab) {
                0 -> LayarBeranda(vm) { detailFeed = it.feed }
                1 -> LayarJelajahi(vm) { detailFeed = it.feed }
                2 -> LayarPustaka(vm) { detailFeed = it.feed }
                else -> LayarAtur(vm)
            }
        }
    }

    if (pemutarBuka && vm.episodeKini != null) {
        PemutarPenuh(vm) { pemutarBuka = false }
    }
}
