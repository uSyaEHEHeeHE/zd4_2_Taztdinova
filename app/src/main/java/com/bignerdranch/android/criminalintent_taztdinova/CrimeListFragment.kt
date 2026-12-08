package com.bignerdranch.android.criminalintent_taztdinova

import android.content.Intent
import android.os.Bundle
import android.text.format.DateFormat
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ArrayAdapter
import android.widget.Button
import android.widget.ListView
import android.widget.TextView
import androidx.fragment.app.Fragment
import java.util.UUID

private const val LIST_DATE_FORMAT = "EEE, MMM, dd"

class CrimeListFragment : Fragment() {

    private lateinit var preferences: CrimePreferences
    private var savedCrimes: List<Crime> = emptyList()

    private lateinit var detailsView: TextView
    private lateinit var listView: ListView
    private lateinit var addButton: Button

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        preferences = CrimePreferences(requireContext())
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        val view = inflater.inflate(R.layout.fragment_crime_list, container, false)
        detailsView = view.findViewById(R.id.user_details_view)
        listView = view.findViewById(R.id.crimes_list_view)
        addButton = view.findViewById(R.id.add_record_btn)

        listView.setOnItemClickListener { _, _, position, _ ->
            if (position in savedCrimes.indices) {
                renderSelectedCrime(savedCrimes[position])
            }
        }

        addButton.setOnClickListener {
            val intent = Intent(requireContext(), MainActivity::class.java)
            intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_NEW_TASK)
            startActivity(intent)
            requireActivity().finish()
        }

        return view
    }

    override fun onResume() {
        super.onResume()
        refreshList()
    }

    private fun refreshList() {
        savedCrimes = preferences.loadAll()
        val rows = savedCrimes.map { item ->
            val dateText = DateFormat.format(LIST_DATE_FORMAT, item.date).toString()
            "${item.suspect} - ${item.title}\n${item.category} ($dateText)"
        }
        listView.adapter = ArrayAdapter(
            requireContext(),
            android.R.layout.simple_list_item_1,
            rows
        )

        val rawId = requireActivity().intent.getStringExtra(CrimeListActivity.KEY_SELECTED_ID)
        val selected = if (rawId != null) {
            preferences.findById(UUID.fromString(rawId))
        } else {
            null
        }

        if (selected != null) {
            renderSelectedCrime(selected)
        } else if (savedCrimes.isNotEmpty()) {
            renderSelectedCrime(savedCrimes.last())
        } else {
            detailsView.text = "Записей пока нет"
        }
    }

    private fun renderSelectedCrime(crime: Crime) {
        val dateText = DateFormat.format(LIST_DATE_FORMAT, crime.date).toString()
        val solved = if (crime.isSolved) {
            getString(R.string.crime_report_solved)
        } else {
            getString(R.string.crime_report_unsolved)
        }
        val phoneText = if (crime.phone.isNotBlank()) {
            crime.phone
        } else {
            "не указан"
        }

        detailsView.text =
            "Контакт: ${crime.suspect}\n" +
            "Телефон: $phoneText\n" +
            "Название: ${crime.title}\n" +
            "Категория: ${crime.category}\n" +
            "Дата: $dateText\n" +
            "Статус: $solved"
    }
}
