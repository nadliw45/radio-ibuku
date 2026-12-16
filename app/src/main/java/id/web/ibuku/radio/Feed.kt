package id.web.ibuku.radio

import android.util.Xml
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject
import org.xmlpull.v1.XmlPullParser
import java.io.StringReader
import java.net.HttpURLConnection
import java.net.URL
import java.net.URLEncoder
import java.text.SimpleDateFormat
import java.util.Locale

object Feed {
    private fun unduhTeks(url: String): String {
        var u = url
        repeat(5) {
            val conn = (URL(u).openConnection() as HttpURLConnection).apply {
                connectTimeout = 15000; readTimeout = 30000
                setRequestProperty("User-Agent", "RadioIbuku/2.0 (Android)")
                instanceFollowRedirects = false
            }
            val kode = conn.responseCode
            if (kode in 300..399) {
                val loc = conn.getHeaderField("Location") ?: throw Exception("Redirect tanpa tujuan")
                u = URL(URL(u), loc).toString(); conn.disconnect(); return@repeat
            }
            if (kode !in 200..299) throw Exception("HTTP $kode")
            return conn.inputStream.bufferedReader(Charsets.UTF_8).use { it.readText() }
        }
        throw Exception("Terlalu banyak redirect")
    }

    suspend fun ambilFeed(feedUrl: String): Pair<Podcast, List<Episode>> =
        withContext(Dispatchers.IO) { parseFeed(unduhTeks(feedUrl), feedUrl) }

    fun parseFeed(xml: String, feedUrl: String): Pair<Podcast, List<Episode>> {
        val parser = Xml.newPullParser()
        parser.setFeature(XmlPullParser.FEATURE_PROCESS_NAMESPACES, false)
        parser.setInput(StringReader(xml))
        val pod = Podcast(feed = feedUrl)
        val eps = mutableListOf<Episode>()
        var diItem = false
        var tag = ""
        var judul = ""; var desk = ""; var guid = ""; var link = ""
        var encUrl = ""; var encUkuran = 0L; var durasi = ""; var pub = ""; var epCover = ""
        var event = parser.eventType
        while (event != XmlPullParser.END_DOCUMENT) {
            when (event) {
                XmlPullParser.START_TAG -> {
                    tag = parser.name ?: ""
                    when (tag) {
                        "item" -> { diItem = true; judul = ""; desk = ""; guid = ""; link = ""
                            encUrl = ""; encUkuran = 0; durasi = ""; pub = ""; epCover = "" }
                        "enclosure" -> if (diItem) {
                            encUrl = parser.getAttributeValue(null, "url") ?: ""
                            encUkuran = parser.getAttributeValue(null, "length")?.toLongOrNull() ?: 0
                        }
                        "itunes:image", "image" -> {
                            val href = parser.getAttributeValue(null, "href") ?: ""
                            if (href.isNotEmpty()) { if (diItem) epCover = href else if (pod.cover.isEmpty()) pod.cover = href }
                        }
                        "media:thumbnail", "media:content" -> {
                            val href = parser.getAttributeValue(null, "url") ?: ""
                            if (href.isNotEmpty() && pod.cover.isEmpty() && !diItem) pod.cover = href
                        }
                    }
                }
                XmlPullParser.TEXT -> {
                    val teks = parser.text?.trim().orEmpty()
                    if (teks.isNotEmpty()) {
                        if (diItem) when (tag) {
                            "title" -> judul = teks
                            "description", "itunes:summary", "content:encoded" -> if (desk.isEmpty() || tag == "description") desk = teks
                            "guid" -> guid = teks
                            "link" -> link = teks
                            "pubDate" -> pub = teks
                            "itunes:duration" -> durasi = teks
                        } else when (tag) {
                            "title" -> if (pod.judul == "Podcast") pod.judul = teks
                            "itunes:author", "managingEditor" -> if (pod.penulis.isEmpty()) pod.penulis = teks
                            "description", "itunes:summary" -> if (pod.deskripsi.isEmpty()) pod.deskripsi = teks
                            "url" -> if (pod.cover.isEmpty() && teks.startsWith("http")) pod.cover = teks
                        }
                    }
                }
                XmlPullParser.END_TAG -> {
                    if (parser.name == "item" && diItem) {
                        diItem = false
                        if (encUrl.isNotEmpty()) {
                            eps.add(Episode(
                                id = guid.ifEmpty { encUrl },
                                judul = judul.ifEmpty { "Episode" },
                                podcast = pod.judul, feed = feedUrl, url = encUrl,
                                cover = epCover.ifEmpty { pod.cover },
                                deskripsi = bersihHtml(desk),
                                tanggalMs = parseTanggal(pub),
                                durasiDetik = parseDurasi(durasi),
                                ukuran = encUkuran,
                            ))
                        }
                    }
                    tag = ""
                }
            }
            event = parser.next()
        }
        pod.deskripsi = bersihHtml(pod.deskripsi)
        // episode mewarisi cover podcast bila belum ada
        // guid dobel dalam satu feed bikin kunci LazyColumn bentrok -> crash
        val hasil = eps.map { if (it.cover.isEmpty()) it.copy(cover = pod.cover) else it }
            .distinctBy { it.id }
        return pod to hasil
    }

