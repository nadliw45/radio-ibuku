package id.web.ibuku.radio

import android.app.Application
import android.content.ComponentName
import android.net.Uri
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import androidx.media3.common.MediaItem
import androidx.media3.common.MediaMetadata
import androidx.media3.common.PlaybackException
import androidx.media3.common.Player
import androidx.media3.session.MediaController
import androidx.media3.session.SessionToken
import coil.ImageLoader
import coil.request.ImageRequest
import com.google.common.util.concurrent.MoreExecutors
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File
import java.net.HttpURLConnection
import java.net.URL

class RadioViewModel(app: Application) : AndroidViewModel(app) {
    val store = Store(app)

    val langganan = mutableStateListOf<Podcast>().apply { addAll(store.muatLangganan()) }
    val cacheEp = mutableStateMapOf<String, List<Episode>>().apply { putAll(store.muatCacheEpisode()) }
    val progres = mutableStateMapOf<String, Long>().apply { putAll(store.muatProgres()) }
    val selesai = mutableStateListOf<String>().apply { addAll(store.muatSelesai()) }
    val unduhan = mutableStateMapOf<String, String>().apply { putAll(store.muatUnduhan()) }
    val daftar = mutableStateListOf<DaftarPutar>().apply { addAll(store.muatDaftar()) }
    val unduhProgres = mutableStateMapOf<String, Float>()

    var memuat by mutableStateOf(false)
    var pesan by mutableStateOf<String?>(null)
    var bahasa by mutableStateOf(store.bahasa)
    var tema by mutableStateOf(store.tema)
    var palet by mutableStateOf(store.palet)
    var kecepatan by mutableStateOf(store.kecepatan)

    // ---- pemutar ----
    private var controller: MediaController? = null
    var episodeKini by mutableStateOf<Episode?>(null)
    var antrean by mutableStateOf<List<Episode>>(emptyList())
    var sedangMain by mutableStateOf(false)
    var posisiMs by mutableStateOf(0L)
    var durasiMs by mutableStateOf(0L)
    var buffering by mutableStateOf(false)
    var timerTidurMenit by mutableStateOf(0)
    private var timerJob: Job? = null
    private var loopJob: Job? = null

    init {
        Bahasa.inggris = bahasa == "en"
        sambungController()
        segarkanSemua(awal = true)
    }

    private fun sambungController() {
        val token = SessionToken(getApplication(), ComponentName(getApplication(), PlaybackService::class.java))
        val future = MediaController.Builder(getApplication(), token).buildAsync()
        future.addListener({
            val c = future.get()
            controller = c
            c.setPlaybackSpeed(kecepatan)
            c.addListener(object : Player.Listener {
                override fun onIsPlayingChanged(isPlaying: Boolean) { sedangMain = isPlaying }
                override fun onPlaybackStateChanged(state: Int) {
                    buffering = state == Player.STATE_BUFFERING
                    if (state == Player.STATE_ENDED) tandaiSelesaiKini()
                }
                override fun onMediaItemTransition(item: MediaItem?, reason: Int) {
                    val id = item?.mediaId
                    val ep = antrean.firstOrNull { it.id == id }
                    if (ep != null) {
                        simpanProgresKini()
                        episodeKini = ep
                        posisiMs = 0
                    }
                }
                override fun onPlayerError(error: PlaybackException) {
                    pesan = t("Gagal memutar: ${error.errorCodeName}", "Playback failed: ${error.errorCodeName}")
                }
            })
            mulaiLoop()
        }, MoreExecutors.directExecutor())
    }

    private fun mulaiLoop() {
        loopJob?.cancel()
        loopJob = viewModelScope.launch {
            var hitung = 0
            while (true) {
                val c = controller
                if (c != null && episodeKini != null) {
                    posisiMs = c.currentPosition.coerceAtLeast(0)
                    durasiMs = c.duration.takeIf { it > 0 } ?: (episodeKini!!.durasiDetik * 1000)
                    if (++hitung % 5 == 0) simpanProgresKini()
                }
                delay(500)
            }
        }
    }

