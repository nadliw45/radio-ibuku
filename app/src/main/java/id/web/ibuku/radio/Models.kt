package id.web.ibuku.radio

import org.json.JSONArray
import org.json.JSONObject
import java.security.MessageDigest

const val FEED_BAWAAN = "https://radio.ibuku.web.id/feed.xml"
const val COVER_BAWAAN = "https://radio.ibuku.web.id/cover-redaksi-membaca-buku.jpg"

data class Podcast(
    val feed: String,
    var judul: String = "Podcast",
    var penulis: String = "",
    var cover: String = "",
    var deskripsi: String = "",
    var autoUnduh: Boolean = false,
) {
    fun toJson() = JSONObject().apply {
        put("feed", feed); put("judul", judul); put("penulis", penulis)
        put("cover", cover); put("deskripsi", deskripsi); put("auto", autoUnduh)
    }
    companion object {
        fun fromJson(o: JSONObject) = Podcast(
            feed = o.optString("feed"),
            judul = o.optString("judul", "Podcast"),
            penulis = o.optString("penulis"),
            cover = o.optString("cover"),
            deskripsi = o.optString("deskripsi"),
            autoUnduh = o.optBoolean("auto"),
        )
    }
}

data class Episode(
    val id: String,
    val judul: String,
    val podcast: String,
    val feed: String,
    val url: String,
    val cover: String,
    val deskripsi: String,
    val tanggalMs: Long,
    val durasiDetik: Long,
    val ukuran: Long,
) {
    fun toJson() = JSONObject().apply {
        put("id", id); put("judul", judul); put("podcast", podcast); put("feed", feed)
        put("url", url); put("cover", cover); put("deskripsi", deskripsi)
        put("tanggal", tanggalMs); put("durasi", durasiDetik); put("ukuran", ukuran)
    }
    companion object {
        fun fromJson(o: JSONObject) = Episode(
            id = o.optString("id"), judul = o.optString("judul", "Episode"),
            podcast = o.optString("podcast"), feed = o.optString("feed"),
            url = o.optString("url"), cover = o.optString("cover"),
            deskripsi = o.optString("deskripsi"), tanggalMs = o.optLong("tanggal"),
            durasiDetik = o.optLong("durasi"), ukuran = o.optLong("ukuran"),
        )
    }
}

data class DaftarPutar(val nama: String, val episodeIds: MutableList<String> = mutableListOf()) {
    fun toJson() = JSONObject().apply {
        put("nama", nama); put("ids", JSONArray(episodeIds))
    }
    companion object {
        fun fromJson(o: JSONObject): DaftarPutar {
            val arr = o.optJSONArray("ids") ?: JSONArray()
            return DaftarPutar(o.optString("nama", "Daftar"),
                MutableList(arr.length()) { arr.optString(it) })
        }
    }
}

fun hashId(s: String): String =
    MessageDigest.getInstance("SHA-256").digest(s.toByteArray())
        .joinToString("") { "%02x".format(it) }.take(24)

fun formatDurasi(detik: Long): String {
    if (detik <= 0) return ""
    val j = detik / 3600; val m = (detik % 3600) / 60; val d = detik % 60
    return if (j > 0) "%d:%02d:%02d".format(j, m, d) else "%d:%02d".format(m, d)
}

fun formatMenit(detik: Long): String = when {
    detik <= 0 -> ""
    detik < 3600 -> "${(detik + 59) / 60} " + t("mnt", "min")
    else -> "${detik / 3600} " + t("jam", "h") + " ${(detik % 3600) / 60} " + t("mnt", "min")
}

fun formatUkuran(byte: Long): String = when {
    byte <= 0 -> ""
    byte < 1024 * 1024 -> "${byte / 1024} KB"
    else -> "%.1f MB".format(byte / 1048576.0).let { if (Bahasa.inggris) it else it.replace('.', ',') }
}

private val BULAN = arrayOf("Jan","Feb","Mar","Apr","Mei","Jun","Jul","Agu","Sep","Okt","Nov","Des")
private val BULAN_EN = arrayOf("Jan","Feb","Mar","Apr","May","Jun","Jul","Aug","Sep","Oct","Nov","Dec")
fun formatTanggal(ms: Long): String {
    if (ms <= 0) return ""
    val c = java.util.Calendar.getInstance().apply { timeInMillis = ms }
    val bulan = if (Bahasa.inggris) BULAN_EN else BULAN
    return "${c.get(java.util.Calendar.DAY_OF_MONTH)} ${bulan[c.get(java.util.Calendar.MONTH)]} ${c.get(java.util.Calendar.YEAR)}"
}
