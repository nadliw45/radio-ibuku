package id.web.ibuku.radio

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue

/** Bahasa tampilan aplikasi: Indonesia (bawaan) atau English.
 *  Konten podcast (judul, deskripsi, nama rak) tidak diterjemahkan. */
object Bahasa {
    var inggris by mutableStateOf(false)
}

/** Pilih teks sesuai bahasa aktif. Membaca state Compose,
 *  jadi seluruh UI langsung berubah saat bahasa diganti. */
fun t(id: String, en: String): String = if (Bahasa.inggris) en else id