    private fun simpanProgresKini() {
        val ep = episodeKini ?: return
        val pos = controller?.currentPosition ?: return
        if (pos > 3000) {
            progres[ep.id] = pos
            store.simpanProgres(progres)
        }
    }

    private fun tandaiSelesaiKini() {
        val ep = episodeKini ?: return
        if (ep.id !in selesai) { selesai.add(ep.id); store.simpanSelesai(selesai.toSet()) }
        progres.remove(ep.id); store.simpanProgres(progres)
    }

    fun semuaEpisode(): List<Episode> =
        cacheEp.values.flatten().distinctBy { it.id }
            .sortedByDescending { it.tanggalMs }

    fun episodeDari(feed: String): List<Episode> = cacheEp[feed] ?: emptyList()

    fun segarkanSemua(awal: Boolean = false) {
        if (memuat) return
        memuat = true
        viewModelScope.launch {
            var baru = 0; var gagal = 0
            for (sub in langganan.toList()) {
                try {
                    val (pod, eps) = Feed.ambilFeed(sub.feed)
                    val lama = (cacheEp[sub.feed] ?: emptyList()).map { it.id }.toSet()
                    val epBaru = eps.filter { it.id !in lama }
                    if (cacheEp.containsKey(sub.feed)) baru += epBaru.size
                    cacheEp[sub.feed] = eps
                    // perbarui metadata langganan
                    val idx = langganan.indexOfFirst { it.feed == sub.feed }
                    if (idx >= 0) langganan[idx] = sub.copy(
                        judul = pod.judul, penulis = pod.penulis.ifEmpty { sub.penulis },
                        cover = pod.cover.ifEmpty { sub.cover },
                        deskripsi = pod.deskripsi.ifEmpty { sub.deskripsi },
                    )
                    if (sub.autoUnduh && epBaru.isNotEmpty() && lama.isNotEmpty()) {
                        epBaru.take(3).forEach { unduhEpisode(it) }
                    }
                } catch (e: Exception) { gagal++ }
            }
            store.simpanCacheEpisode(cacheEp)
            store.simpanLangganan(langganan)
            prefetchCover()
            memuat = false
            if (!awal) pesan = when {
                gagal > 0 -> t("Sebagian feed gagal dimuat", "Some feeds failed to load")
                baru > 0 -> t("$baru episode baru", "$baru new episodes")
                else -> t("Feed sudah terbaru", "Feeds are up to date")
            }
        }
    }

    private fun prefetchCover() {
        val ctx = getApplication<Application>()
        val loader = coil.Coil.imageLoader(ctx)
        val urls = (langganan.map { it.cover } + semuaEpisode().take(60).map { it.cover })
            .filter { it.startsWith("http") }.distinct().take(80)
        for (u in urls) loader.enqueue(ImageRequest.Builder(ctx).data(u).build())
    }

    fun langgananBaru(feed: String, selesai: (Boolean) -> Unit = {}) {
        if (langganan.any { it.feed == feed }) { pesan = t("Sudah dilanggan", "Already subscribed"); selesai(false); return }
        viewModelScope.launch {
            try {
                val (pod, eps) = Feed.ambilFeed(feed)
                langganan.add(pod)
                cacheEp[feed] = eps
                store.simpanLangganan(langganan); store.simpanCacheEpisode(cacheEp)
                prefetchCover()
                pesan = t("Berlangganan ${pod.judul}", "Subscribed to ${pod.judul}")
                selesai(true)
            } catch (e: Exception) {
                pesan = t("Gagal memuat feed: ${e.message}", "Failed to load feed: ${e.message}")
                selesai(false)
            }
        }
    }

