package com.bignerdranch.android.criminalintent_taztdinova

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity

class CrimeListActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_crime_list)
    }

    companion object {
        const val KEY_SELECTED_ID = "selected_crime_id"
    }
}
