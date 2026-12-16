package id.web.ibuku.radio

import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.unit.IntOffset
import kotlinx.coroutines.launch
import kotlin.math.roundToInt
import androidx.compose.foundation.background
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp

@Composable
fun LayarPodcast(vm: RadioViewModel, pod: Podcast, kembali: () -> Unit) {
    val eps = vm.episodeDari(pod.feed)
    var konfirmasiHapus by remember { mutableStateOf(false) }
    LazyColumn(Modifier.fillMaxSize(), contentPadding = PaddingValues(bottom = 16.dp)) {
        item {
            Row(Modifier.padding(horizontal = 8.dp)) {
                IconButton(onClick = kembali) {
                    Icon(Ikon.ArrowBack, contentDescription = t("Kembali", "Back"))
                }
            }
            Column(Modifier.padding(horizontal = 20.dp)) {
                Row(verticalAlignment = Alignment.Top) {
                    Cover(pod.cover, 110.dp, 20)
                    Spacer(Modifier.width(16.dp))
                    Column(Modifier.weight(1f)) {
                        Text(pod.judul, style = MaterialTheme.typography.headlineSmall)
                        Text(pod.penulis, color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(vertical = 4.dp))
                        Text(t("${eps.size} episode", "${eps.size} episodes"), style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold)
                    }
                }
                if (pod.deskripsi.isNotEmpty()) {
                    Text(pod.deskripsi, style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(top = 14.dp))
                }
                Spacer(Modifier.height(14.dp))
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    Button(onClick = { eps.firstOrNull()?.let { vm.putar(it, eps) } },
                        modifier = Modifier.weight(1f).height(50.dp), enabled = eps.isNotEmpty()) {
                        Icon(Ikon.PlayArrow, null); Spacer(Modifier.width(6.dp))
                        Text(t("Putar terbaru", "Play latest"), maxLines = 1, softWrap = false)
                    }
                    if (pod.feed != FEED_BAWAAN) {
                        OutlinedButton(onClick = { konfirmasiHapus = true },
                            modifier = Modifier.height(50.dp)) { Text(t("Berhenti", "Unsubscribe"), maxLines = 1, softWrap = false) }
                    }
                }
                Row(Modifier.fillMaxWidth().padding(top = 6.dp),
                    verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        Text(t("Unduh otomatis", "Auto-download"), style = MaterialTheme.typography.titleMedium)
                        Text(t("Episode baru langsung diunduh buat offline", "New episodes download automatically for offline"),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    Switch(checked = pod.autoUnduh, onCheckedChange = { vm.aturAutoUnduh(pod, it) })
                }
            }
            LabelBagian(t("Semua Episode", "All Episodes"))
        }
        itemsIndexed(eps, key = { i, ep -> "$i-" + ep.id }) { _, ep -> BarisEpisode(vm, ep, eps) }
    }
    if (konfirmasiHapus) {
        AlertDialog(
            onDismissRequest = { konfirmasiHapus = false },
            title = { Text(t("Berhenti berlangganan?", "Unsubscribe?")) },
            text = { Text(t("${pod.judul} akan dihapus dari langganan. Episode terunduh tetap ada.", "${pod.judul} will be removed from your subscriptions. Downloaded episodes will stay.")) },
            confirmButton = {
                TextButton(onClick = { konfirmasiHapus = false; vm.berhentiLangganan(pod); kembali() }) {
                    Text(t("Berhenti", "Unsubscribe"))
                }
            },
            dismissButton = { TextButton(onClick = { konfirmasiHapus = false }) { Text(t("Batal", "Cancel")) } },
        )
    }
}

