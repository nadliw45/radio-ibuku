package id.web.ibuku.radio

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.ui.text.input.ImeAction
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch

@Composable
fun Cover(url: String, ukuran: androidx.compose.ui.unit.Dp, radius: Int = 14) {
    Box(
        Modifier.size(ukuran).clip(RoundedCornerShape(radius.dp))
            .background(Color(0xFFC1272D)),
        contentAlignment = Alignment.Center
    ) {
        // logo gelombang cadangan bila cover belum tercache/offline
        Icon(Ikon.GraphicEq, contentDescription = null, tint = Color.White,
            modifier = Modifier.size(ukuran * 0.45f))
        if (url.startsWith("http")) {
            AsyncImage(model = url, contentDescription = null, contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize())
        }
    }
}

@Composable
fun LabelBagian(teks: String) {
    Text(teks.uppercase(), style = MaterialTheme.typography.labelSmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        modifier = Modifier.padding(start = 20.dp, end = 20.dp, top = 22.dp, bottom = 10.dp))
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BarisEpisode(
    vm: RadioViewModel, ep: Episode, antrean: List<Episode>,
    onPutar: () -> Unit = { vm.putar(ep, antrean) },
) {
    var menu by remember { mutableStateOf(false) }
    var dialogDaftar by remember { mutableStateOf(false) }
    val kini = vm.episodeKini?.id == ep.id
    val progresMs = vm.progres[ep.id] ?: 0L
    val fraksi = if (ep.durasiDetik > 0 && progresMs > 0)
        (progresMs / 1000f / ep.durasiDetik).coerceIn(0f, 1f) else 0f
    val terunduh = vm.unduhan.containsKey(ep.id)
    val unduhP = vm.unduhProgres[ep.id]
    val selesai = ep.id in vm.selesai

    Row(
        Modifier.fillMaxWidth().clickable { onPutar() }
            .padding(horizontal = 20.dp, vertical = 10.dp),
        verticalAlignment = Alignment.Top
    ) {
        Cover(ep.cover, 64.dp)
        Spacer(Modifier.width(14.dp))
        Column(Modifier.weight(1f)) {
            Text(ep.judul, style = MaterialTheme.typography.titleMedium, maxLines = 2,
                overflow = TextOverflow.Ellipsis,
                color = if (selesai) MaterialTheme.colorScheme.onSurfaceVariant
                        else MaterialTheme.colorScheme.onSurface)
            val meta = listOf(
                ep.podcast, formatTanggal(ep.tanggalMs), formatMenit(ep.durasiDetik),
                if (terunduh) t("Terunduh", "Downloaded") else formatUkuran(ep.ukuran),
                if (selesai) t("Sudah didengar", "Played") else "",
            ).filter { it.isNotEmpty() }.joinToString(" · ")
            Text(meta, style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 2)
            if (ep.deskripsi.isNotEmpty()) {
                Text(ep.deskripsi, style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 2, overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.padding(top = 3.dp))
            }
            if (fraksi > 0f) {
                LinearProgressIndicator(
                    progress = { fraksi },
                    modifier = Modifier.fillMaxWidth().padding(top = 8.dp).height(4.dp)
                        .clip(RoundedCornerShape(2.dp)),
                )
            }
            if (unduhP != null) {
                LinearProgressIndicator(
                    progress = { unduhP },
                    modifier = Modifier.fillMaxWidth().padding(top = 8.dp).height(4.dp)
                        .clip(RoundedCornerShape(2.dp)),
                )
                Text(t("Mengunduh ${(unduhP * 100).toInt()}%", "Downloading ${(unduhP * 100).toInt()}%"),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.primary)
            }
        }
        Spacer(Modifier.width(8.dp))
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            FilledIconButton(onClick = { if (kini) vm.toggleMain() else onPutar() },
                modifier = Modifier.size(48.dp)) {
                Icon(
                    if (kini && vm.sedangMain) Ikon.Pause else Ikon.PlayArrow,
                    contentDescription = if (kini && vm.sedangMain) t("Jeda", "Pause") else t("Putar", "Play"))
            }
            Box {
                IconButton(onClick = { menu = true }, modifier = Modifier.size(36.dp)) {
                    Icon(Ikon.MoreHoriz, contentDescription = t("Menu episode", "Episode menu"))
                }
                DropdownMenu(expanded = menu, onDismissRequest = { menu = false }) {
                    DropdownMenuItem(
                        text = { Text(if (terunduh) t("Hapus unduhan", "Delete download") else t("Unduh episode", "Download episode")) },
                        leadingIcon = { Icon(if (terunduh) Ikon.Delete else Ikon.Download, null) },
                        onClick = { menu = false; if (terunduh) vm.hapusUnduhan(ep) else vm.unduhEpisode(ep) })
                    DropdownMenuItem(
                        text = { Text(if (selesai) t("Tandai belum didengar", "Mark as unplayed") else t("Tandai sudah didengar", "Mark as played")) },
                        leadingIcon = { Icon(Ikon.CheckCircle, null) },
                        onClick = { menu = false; vm.tandaiSelesai(ep, !selesai) })
                    DropdownMenuItem(
                        text = { Text(t("Tambah ke daftar", "Add to playlist")) },
                        leadingIcon = { Icon(Ikon.PlaylistAdd, null) },
                        onClick = { menu = false; dialogDaftar = true })
                }
            }
        }
    }
    if (dialogDaftar) {
        var namaBaru by remember { mutableStateOf("") }
        AlertDialog(
            onDismissRequest = { dialogDaftar = false },
            title = { Text(t("Tambah ke daftar", "Add to playlist")) },
            text = {
                Column {
                    vm.daftar.forEach { d ->
                        TextButton(onClick = { vm.tambahKeDaftar(d, ep); dialogDaftar = false },
                            modifier = Modifier.fillMaxWidth()) {
                            Text("${d.nama} (${d.episodeIds.size})", Modifier.weight(1f))
                        }
                    }
                    OutlinedTextField(namaBaru, { namaBaru = it }, label = { Text(t("Daftar baru", "New playlist")) },
                        singleLine = true, modifier = Modifier.fillMaxWidth())
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    if (namaBaru.isNotBlank()) {
                        vm.buatDaftar(namaBaru)
                        vm.daftar.lastOrNull()?.let { vm.tambahKeDaftar(it, ep) }
                    }
                    dialogDaftar = false
                }) { Text(t("Buat & tambah", "Create & add")) }
            },
            dismissButton = { TextButton(onClick = { dialogDaftar = false }) { Text(t("Batal", "Cancel")) } },
        )
    }
}