    fun berhentiLangganan(pod: Podcast) {
        langganan.removeAll { it.feed == pod.feed }
        cacheEp.remove(pod.feed)
        store.simpanLangganan(langganan); store.simpanCacheEpisode(cacheEp)
        pesan = t("Berhenti berlangganan ${pod.judul}", "Unsubscribed from ${pod.judul}")
    }

    fun aturAutoUnduh(pod: Podcast, nilai: Boolean) {
        val idx = langganan.indexOfFirst { it.feed == pod.feed }
        if (idx >= 0) { langganan[idx] = langganan[idx].copy(autoUnduh = nilai); store.simpanLangganan(langganan) }
    }

    // ---- putar ----
    fun putar(ep: Episode, daftarAntrean: List<Episode>) {
        val c = controller ?: run { pesan = t("Pemutar belum siap", "Player not ready yet"); return }
        simpanProgresKini()
        antrean = daftarAntrean.ifEmpty { listOf(ep) }
        episodeKini = ep
        val items = antrean.map { itemUntuk(it) }
        val idx = antrean.indexOfFirst { it.id == ep.id }.coerceAtLeast(0)
        val mulai = progres[ep.id] ?: 0L
        c.setMediaItems(items, idx, mulai)
        c.setPlaybackSpeed(kecepatan)
        c.prepare()
        c.play()
    }

    private fun itemUntuk(ep: Episode): MediaItem {
        val lokal = unduhan[ep.id]?.let { File(store.dirUnduhan, it) }?.takeIf { it.exists() }
        val uri = if (lokal != null) Uri.fromFile(lokal) else Uri.parse(ep.url)
        return MediaItem.Builder()
            .setMediaId(ep.id)
            .setUri(uri)
            .setMediaMetadata(
                MediaMetadata.Builder()
                    .setTitle(ep.judul)
                    .setArtist(ep.podcast)
                    .setAlbumTitle(ep.podcast)
                    .setArtworkUri(ep.cover.takeIf { it.startsWith("http") }?.let { Uri.parse(it) })
                    .build()
            )
            .build()
    }

    fun toggleMain() {
        val c = controller ?: return
        if (c.isPlaying) { c.pause(); simpanProgresKini() } else c.play()
    }
    fun lompat(deltaMs: Long) {
        val c = controller ?: return
        c.seekTo((c.currentPosition + deltaMs).coerceAtLeast(0))
    }
    fun seekKe(ms: Long) { controller?.seekTo(ms.coerceAtLeast(0)) }
    fun berikut() {
        val c = controller ?: return
        if (c.hasNextMediaItem()) c.seekToNextMediaItem() else pesan = t("Sudah di episode terakhir antrean", "Already at the last episode in the queue")
    }
    fun sebelum() {
        val c = controller ?: return
        when {
            c.currentPosition > 3000 -> c.seekTo(0)
            c.hasPreviousMediaItem() -> c.seekToPreviousMediaItem()
            else -> pesan = t("Sudah di episode paling atas antrean", "Already at the first episode in the queue")
        }
    }
    val adaBerikut: Boolean get() = controller?.hasNextMediaItem() == true

    fun aturKecepatan(v: Float) {
        kecepatan = v; store.kecepatan = v
        controller?.setPlaybackSpeed(v)
    }

    fun aturTimerTidur(menit: Int) {
        timerTidurMenit = menit
        timerJob?.cancel()
        if (menit > 0) {
            timerJob = viewModelScope.launch {
                delay(menit * 60_000L)
                controller?.pause(); simpanProgresKini()
                timerTidurMenit = 0
            }
            pesan = t("Timer tidur $menit menit", "Sleep timer $menit minutes")
        }
    }

    fun tandaiSelesai(ep: Episode, nilai: Boolean) {
        if (nilai) { if (ep.id !in selesai) selesai.add(ep.id); progres.remove(ep.id) }
        else selesai.remove(ep.id)
        store.simpanSelesai(selesai.toSet()); store.simpanProgres(progres)
    }