@Composable
fun LayarPustaka(vm: RadioViewModel, bukaPodcast: (Podcast) -> Unit) {
    var dialogDaftar by remember { mutableStateOf(false) }
    var namaDaftar by remember { mutableStateOf("") }
    val terunduh = vm.semuaEpisode().filter { vm.unduhan.containsKey(it.id) }
    LazyColumn(Modifier.fillMaxSize(), contentPadding = PaddingValues(bottom = 16.dp)) {
        item { LabelBagian(t("Langganan", "Subscriptions")) }
        items(vm.langganan, key = { it.feed }) { pod ->
            Row(Modifier.fillMaxWidth().clickable { bukaPodcast(pod) }
                .padding(horizontal = 20.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically) {
                Cover(pod.cover, 56.dp)
                Spacer(Modifier.width(12.dp))
                Column(Modifier.weight(1f)) {
                    Text(pod.judul, style = MaterialTheme.typography.titleMedium, maxLines = 1,
                        overflow = TextOverflow.Ellipsis)
                    Text(t("${vm.episodeDari(pod.feed).size} episode", "${vm.episodeDari(pod.feed).size} episodes"),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                Icon(Ikon.ChevronRight, null,
                    tint = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
        item {
            Row(Modifier.fillMaxWidth().padding(end = 12.dp), verticalAlignment = Alignment.CenterVertically) {
                Box(Modifier.weight(1f)) { LabelBagian(t("Daftar Putar", "Playlists")) }
                IconButton(onClick = { dialogDaftar = true }) {
                    Icon(Ikon.Add, contentDescription = t("Buat daftar", "Create playlist"))
                }
            }
        }
        if (vm.daftar.isEmpty()) {
            item {
                Text(t("Belum ada daftar. Buat daftar lalu tambah episode lewat menu titik tiga.", "No playlists yet. Create one, then add episodes from the episode menu."),
                    Modifier.padding(horizontal = 20.dp),
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    style = MaterialTheme.typography.bodySmall)
            }
        }
        items(vm.daftar, key = { it.nama }) { d ->
            val eps = d.episodeIds.mapNotNull { vm.episodeById(it) }
            var buka by remember(d.nama) { mutableStateOf(false) }
            Column {
                Row(Modifier.fillMaxWidth().clickable { buka = !buka }
                    .padding(horizontal = 20.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically) {
                    Box(Modifier.size(48.dp).clip(RoundedCornerShape(14.dp))
                        .background(MaterialTheme.colorScheme.primaryContainer),
                        contentAlignment = Alignment.Center) {
                        Icon(Ikon.QueueMusic, null,
                            tint = MaterialTheme.colorScheme.primary)
                    }
                    Spacer(Modifier.width(12.dp))
                    Column(Modifier.weight(1f)) {
                        Text(d.nama, style = MaterialTheme.typography.titleMedium)
                        Text(t("${eps.size} episode", "${eps.size} episodes"), style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    if (eps.isNotEmpty()) {
                        FilledIconButton(onClick = { vm.putar(eps.first(), eps) }) {
                            Icon(Ikon.PlayArrow, contentDescription = t("Putar daftar", "Play playlist"))
                        }
                    }
                    IconButton(onClick = { vm.hapusDaftar(d) }) {
                        Icon(Ikon.Delete, contentDescription = t("Hapus daftar", "Delete playlist"))
                    }
                }
                if (buka) eps.forEach { ep -> BarisEpisode(vm, ep, eps) }
            }
        }
        item { LabelBagian(t("Terunduh (${terunduh.size})", "Downloaded (${terunduh.size})")) }
        if (terunduh.isEmpty()) {
            item {
                Text(t("Belum ada episode terunduh buat offline.", "No downloaded episodes for offline listening."),
                    Modifier.padding(horizontal = 20.dp),
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    style = MaterialTheme.typography.bodySmall)
            }
        }
        itemsIndexed(terunduh, key = { i, ep -> "unduh-$i-" + ep.id }) { _, ep ->
            BarisEpisode(vm, ep, terunduh)
        }
    }
    if (dialogDaftar) {
        AlertDialog(
            onDismissRequest = { dialogDaftar = false },
            title = { Text(t("Daftar baru", "New playlist")) },
            text = {
                OutlinedTextField(namaDaftar, { namaDaftar = it }, label = { Text(t("Nama daftar", "Playlist name")) },
                    singleLine = true, modifier = Modifier.fillMaxWidth())
            },
            confirmButton = {
                TextButton(onClick = { vm.buatDaftar(namaDaftar); namaDaftar = ""; dialogDaftar = false }) {
                    Text(t("Buat", "Create"))
                }
            },
            dismissButton = { TextButton(onClick = { dialogDaftar = false }) { Text(t("Batal", "Cancel")) } },
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun LayarAtur(vm: RadioViewModel) {
    LazyColumn(Modifier.fillMaxSize(), contentPadding = PaddingValues(bottom = 16.dp)) {
        item {
            Card(Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp),
                shape = RoundedCornerShape(28.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)) {
                Column(Modifier.padding(20.dp)) {
                    Text(t("TAMPILAN", "APPEARANCE"), style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Spacer(Modifier.height(14.dp))
                    Text(t("Tema aplikasi", "App theme"), style = MaterialTheme.typography.titleMedium)
                    Text(t("Terang, gelap, atau mengikuti sistem HP", "Light, dark, or follow your phone system"),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Spacer(Modifier.height(10.dp))
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf("sistem" to t("Sistem", "System"), "terang" to t("Terang", "Light"), "gelap" to t("Gelap", "Dark")).forEach { (v, label) ->
                            FilterChip(selected = vm.tema == v, onClick = { vm.aturTema(v) },
                                label = { Text(label, maxLines = 1, softWrap = false) })
                        }
                    }
                    Spacer(Modifier.height(20.dp))
                    Text(t("Warna aksen", "Accent color"), style = MaterialTheme.typography.titleMedium)
                    Text(t("Palet Material You untuk seluruh aplikasi", "Material You palette for the whole app"),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Spacer(Modifier.height(12.dp))
                    // 8 palet membungkus otomatis (5x52+gap lama = 316dp,
                    // melebihi ruang kartu ~288dp di layar 360dp)
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(12.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)) {
                            PALET.forEach { p ->
                                val idx = PALET.indexOf(p)
                                val terpilih = vm.palet == idx
                                Box(
                                    Modifier.size(48.dp).clip(CircleShape)
                                        .background(p.gelap)
                                        .clickable { vm.aturPalet(idx) },
                                    contentAlignment = Alignment.Center
                                ) {
                                    if (terpilih) Icon(Ikon.Check, contentDescription = p.nama,
                                        tint = Color(0xFF0B1F1C))
                                }
                            }
                    }
                    Spacer(Modifier.height(20.dp))
                    Text(t("Bahasa", "Language"), style = MaterialTheme.typography.titleMedium)
                    Text(t("Bahasa tampilan aplikasi", "App display language"),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Spacer(Modifier.height(10.dp))
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf("id" to "Bahasa Indonesia", "en" to "English").forEach { (v, label) ->
                            FilterChip(selected = vm.bahasa == v, onClick = { vm.aturBahasa(v) },
                                label = { Text(label, maxLines = 1, softWrap = false) })
                        }
                    }
                }
            }
            Card(Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp),
                shape = RoundedCornerShape(28.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)) {
                Column(Modifier.padding(20.dp)) {
                    Text(t("TENTANG", "ABOUT"), style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Spacer(Modifier.height(10.dp))
                    Text(t("Radio iBuku versi 2.0.7", "Radio iBuku version 2.0.7"), style = MaterialTheme.typography.titleMedium)
                    Text(t("Aplikasi podcast native Jetpack Compose + Media3. Feed bawaan Redaksi Membaca dari radio.ibuku.web.id, pencarian podcast dari Apple Podcasts. Tanpa akun, tanpa iklan, tanpa pelacakan.", "Native podcast app built with Jetpack Compose + Media3. Built-in Redaksi Membaca feed from radio.ibuku.web.id, podcast search via Apple Podcasts. No account, no ads, no tracking."),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(top = 6.dp))
                    Spacer(Modifier.height(12.dp))
                    Text(t("${vm.langganan.size} langganan · ${vm.semuaEpisode().size} episode · ${vm.unduhan.size} terunduh", "${vm.langganan.size} subscriptions · ${vm.semuaEpisode().size} episodes · ${vm.unduhan.size} downloaded"),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PemutarPenuh(vm: RadioViewModel, tutup: () -> Unit) {
    val ep = vm.episodeKini ?: return
    // Player ala Apple Music: lembar layar penuh yang bisa digeser
    // (slide) ke bawah buat nutup, latar ambient dari sampul yang
    // diburamkan, sampul besar menyusut saat jeda.
    val scope = rememberCoroutineScope()
    val density = androidx.compose.ui.platform.LocalDensity.current
    var tinggiPx by remember { mutableStateOf(0f) }
    val offsetY = remember { Animatable(4000f) }
    var menutup by remember { mutableStateOf(false) }
    fun tutupGeser() {
        if (menutup) return
        menutup = true
        scope.launch {
            offsetY.animateTo(
                if (tinggiPx > 0) tinggiPx else 4000f,
                tween(260, easing = FastOutSlowInEasing)
            )
            tutup()
        }
    }
    LaunchedEffect(Unit) {
        offsetY.animateTo(0f, tween(320, easing = FastOutSlowInEasing))
    }
    BackHandler { tutupGeser() }
    val skalaSampul by animateFloatAsState(
        if (vm.sedangMain) 1f else 0.9f, tween(350), label = "skalaSampul"
    )
    Box(
        Modifier.fillMaxSize()
            .onSizeChanged { tinggiPx = it.height.toFloat() }
    ) {
        Surface(
            Modifier.fillMaxSize()
                .offset { IntOffset(0, offsetY.value.roundToInt()) }
                .clip(
                    RoundedCornerShape(
                        topStart = if (offsetY.value > 4f) 28.dp else 0.dp,
                        topEnd = if (offsetY.value > 4f) 28.dp else 0.dp
                    )
                )
                .pointerInput(Unit) {
                    detectVerticalDragGestures(
                        onDragEnd = {
                            scope.launch {
                                if (offsetY.value > 130.dp.toPx()) tutupGeser()
                                else offsetY.animateTo(0f, tween(240, easing = FastOutSlowInEasing))
                            }
                        },
                        onDragCancel = {
                            scope.launch { offsetY.animateTo(0f, tween(240)) }
                        }
                    ) { _, dragAmount ->
                        scope.launch {
                            offsetY.snapTo((offsetY.value + dragAmount).coerceAtLeast(0f))
                        }
                    }
                },
            color = MaterialTheme.colorScheme.background,
            shadowElevation = 16.dp
        ) {
            Box(Modifier.fillMaxSize()) {
                // latar ambient: sampul diburamkan (Apple Music)
                if (ep.cover.startsWith("http")) {
                    coil.compose.AsyncImage(
                        model = ep.cover, contentDescription = null,
                        contentScale = androidx.compose.ui.layout.ContentScale.Crop,
                        modifier = Modifier.fillMaxSize().blur(70.dp),
                        alpha = 0.45f
                    )
                    Box(
                        Modifier.fillMaxSize()
                            .background(MaterialTheme.colorScheme.background.copy(alpha = 0.55f))
                    )
                }
                Column(
                    Modifier.fillMaxSize()
                        .statusBarsPadding().navigationBarsPadding()
                        .padding(horizontal = 28.dp).padding(bottom = 20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    // gagang geser
                    Box(
                        Modifier.padding(top = 10.dp, bottom = 6.dp)
                            .size(width = 44.dp, height = 5.dp)
                            .clip(RoundedCornerShape(3.dp))
                            .background(MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.45f))
                    )
                    BoxWithConstraints(
                        Modifier.fillMaxWidth().weight(1f),
                        contentAlignment = Alignment.Center
                    ) {
                        val sisi = minOf(maxWidth, maxHeight)
                        Box(
                            Modifier.size(sisi).scale(skalaSampul)
                                .shadow(24.dp, RoundedCornerShape(14.dp))
                        ) {
                            Cover(ep.cover, sisi, 14)
                        }
                    }
                    Spacer(Modifier.height(18.dp))
                    Row(
                        Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(Modifier.weight(1f)) {
                            Text(
                                ep.judul, style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Bold, maxLines = 2,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                ep.podcast,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                style = MaterialTheme.typography.titleMedium,
                                maxLines = 1, overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.padding(top = 2.dp)
                            )
                        }
                        val terunduhJudul = vm.unduhan.containsKey(ep.id)
                        FilledTonalIconButton(
                            onClick = {
                                if (terunduhJudul) vm.hapusUnduhan(ep) else vm.unduhEpisode(ep)
                            },
                            modifier = Modifier.size(40.dp)
                        ) {
                            Icon(
                                if (terunduhJudul) Ikon.Check else Ikon.Download,
                                contentDescription = if (terunduhJudul)
                                    t("Terunduh, ketuk buat hapus", "Downloaded, tap to delete")
                                else t("Unduh", "Download"),
                                modifier = Modifier.size(19.dp)
                            )
                        }
                    }
                    Spacer(Modifier.height(14.dp))
                    var geser by remember(ep.id) { mutableStateOf<Float?>(null) }
                    val durasi = vm.durasiMs.coerceAtLeast(1)
                    Slider(
                        value = geser ?: (vm.posisiMs.toFloat() / durasi).coerceIn(0f, 1f),
                        onValueChange = { geser = it },
                        onValueChangeFinished = {
                            geser?.let { vm.seekKe((it * durasi).toLong()) }
                            geser = null
                        },
                        modifier = Modifier.fillMaxWidth().height(28.dp),
                        colors = SliderDefaults.colors(
                            thumbColor = MaterialTheme.colorScheme.onSurface,
                            activeTrackColor = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.75f),
                            inactiveTrackColor = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.22f)
                        )
                    )
                    Row(Modifier.fillMaxWidth()) {
                        Text(
                            formatDurasi(vm.posisiMs / 1000),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1, softWrap = false
                        )
                        Spacer(Modifier.weight(1f))
                        Text(
                            "-" + formatDurasi(((durasi - vm.posisiMs).coerceAtLeast(0)) / 1000),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1, softWrap = false
                        )
                    }
                    Spacer(Modifier.height(8.dp))
                    // transport polos besar ala Apple Music
                    Row(
                        Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceEvenly
                    ) {
                        IconButton(onClick = { vm.sebelum() }, modifier = Modifier.size(56.dp)) {
                            Icon(
                                Ikon.SkipPrevious,
                                contentDescription = t("Sebelumnya", "Previous"),
                                modifier = Modifier.size(38.dp)
                            )
                        }
                        IconButton(onClick = { vm.lompat(-15_000) }, modifier = Modifier.size(56.dp)) {
                            Icon(
                                Ikon.Replay10,
                                contentDescription = t("Mundur 15 detik", "Back 15 seconds"),
                                modifier = Modifier.size(34.dp)
                            )
                        }
                        IconButton(onClick = { vm.toggleMain() }, modifier = Modifier.size(84.dp)) {
                            if (vm.buffering) CircularProgressIndicator(Modifier.size(40.dp))
                            else Icon(
                                if (vm.sedangMain) Ikon.Pause else Ikon.PlayArrow,
                                contentDescription = if (vm.sedangMain) t("Jeda", "Pause") else t("Putar", "Play"),
                                modifier = Modifier.size(72.dp)
                            )
                        }
                        IconButton(onClick = { vm.lompat(30_000) }, modifier = Modifier.size(56.dp)) {
                            Icon(
                                Ikon.Forward30,
                                contentDescription = t("Maju 30 detik", "Forward 30 seconds"),
                                modifier = Modifier.size(34.dp)
                            )
                        }
                        IconButton(
                            onClick = { vm.berikut() }, modifier = Modifier.size(56.dp),
                            enabled = vm.adaBerikut
                        ) {
                            Icon(
                                Ikon.SkipNext,
                                contentDescription = t("Berikutnya", "Next"),
                                modifier = Modifier.size(38.dp),
                                tint = if (vm.adaBerikut) MaterialTheme.colorScheme.onSurface
                                else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.3f)
                            )
                        }
                    }
                    Spacer(Modifier.height(10.dp))
                    // baris bawah ala Apple Music: kecepatan, timer, antrean
                    Row(
                        Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceEvenly
                    ) {
                        val kecepatanList = listOf(0.8f, 1f, 1.25f, 1.5f, 1.75f, 2f)
                        TextButton(onClick = {
                            val idx = kecepatanList.indexOfFirst { it == vm.kecepatan }
                            vm.aturKecepatan(kecepatanList[(idx + 1) % kecepatanList.size])
                        }) {
                            Text(
                                "${vm.kecepatan}x".replace(".0x", "x"),
                                fontWeight = FontWeight.Bold, maxLines = 1, softWrap = false,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        var menuTimer by remember { mutableStateOf(false) }
                        Box {
                            IconButton(onClick = { menuTimer = true }) {
                                Icon(
                                    Ikon.Bedtime,
                                    contentDescription = t("Timer tidur", "Sleep timer"),
                                    tint = if (vm.timerTidurMenit > 0)
                                        MaterialTheme.colorScheme.primary
                                    else MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            if (vm.timerTidurMenit > 0) {
                                Text(
                                    "${vm.timerTidurMenit}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.primary,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.align(Alignment.TopEnd)
                                )
                            }
                            DropdownMenu(expanded = menuTimer, onDismissRequest = { menuTimer = false }) {
                                listOf(0, 5, 10, 15, 30, 45, 60).forEach { m ->
                                    DropdownMenuItem(
                                        text = { Text(if (m == 0) t("Mati", "Off") else t("$m menit", "$m minutes")) },
                                        onClick = { menuTimer = false; vm.aturTimerTidur(m) })
                                }
                            }
                        }
                        IconButton(onClick = {
                            vm.pesan = t(
                                "Antrean ${vm.antrean.size} episode",
                                "Queue: ${vm.antrean.size} episodes"
                            )
                        }) {
                            Icon(
                                Ikon.QueueMusic,
                                contentDescription = t("Antrean (${vm.antrean.size})", "Queue (${vm.antrean.size})"),
                                tint = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }
        }
    }
}
