package com.example.android.core.util

import java.io.File

object FileUtils {
    fun getFileSizeMb(file: File): Double {
        return file.length().toDouble() / (1024 * 1024)
    }
}
