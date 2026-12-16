package id.web.ibuku.radio

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.PathBuilder
import androidx.compose.ui.graphics.vector.path
import androidx.compose.ui.unit.dp
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

/** Ikon vektor buatan sendiri (pengganti material-icons-extended yang raksasa). */
object Ikon {
    private fun vektor(nama: String, gambar: PathBuilder.() -> Unit): ImageVector =
        ImageVector.Builder(nama, 24.dp, 24.dp, 24f, 24f)
            .apply { path(fill = SolidColor(Color.Black)) { gambar() } }
            .build()

    private fun PathBuilder.kotak(x: Float, y: Float, w: Float, h: Float) {
        moveTo(x, y); lineTo(x + w, y); lineTo(x + w, y + h); lineTo(x, y + h); close()
    }
    private fun PathBuilder.segitiga(x1: Float, y1: Float, x2: Float, y2: Float, x3: Float, y3: Float) {
        moveTo(x1, y1); lineTo(x2, y2); lineTo(x3, y3); close()
    }
    private fun PathBuilder.lingkaran(cx: Float, cy: Float, r: Float) {
        moveTo(cx - r, cy)
        arcTo(r, r, 0f, true, true, cx + r, cy)
        arcTo(r, r, 0f, true, true, cx - r, cy)
        close()
    }

