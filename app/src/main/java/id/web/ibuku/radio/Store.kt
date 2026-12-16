package id.web.ibuku.radio

import android.content.Context
import android.content.SharedPreferences
import org.json.JSONArray
import org.json.JSONObject
import java.io.File

/** Penyimpanan lokal sederhana: JSON di SharedPreferences + file unduhan. */
class Store(context: Context) {
    private val prefs: SharedPreferences =
        context.getSharedPreferences("radio-ibuku", Context.MODE_PRIVATE)
    val dirUnduhan: File = File(context.filesDir, "unduhan").apply { mkdirs() }

    // ---- langganan ----
    fun muatLangganan(): MutableList<Podcast> {
        val raw = prefs.getString("langganan", null)
        if (raw == null) {
            return mutableListOf(Podcast(
                feed = FEED_BAWAAN, judul = "Redaksi Membaca", penulis = "Redaksi",
                cover = COVER_BAWAAN,
                deskripsi = "Review buku dari koleksi iBuku, dibacakan oleh Redaksi. Setiap episode membahas satu buku, novel, nonfiksi, dan karya penting lain yang bisa dibaca gratis di ibuku.web.id. Dinarasikan dengan suara AI.",
            ))
        }
        val arr = JSONArray(raw)
        return MutableList(arr.length()) { Podcast.fromJson(arr.getJSONObject(it)) }
    }
    fun simpanLangganan(list: List<Podcast>) {
        prefs.edit().putString("langganan", JSONArray(list.map { it.toJson() }).toString()).apply()
    }

    // ---- cache episode per feed ----
    fun muatCacheEpisode(): MutableMap<String, List<Episode>> {
        val raw = prefs.getString("cache-ep", null) ?: return mutableMapOf()
        val obj = JSONObject(raw); val out = mutableMapOf<String, List<Episode>>()
        for (k in obj.keys()) {
            val arr = obj.getJSONArray(k)
            out[k] = List(arr.length()) { Episode.fromJson(arr.getJSONObject(it)) }
        }
        return out
    }
    fun simpanCacheEpisode(map: Map<String, List<Episode>>) {
        val obj = JSONObject()
        for ((k, v) in map) obj.put(k, JSONArray(v.map { it.toJson() }))
        prefs.edit().putString("cache-ep", obj.toString()).apply()
    }

    // ---- progres & sudah didengar ----
    fun muatProgres(): MutableMap<String, Long> {
        val raw = prefs.getString("progres", null) ?: return mutableMapOf()
        val obj = JSONObject(raw); val out = mutableMapOf<String, Long>()
        for (k in obj.keys()) out[k] = obj.optLong(k)
        return out
    }
    fun simpanProgres(map: Map<String, Long>) {
        val obj = JSONObject(); for ((k, v) in map) obj.put(k, v)
        prefs.edit().putString("progres", obj.toString()).apply()
    }
    fun muatSelesai(): MutableSet<String> =
        (prefs.getStringSet("selesai", emptySet()) ?: emptySet()).toMutableSet()
    fun simpanSelesai(set: Set<String>) {
        prefs.edit().putStringSet("selesai", set).apply()
    }

    // ---- unduhan: id episode -> nama file ----
    fun muatUnduhan(): MutableMap<String, String> {
        val raw = prefs.getString("unduhan", null) ?: return mutableMapOf()
        val obj = JSONObject(raw); val out = mutableMapOf<String, String>()
        for (k in obj.keys()) {
            val nama = obj.optString(k)
            if (File(dirUnduhan, nama).exists()) out[k] = nama
        }
        return out
    }
    fun simpanUnduhan(map: Map<String, String>) {
        val obj = JSONObject(); for ((k, v) in map) obj.put(k, v)
        prefs.edit().putString("unduhan", obj.toString()).apply()
    }
    fun fileUnduhan(ep: Episode) = File(dirUnduhan, hashId(ep.id) + ".mp3")

    // ---- daftar putar ----
    fun muatDaftar(): MutableList<DaftarPutar> {
        val raw = prefs.getString("daftar", null) ?: return mutableListOf()
        val arr = JSONArray(raw)
        return MutableList(arr.length()) { DaftarPutar.fromJson(arr.getJSONObject(it)) }
    }
    fun simpanDaftar(list: List<DaftarPutar>) {
        prefs.edit().putString("daftar", JSONArray(list.map { it.toJson() }).toString()).apply()
    }

    // ---- pengaturan ----
    var tema: String
        get() = prefs.getString("tema", "sistem") ?: "sistem"
        set(v) = prefs.edit().putString("tema", v).apply()
    var bahasa: String
        get() = prefs.getString("bahasa", "id") ?: "id"
        set(v) = prefs.edit().putString("bahasa", v).apply()
    var palet: Int
        get() = prefs.getInt("palet", 0)
        set(v) = prefs.edit().putInt("palet", v).apply()
    var kecepatan: Float
        get() = prefs.getFloat("kecepatan", 1f)
        set(v) = prefs.edit().putFloat("kecepatan", v).apply()
    var terakhirFeed: String
        get() = prefs.getString("terakhir-feed", "") ?: ""
        set(v) = prefs.edit().putString("terakhir-feed", v).apply()
}
