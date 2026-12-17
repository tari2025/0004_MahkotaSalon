
package com.example.mahkotasalon.utils

import android.util.Patterns
import java.text.SimpleDateFormat
import java.text.ParsePosition
import java.util.Locale
import java.util.TimeZone
import java.util.UUID

object Validasi {

    // =========================
    // VALIDASI UUID
    // =========================

    fun uuid(value: String): Boolean {

        if (value.isBlank()) return false

        return try {
            UUID.fromString(value)
                .toString()
                .equals(value, ignoreCase = true)
        } catch (e: IllegalArgumentException) {
            false
        }
    }

    // =========================
    // VALIDASI NAMA
    // =========================

    fun nama(value: String): Boolean {

        val input = value.trim()

        return input.isNotBlank() &&
                input.length <= 100 &&
                input.matches(
                    Regex("^[\\p{L}][\\p{L} .'-]*$")
                )
    }

    // =========================
    // VALIDASI EMAIL
    // =========================

    fun email(value: String): Boolean {

        val input = value.trim()

        return input.isNotBlank() &&
                input.length <= 100 &&
                Patterns.EMAIL_ADDRESS
                    .matcher(input)
                    .matches()
    }

    // =========================
    // VALIDASI USERNAME
    // =========================

    fun username(value: String): Boolean {

        val input = value.trim()

        return input.isNotBlank() &&
                input.length <= 50 &&
                input.matches(
                    Regex("^[a-zA-Z0-9_]+$")
                )
    }

    // =========================
    // VALIDASI PASSWORD
    // =========================

    fun password(value: String): Boolean {

        return value.isNotBlank() &&
                value.length >= 6 &&
                value.toByteArray(Charsets.UTF_8).size <= 72
    }

    // =========================
    // VALIDASI NOMOR TELEPON
    // =========================

    fun noTelepon(value: String): Boolean {

        val input = value.trim()

        return input.isBlank() ||
                input.matches(
                    Regex("^\\+?[0-9]{8,15}$")
                )
    }

    // =========================
    // VALIDASI HARGA
    // =========================

    fun harga(value: Double): Boolean {

        return value.isFinite() &&
                value >= 0.0
    }

    // =========================
    // VALIDASI DURASI
    // =========================

    fun durasi(value: Int): Boolean {

        return value > 0
    }

    // =========================
    // VALIDASI KUOTA
    // =========================

    fun kuota(value: Int): Boolean {

        return value >= 0
    }

    // =========================
    // VALIDASI TANGGAL
    // =========================

    fun tanggal(value: String): Boolean {

        val input = value.trim()

        if (input.isBlank()) {
            return false
        }

        if (!input.matches(
                Regex("^[0-9]{4}-[0-9]{2}-[0-9]{2}$")
            )
        ) {
            return false
        }

        val format = SimpleDateFormat(
            "yyyy-MM-dd",
            Locale.US
        )

        format.isLenient = false

        format.timeZone =
            TimeZone.getTimeZone("Asia/Jakarta")

        val posisi = ParsePosition(0)

        val hasil = format.parse(input, posisi)

        return hasil != null &&
                posisi.index == input.length
    }

    // =========================
    // VALIDASI JAM
    // =========================

    fun jam(value: String): Boolean {

        val input = value.trim()

        return input.matches(
            Regex(
                "^([01][0-9]|2[0-3]):" +
                        "[0-5][0-9](:[0-5][0-9])?$"
            )
        )
    }

    // =========================
    // NORMALISASI TANGGAL API
    // =========================

    private fun normalisasiTanggal(value: String): String {

        val input = value.trim()

        // PostgreSQL DATE dapat dikirim sebagai:
        // 2026-12-15
        //
        // Timestamp dapat dikirim sebagai:
        // 2026-12-15T00:00:00.000Z

        return if (
            input.length > 10 &&
            (input[10] == 'T' || input[10] == ' ')
        ) {
            input.substring(0, 10)
        } else {
            input
        }
    }

    // =========================
    // KONVERSI TANGGAL DAN JAM
    // =========================

    fun waktuMillis(
        tanggal: String,
        jam: String
    ): Long? {

        val tanggalBersih =
            normalisasiTanggal(tanggal)

        val jamBersih = jam.trim()

        if (!this.tanggal(tanggalBersih)) {
            return null
        }

        if (!this.jam(jamBersih)) {
            return null
        }

        // Jika format HH:mm,
        // tambahkan detik menjadi HH:mm:ss.

        val jamLengkap =
            if (jamBersih.length == 5) {
                "$jamBersih:00"
            } else {
                jamBersih
            }

        val input =
            "$tanggalBersih $jamLengkap"

        val format = SimpleDateFormat(
            "yyyy-MM-dd HH:mm:ss",
            Locale.US
        )

        format.isLenient = false

        format.timeZone =
            TimeZone.getTimeZone("Asia/Jakarta")

        val posisi = ParsePosition(0)

        val hasil = format.parse(input, posisi)

        if (
            hasil == null ||
            posisi.index != input.length
        ) {
            return null
        }

        return hasil.time
    }

    // =========================
    // VALIDASI JADWAL BELUM LEWAT
    // =========================

    fun jadwalBelumLewat(
        tanggal: String,
        jam: String
    ): Boolean {

        val waktuJadwal =
            waktuMillis(tanggal, jam)
                ?: return false

        return waktuJadwal >
                System.currentTimeMillis()
    }

    // =========================
    // VALIDASI RENTANG JAM
    // =========================

    fun rentangJamValid(
        tanggal: String,
        mulai: String,
        selesai: String
    ): Boolean {

        val waktuMulai =
            waktuMillis(tanggal, mulai)
                ?: return false

        val waktuSelesai =
            waktuMillis(tanggal, selesai)
                ?: return false

        return waktuSelesai > waktuMulai
    }

    // =========================
    // VALIDASI KODE PEMESANAN
    // =========================

    fun kodePemesanan(value: String): Boolean {

        val input = value.trim()

        return input.isNotBlank() &&
                input.length <= 20 &&
                input.matches(
                    Regex("^[a-zA-Z0-9-]+$")
                ) &&
                input.any {
                    it.isLetterOrDigit()
                }
    }

    // =========================
    // VALIDASI STATUS PEMESANAN
    // =========================

    fun statusPemesanan(value: String): Boolean {

        val daftarStatus = listOf(
            "Menunggu",
            "Dikonfirmasi",
            "Selesai",
            "Dibatalkan"
        )

        return daftarStatus.any {
            it.equals(
                value.trim(),
                ignoreCase = true
            )
        }
    }
}