@Composable
fun LayarBeranda(vm: RadioViewModel, bukaPodcast: (Podcast) -> Unit) {
    val semua = vm.semuaEpisode()
    val unggulan = vm.langganan.firstOrNull { it.feed == FEED_BAWAAN } ?: vm.langganan.firstOrNull()
    val lanjut = semua.filter { (vm.progres[it.id] ?: 0) > 3000 && it.id !in vm.selesai }.take(5)
    LazyColumn(Modifier.fillMaxSize(), contentPadding = PaddingValues(bottom = 16.dp)) {
        if (unggulan != null) {
            item {
                Card(
                    Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp),
                    shape = RoundedCornerShape(28.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer),
                ) {
                    Column(Modifier.padding(20.dp)) {
                        Row(verticalAlignment = Alignment.Top) {
                            Cover(unggulan.cover, 104.dp, 20)
                            Spacer(Modifier.width(16.dp))
                            Column(Modifier.weight(1f)) {
                                Text(t("PODCAST UNGGULAN", "FEATURED PODCAST"), style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.primary)
                                Text(unggulan.judul, style = MaterialTheme.typography.headlineSmall,
                                    maxLines = 2, overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.padding(vertical = 4.dp))
                                Text(unggulan.deskripsi, style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 4, overflow = TextOverflow.Ellipsis)
                            }
                        }
                        Spacer(Modifier.height(16.dp))
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            val eps = vm.episodeDari(unggulan.feed)
                            Button(onClick = { eps.firstOrNull()?.let { vm.putar(it, eps) } },
                                modifier = Modifier.weight(1f).height(50.dp),
                                enabled = eps.isNotEmpty()) {
                                Icon(Ikon.PlayArrow, null); Spacer(Modifier.width(6.dp))
                                Text(t("Putar terbaru", "Play latest"), maxLines = 1, softWrap = false)
                            }
                            FilledTonalButton(onClick = { bukaPodcast(unggulan) },
                                modifier = Modifier.weight(1f).height(50.dp)) {
                                Text(t("Lihat episode", "View episodes"), maxLines = 1, softWrap = false)
                            }
                        }
                    }
                }
            }
        }
        if (lanjut.isNotEmpty()) {
            item { LabelBagian(t("Lanjut Mendengarkan", "Continue Listening")) }
            itemsIndexed(lanjut, key = { i, ep -> "lanjut-$i-" + ep.id }) { _, ep ->
                BarisEpisode(vm, ep, vm.episodeDari(ep.feed))
            }
        }
        item { LabelBagian(t("Episode Terbaru", "Latest Episodes")) }
        if (semua.isEmpty()) {
            item {
                Text(if (vm.memuat) t("Memuat feed…", "Loading feeds…") else t("Belum ada episode. Tarik segarkan di kanan atas.", "No episodes yet. Tap refresh at the top right."),
                    Modifier.padding(horizontal = 20.dp),
                    color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
        itemsIndexed(semua.take(30), key = { i, ep -> "$i-" + ep.id }) { _, ep ->
            BarisEpisode(vm, ep, vm.episodeDari(ep.feed))
        }
    }
}

@Composable
fun LayarJelajahi(vm: RadioViewModel, bukaPodcast: (Podcast) -> Unit) {
    var q by remember { mutableStateOf("") }
    var hasil by remember { mutableStateOf<List<Feed.HasilCari>>(emptyList()) }
    var mencari by remember { mutableStateOf(false) }
    var sudahCari by remember { mutableStateOf(false) }
    var rss by remember { mutableStateOf("") }
    val scope = rememberCoroutineScope()
    var jobCari by remember { mutableStateOf<Job?>(null) }
    fun cari() {
        val kata = q.trim()
        if (kata.isEmpty() || mencari) return
        jobCari?.cancel()
        mencari = true
        jobCari = scope.launch {
            try {
                hasil = Feed.cariApple(kata)
                sudahCari = true
            } catch (e: CancellationException) {
                throw e
            } catch (e: Throwable) {
                // jangan sampai pencarian bikin force close
                hasil = emptyList(); sudahCari = true
                vm.pesan = t("Pencarian gagal, coba lagi", "Search failed, try again")
            } finally {
                mencari = false
            }
        }
    }
    LazyColumn(Modifier.fillMaxSize(), contentPadding = PaddingValues(bottom = 16.dp)) {
        item {
            Column(Modifier.padding(horizontal = 20.dp)) {
                OutlinedTextField(
                    q, { q = it },
                    label = { Text(t("Cari podcast (Apple Podcasts)", "Search podcasts (Apple Podcasts)")) },
                    leadingIcon = { Icon(Ikon.Search, null) },
                    singleLine = true, modifier = Modifier.fillMaxWidth(),
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                    keyboardActions = KeyboardActions(onSearch = { cari() }),
                    trailingIcon = {
                        IconButton(onClick = { cari() }, enabled = !mencari) {
                            Icon(Ikon.ArrowForward, contentDescription = t("Cari", "Search"))
                        }
                    })
                if (mencari) LinearProgressIndicator(Modifier.fillMaxWidth().padding(top = 8.dp))
                Spacer(Modifier.height(14.dp))
                OutlinedTextField(
                    rss, { rss = it }, label = { Text(t("Tambah via alamat RSS", "Add via RSS address")) },
                    leadingIcon = { Icon(Ikon.RssFeed, null) },
                    singleLine = true, modifier = Modifier.fillMaxWidth(),
                    trailingIcon = {
                        IconButton(onClick = {
                            val tautan = rss.trim()
                            if (tautan.isNotBlank()) {
                                vm.langgananBaru(tautan) { ok -> if (ok) rss = "" }
                            }
                        }) { Icon(Ikon.Add, contentDescription = t("Tambah", "Add")) }
                    })
            }
        }
        if (hasil.isNotEmpty()) {
            item { LabelBagian(t("Hasil Pencarian", "Search Results")) }
            itemsIndexed(hasil, key = { i, h -> "$i-" + h.feed }) { _, h ->
                val sudah = vm.langganan.any { it.feed == h.feed }
                Row(Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically) {
                    Cover(h.cover, 56.dp)
                    Spacer(Modifier.width(12.dp))
                    Column(Modifier.weight(1f)) {
                        Text(h.judul, style = MaterialTheme.typography.titleMedium, maxLines = 2,
                            overflow = TextOverflow.Ellipsis)
                        Text(h.penulis, style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1)
                    }
                    if (sudah) {
                        FilledTonalButton(onClick = {
                            vm.langganan.firstOrNull { it.feed == h.feed }?.let(bukaPodcast)
                        }) { Text(t("Buka", "Open"), maxLines = 1, softWrap = false) }
                    } else {
                        Button(onClick = { vm.langgananBaru(h.feed) }) { Text(t("Langganan", "Subscribe"), maxLines = 1, softWrap = false) }
                    }
                }
            }
        } else if (sudahCari && !mencari) {
            item {
                Text(t("Tidak ketemu. Coba kata lain.", "No results. Try another keyword."),
                    Modifier.padding(horizontal = 20.dp, vertical = 12.dp),
                    color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
        item { LabelBagian(t("Langgananmu", "Your Subscriptions")) }
        items(vm.langganan, key = { it.feed }) { pod ->
            Row(Modifier.fillMaxWidth().clickable { bukaPodcast(pod) }
                .padding(horizontal = 20.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically) {
                Cover(pod.cover, 56.dp)
                Spacer(Modifier.width(12.dp))
                Column(Modifier.weight(1f)) {
                    Text(pod.judul, style = MaterialTheme.typography.titleMedium, maxLines = 1,
                        overflow = TextOverflow.Ellipsis)
                    Text("${vm.episodeDari(pod.feed).size} episode · ${pod.penulis}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1)
                }
                Icon(Ikon.ChevronRight, null,
                    tint = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
    }
}
