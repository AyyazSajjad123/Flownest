package com.flownest.app.core.util

import java.time.LocalDate

object DateUtils {
    @JvmStatic
    fun todayString(): String = LocalDate.now().toString()
}
