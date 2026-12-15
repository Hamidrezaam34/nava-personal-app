package com.nava.app.util

import java.text.NumberFormat
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

fun formatDateTime(ts: Long): String {
    val sdf = SimpleDateFormat("yyyy/MM/dd  HH:mm", Locale.getDefault())
    return sdf.format(Date(ts))
}

fun formatDate(ts: Long): String {
    val sdf = SimpleDateFormat("yyyy/MM/dd", Locale.getDefault())
    return sdf.format(Date(ts))
}

fun formatAmount(amount: Long): String {
    val nf = NumberFormat.getInstance(Locale("fa", "IR"))
    return nf.format(amount)
}

fun tomans(amount: Long): String = "${formatAmount(amount)} تومان"
