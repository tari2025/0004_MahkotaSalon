package com.example.mahkotasalon.utils

import java.text.SimpleDateFormat
import java.text.NumberFormat
import java.util.Locale

fun formatTanggal(tanggal: String): String {
    return try {
        val input = SimpleDateFormat(
            "yyyy-MM-dd",
            Locale.US
        )

        val output = SimpleDateFormat(
            "dd MMMM yyyy",
            Locale("id", "ID")
        )

        val date = input.parse(tanggal.take(10))

        if (date != null) {
            output.format(date)
        } else {
            tanggal
        }

    } catch (e: Exception) {
        tanggal
    }
}

fun formatJam(jam: String): String {
    return jam.take(5)
}

fun formatRupiah(harga: Number): String {
    val format = NumberFormat.getCurrencyInstance(
        Locale("id", "ID")
    )

    format.maximumFractionDigits = 0

    return format.format(harga)
}