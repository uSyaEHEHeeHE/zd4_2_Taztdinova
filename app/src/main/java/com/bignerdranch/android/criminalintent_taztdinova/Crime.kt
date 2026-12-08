package com.bignerdranch.android.criminalintent_taztdinova

import java.util.Date
import java.util.UUID

data class Crime(
    val id: UUID = UUID.randomUUID(),
    var title: String = "",
    var date: Date = Date(),
    var isSolved: Boolean = false,
    var suspect: String = "",
    var phone: String = "",
    var category: String = ""
)