    val Add = vektor("Add") { kotak(11f, 5f, 2f, 14f); kotak(5f, 11f, 14f, 2f) }
    val ArrowBack = vektor("ArrowBack") {
        segitiga(11f, 5f, 4f, 12f, 11f, 19f); kotak(10f, 11f, 10f, 2f)
    }
    val ArrowForward = vektor("ArrowForward") {
        segitiga(13f, 5f, 20f, 12f, 13f, 19f); kotak(4f, 11f, 10f, 2f)
    }
    val Bedtime = vektor("Bedtime") {
        // Bulan sabit: busur luar lingkaran besar, busur dalam lingkaran
        // yang digeser ke kanan. Digambar sebagai poligon titik-titik busur
        // supaya bentuk sabitnya presisi (arcTo lama hasilnya kait kecil).
        fun titik(cx: Float, cy: Float, r: Float, derajat: Double): Pair<Float, Float> {
            val rad = derajat * PI / 180.0
            return (cx + r * cos(rad)).toFloat() to (cy + r * sin(rad)).toFloat()
        }
        // Busur luar: dari ujung atas (-60°) memutar lewat kiri ke ujung bawah.
        var d = -60.0
        while (d >= -300.0) {
            val (x, y) = titik(12f, 12f, 9.5f, d)
            if (d == -60.0) moveTo(x, y) else lineTo(x, y)
            d -= 4.0
        }
        // Busur dalam: dari ujung bawah kembali lewat kiri ke ujung atas.
        d = 81.4
        while (d <= 278.6) {
            val (x, y) = titik(15.5f, 12f, 8.32f, d)
            lineTo(x, y)
            d += 4.0
        }
        close()
    }
    val Check = vektor("Check") {
        moveTo(9.5f, 16.2f); lineTo(4.8f, 11.5f); lineTo(3.4f, 12.9f)
        lineTo(9.5f, 19f); lineTo(21f, 7.5f); lineTo(19.6f, 6.1f); close()
    }
    val CheckCircle = vektor("CheckCircle") {
        lingkaran(12f, 12f, 9f)
        // centang dipotong kasar dengan segitiga latar tidak bisa; pakai centang tebal di atas
    }
    val ChevronRight = vektor("ChevronRight") {
        moveTo(9f, 5f); lineTo(16f, 12f); lineTo(9f, 19f); lineTo(7.5f, 17.5f)
        lineTo(13f, 12f); lineTo(7.5f, 6.5f); close()
    }
    val Delete = vektor("Delete") {
        kotak(9f, 3f, 6f, 2f); kotak(4f, 6f, 16f, 2f)
        moveTo(6f, 9f); lineTo(7f, 21f); lineTo(17f, 21f); lineTo(18f, 9f); close()
    }
    val Download = vektor("Download") {
        kotak(11f, 3f, 2f, 10f); segitiga(6.5f, 11f, 17.5f, 11f, 12f, 17f)
        kotak(5f, 19f, 14f, 2f)
    }
    val Forward30 = vektor("Forward30") {
        segitiga(4f, 6f, 4f, 18f, 13f, 12f); segitiga(12f, 6f, 12f, 18f, 21f, 12f)
    }
    val GraphicEq = vektor("GraphicEq") {
        // gelombang suara 5 batang ala logo Radio iBuku
        kotak(2.5f, 9f, 2.6f, 6f); kotak(6.7f, 5.5f, 2.6f, 13f)
        kotak(10.9f, 3f, 2.6f, 18f); kotak(15.1f, 6.5f, 2.6f, 11f)
        kotak(19.3f, 9.5f, 2.6f, 5f)
    }
    val Home = vektor("Home") {
        segitiga(12f, 3f, 3f, 11f, 21f, 11f); kotak(5.5f, 10f, 13f, 10f)
    }
    val LibraryBooks = vektor("LibraryBooks") {
        kotak(4f, 4f, 4f, 16f); kotak(10f, 4f, 4f, 16f)
        moveTo(16.5f, 4.8f); lineTo(20.3f, 5.8f); lineTo(17f, 20.6f); lineTo(13.2f, 19.6f); close()
    }
    val MoreHoriz = vektor("MoreHoriz") {
        lingkaran(5f, 12f, 2f); lingkaran(12f, 12f, 2f); lingkaran(19f, 12f, 2f)
    }
    val Pause = vektor("Pause") { kotak(6.5f, 5f, 3.8f, 14f); kotak(13.7f, 5f, 3.8f, 14f) }
    val PlayArrow = vektor("PlayArrow") { segitiga(7f, 4.5f, 7f, 19.5f, 19.5f, 12f) }
    val Refresh = vektor("Refresh") {
        moveTo(12f, 5f)
        arcTo(7f, 7f, 0f, true, true, 5f, 12f)
        lineTo(7.2f, 12f)
        arcTo(4.8f, 4.8f, 0f, true, false, 12f, 7.2f)
        close()
        segitiga(12f, 2f, 16.5f, 6.5f, 11f, 7.5f)
        moveTo(12f, 19f)
        arcTo(7f, 7f, 0f, true, true, 19f, 12f)
        lineTo(16.8f, 12f)
        arcTo(4.8f, 4.8f, 0f, true, false, 12f, 16.8f)
        close()
        segitiga(12f, 22f, 7.5f, 17.5f, 13f, 16.5f)
    }
    val Replay10 = vektor("Replay10") {
        segitiga(20f, 6f, 20f, 18f, 11f, 12f); segitiga(12f, 6f, 12f, 18f, 3f, 12f)
    }
    val RssFeed = vektor("RssFeed") {
        lingkaran(6f, 18f, 2.2f)
        moveTo(4f, 10f); arcTo(10f, 10f, 0f, false, true, 14f, 20f); lineTo(11f, 20f)
        arcTo(7f, 7f, 0f, false, false, 4f, 13f); close()
        moveTo(4f, 4f); arcTo(16f, 16f, 0f, false, true, 20f, 20f); lineTo(17f, 20f)
        arcTo(13f, 13f, 0f, false, false, 4f, 7f); close()
    }
    val Search = vektor("Search") {
        lingkaran(10.5f, 10.5f, 6.5f)
        moveTo(15f, 15f); lineTo(21f, 21f); lineTo(19.4f, 22.6f); lineTo(13.4f, 16.6f); close()
    }
    val Settings = vektor("Settings") {
        lingkaran(12f, 12f, 3.2f)
        // gerigi sederhana 8 kotak memutar
        kotak(11f, 2.5f, 2f, 4f); kotak(11f, 17.5f, 2f, 4f)
        kotak(2.5f, 11f, 4f, 2f); kotak(17.5f, 11f, 4f, 2f)
        segitiga(5f, 5f, 8.5f, 6.5f, 6.5f, 8.5f)
        segitiga(19f, 19f, 15.5f, 17.5f, 17.5f, 15.5f)
        segitiga(19f, 5f, 17.5f, 8.5f, 15.5f, 6.5f)
        segitiga(5f, 19f, 6.5f, 15.5f, 8.5f, 17.5f)
        // cincin
        moveTo(12f, 6f); arcTo(6f, 6f, 0f, true, true, 12f, 18f)
        arcTo(6f, 6f, 0f, true, true, 12f, 6f); close()
    }
    val SkipNext = vektor("SkipNext") {
        segitiga(5f, 5.5f, 5f, 18.5f, 15f, 12f); kotak(16f, 5.5f, 2.6f, 13f)
    }
    val SkipPrevious = vektor("SkipPrevious") {
        segitiga(19f, 5.5f, 19f, 18.5f, 9f, 12f); kotak(5.4f, 5.5f, 2.6f, 13f)
    }
    val PlaylistAdd = vektor("PlaylistAdd") {
        kotak(3f, 6f, 12f, 2f); kotak(3f, 11f, 12f, 2f); kotak(3f, 16f, 7f, 2f)
        kotak(17.2f, 13f, 2f, 8f); kotak(14.2f, 16f, 8f, 2f)
    }
    val QueueMusic = vektor("QueueMusic") {
        kotak(3f, 6f, 13f, 2f); kotak(3f, 11f, 13f, 2f); kotak(3f, 16f, 8f, 2f)
        segitiga(15f, 13f, 15f, 21f, 21.5f, 17f)
    }
}
