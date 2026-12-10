package com.Wuxxiba5.Tumraf.core.ui

import kotlin.math.roundToInt

fun formatCount(value: Int): String {
    val digits = value.toString()
    if (digits.length <= 3) return digits
    val builder = StringBuilder()
    var written = 0
    for (index in digits.length - 1 downTo 0) {
        builder.append(digits[index])
        written += 1
        if (written % 3 == 0 && index > 0) builder.append(',')
    }
    return builder.reverse().toString()
}

fun formatMultiplier(multiplier: Float): String {
    val whole = multiplier.roundToInt()
    return if (multiplier == whole.toFloat()) whole.toString() else multiplier.toString()
}
