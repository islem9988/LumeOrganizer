package com.lume.organizer.data.model

import androidx.annotation.StringRes
import com.lume.organizer.R

enum class TimePeriod(@StringRes val labelRes: Int, val icon: String) {
    ALL(R.string.all, "\uD83D\uDCCB"),
    MORNING(R.string.time_morning, "\uD83C\uDF05"),
    AFTERNOON(R.string.time_afternoon, "\u2600\uFE0F"),
    EVENING(R.string.time_evening, "\uD83C\uDF06"),
    NIGHT(R.string.time_night, "\uD83C\uDF19")
}
