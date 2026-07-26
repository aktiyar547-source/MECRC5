package com.middleeastcontainer.data.storage

import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

/**
 * Reproduces the legacy on-disk folder structure, but relative to app-scoped
 * storage (L11). Layout: OCRimages/YYYY/MM/yyyy-MM-dd/<container>/
 * Filename: "<container> <yyyy-MM-dd> [HH-mm-ss].jpg"
 */
object FolderPathBuilder {

    fun relativeContainerDir(container: String, now: Calendar = Calendar.getInstance()): String {
        val year = fmt("yyyy", now)
        val month = fmt("MM", now)
        val date = fmt("yyyy-MM-dd", now)
        return "$year/$month/$date/$container"
    }

    fun captureFileName(container: String, now: Calendar = Calendar.getInstance()): String {
        val date = fmt("yyyy-MM-dd", now)
        val time = fmt("HH-mm-ss", now)
        return "$container $date [$time].jpg"
    }

    private fun fmt(pattern: String, cal: Calendar): String =
        SimpleDateFormat(pattern, Locale.US).format(cal.time)
}