    // ---- unduh ----
    fun unduhEpisode(ep: Episode) {
        if (unduhan.containsKey(ep.id) || unduhProgres.containsKey(ep.id)) return
        unduhProgres[ep.id] = 0f
        viewModelScope.launch {
            try {
                val tujuan = store.fileUnduhan(ep)
                withContext(Dispatchers.IO) {
                    var u = ep.url
                    var conn: HttpURLConnection? = null
                    repeat(5) {
                        conn = (URL(u).openConnection() as HttpURLConnection).apply {
                            connectTimeout = 15000; readTimeout = 60000
                            setRequestProperty("User-Agent", "RadioIbuku/2.0 (Android)")
                            instanceFollowRedirects = false
                        }
                        val kode = conn!!.responseCode
                        if (kode in 300..399) {
                            u = URL(URL(u), conn!!.getHeaderField("Location")).toString()
                            conn!!.disconnect(); return@repeat
                        }
                        return@repeat
                    }
                    val c = conn ?: throw Exception("Koneksi gagal")
                    if (c.responseCode !in 200..299) throw Exception("HTTP ${c.responseCode}")
                    val total = c.contentLengthLong
                    val tmp = File(tujuan.parent, tujuan.name + ".part")
                    c.inputStream.use { input ->
                        tmp.outputStream().use { out ->
                            val buf = ByteArray(64 * 1024); var terbaca = 0L; var n: Int
                            while (input.read(buf).also { n = it } > 0) {
                                out.write(buf, 0, n); terbaca += n
                                if (total > 0) {
                                    val p = terbaca.toFloat() / total
                                    withContext(Dispatchers.Main) { unduhProgres[ep.id] = p }
                                }
                            }
                        }
                    }
                    if (!tmp.renameTo(tujuan)) { tmp.copyTo(tujuan, overwrite = true); tmp.delete() }
                }
                unduhan[ep.id] = tujuan.name
                store.simpanUnduhan(unduhan)
                pesan = t("Terunduh: ${ep.judul}", "Downloaded: ${ep.judul}")
            } catch (e: Exception) {
                pesan = t("Unduh gagal: ${e.message}", "Download failed: ${e.message}")
            } finally {
                unduhProgres.remove(ep.id)
            }
        }
    }

    fun hapusUnduhan(ep: Episode) {
        unduhan.remove(ep.id)?.let { File(store.dirUnduhan, it).delete() }
        store.simpanUnduhan(unduhan)
    }

    // ---- daftar putar ----
    fun buatDaftar(nama: String) {
        if (nama.isBlank()) return
        if (daftar.any { it.nama.equals(nama.trim(), ignoreCase = true) }) {
            pesan = t("Daftar ${nama.trim()} sudah ada", "Playlist ${nama.trim()} already exists"); return
        }
        daftar.add(DaftarPutar(nama.trim())); store.simpanDaftar(daftar)
    }
    fun hapusDaftar(d: DaftarPutar) { daftar.remove(d); store.simpanDaftar(daftar) }
    fun tambahKeDaftar(d: DaftarPutar, ep: Episode) {
        if (ep.id !in d.episodeIds) {
            d.episodeIds.add(ep.id)
            val idx = daftar.indexOf(d); if (idx >= 0) daftar[idx] = d.copy(episodeIds = d.episodeIds.toMutableList())
            store.simpanDaftar(daftar); pesan = t("Ditambah ke ${d.nama}", "Added to ${d.nama}")
        } else pesan = t("Sudah ada di ${d.nama}", "Already in ${d.nama}")
    }
    fun episodeById(id: String): Episode? = semuaEpisode().firstOrNull { it.id == id }

    fun aturBahasa(v: String) { bahasa = v; store.bahasa = v; Bahasa.inggris = v == "en" }
    fun aturTema(v: String) { tema = v; store.tema = v }
    fun aturPalet(v: Int) { palet = v; store.palet = v }

    override fun onCleared() {
        simpanProgresKini()
        controller?.release()
        super.onCleared()
    }
}
