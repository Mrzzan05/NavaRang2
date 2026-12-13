package com.mahsan.navarang.ui.util

/** Converts Latin digits in the receiver to Persian digits (۰۱۲۳۴۵۶۷۸۹). */
fun Int.toFa(): String = toString().map { ch ->
    if (ch in '0'..'9') ('۰' + (ch - '0')) else ch
}.joinToString("")