    private fun bersihHtml(s: String): String = s
        .replace(Regex("(?i)<br\\s*/?>"), "\n")
        .replace(Regex("(?i)</p>"), "\n\n")
        .replace(Regex("<[^>]+>"), "")
        .replace("&amp;", "&").replace("&lt;", "<").replace("&gt;", ">")
        .replace("&quot;", "\"").replace("&#39;", "'").replace("&nbsp;", " ")
        .replace(Regex("[ \\t]+"), " ").trim()

    private fun parseDurasi(s: String): Long {
        val t = s.trim(); if (t.isEmpty()) return 0
        if (!t.contains(":")) return t.toLongOrNull() ?: 0
        var total = 0L
        for (p in t.split(":")) total = total * 60 + (p.trim().toLongOrNull() ?: 0)
        return total
    }

    private fun parseTanggal(s: String): Long {
        val pola = listOf(
            "EEE, dd MMM yyyy HH:mm:ss Z", "EEE, dd MMM yyyy HH:mm:ss zzz",
            "yyyy-MM-dd'T'HH:mm:ssZ", "yyyy-MM-dd'T'HH:mm:ss.SSSZ",
        )
        for (p in pola) try {
            return SimpleDateFormat(p, Locale.US).parse(s.trim())?.time ?: 0
        } catch (_: Exception) { }
        return 0
    }

    data class HasilCari(val judul: String, val penulis: String, val cover: String, val feed: String)

    suspend fun cariApple(q: String): List<HasilCari> = withContext(Dispatchers.IO) {
        val url = "https://itunes.apple.com/search?media=podcast&entity=podcast&limit=30&term=" +
            URLEncoder.encode(q.trim(), "UTF-8")
        val obj = JSONObject(unduhTeks(url))
        val arr = obj.optJSONArray("results") ?: return@withContext emptyList()
        // Apple sering mengembalikan feedUrl yang sama untuk beberapa
        // collection (musim/edisi) — kunci LazyColumn bentrok dan
        // aplikasi force close. Buang dobelnya, entri rusak dilewati.
        buildList {
            for (i in 0 until arr.length()) {
                val o = arr.optJSONObject(i) ?: continue
                val feed = o.optString("feedUrl").trim()
                val judul = o.optString("collectionName").trim()
                if (feed.isEmpty() || judul.isEmpty()) continue
                add(HasilCari(
                    judul = judul,
                    penulis = o.optString("artistName"),
                    cover = o.optString("artworkUrl600").ifEmpty { o.optString("artworkUrl100") },
                    feed = feed,
                ))
            }
        }.distinctBy { it.feed }
    }
}
