package com.bignerdranch.android.criminalintent_taztdinova

import android.Manifest
import android.app.Activity
import android.content.Intent
import android.content.pm.PackageManager
import android.content.pm.ResolveInfo
import android.net.Uri
import android.os.Bundle
import android.provider.ContactsContract
import android.text.Editable
import android.text.TextWatcher
import android.text.format.DateFormat
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.AdapterView
import android.widget.ArrayAdapter
import android.widget.Button
import android.widget.CheckBox
import android.widget.EditText
import android.widget.Spinner
import android.widget.Toast
import androidx.core.content.ContextCompat
import androidx.fragment.app.Fragment

private const val REQUEST_CONTACT = 1
private const val REQUEST_READ_CONTACTS = 2
private const val DATE_FORMAT = "EEE, MMM, dd"

class CrimeFragment : Fragment() {

    private lateinit var preferences: CrimePreferences
    private lateinit var crime: Crime

    private lateinit var titleField: EditText
    private lateinit var dateButton: Button
    private lateinit var solvedCheckBox: CheckBox
    private lateinit var categorySpinner: Spinner
    private lateinit var suspectButton: Button
    private lateinit var callButton: Button
    private lateinit var reportButton: Button
    private lateinit var listButton: Button
    private lateinit var titleWatcher: TextWatcher

    private val categoryList = arrayOf(
        "Административные (А-Д)",
        "Гражданские (Е-П)",
        "Уголовные (Р-Я)"
    )

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        preferences = CrimePreferences(requireContext())
        crime = Crime(category = categoryList[0])
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        val view = inflater.inflate(R.layout.fragment_crime, container, false)

        titleField = view.findViewById(R.id.crime_title)
        dateButton = view.findViewById(R.id.crime_date)
        solvedCheckBox = view.findViewById(R.id.crime_solved)
        categorySpinner = view.findViewById(R.id.category_spinner)
        suspectButton = view.findViewById(R.id.crime_suspect)
        callButton = view.findViewById(R.id.crime_call_suspect)
        reportButton = view.findViewById(R.id.crime_report)
        listButton = view.findViewById(R.id.crime_open_list)

        val spinnerAdapter = ArrayAdapter(
            requireContext(),
            android.R.layout.simple_spinner_item,
            categoryList
        )
        spinnerAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        categorySpinner.adapter = spinnerAdapter

        val idx = categoryList.indexOf(crime.category)
        if (idx >= 0) {
            categorySpinner.setSelection(idx)
        }

        dateButton.apply {
            text = crime.date.toString()
            isEnabled = false
        }

        titleField.setText(crime.title)
        solvedCheckBox.isChecked = crime.isSolved
        updateUI()

        return view
    }

    override fun onStart() {
        super.onStart()

        titleWatcher = object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                crime.title = s.toString()
            }
            override fun afterTextChanged(s: Editable?) {}
        }
        titleField.addTextChangedListener(titleWatcher)

        solvedCheckBox.setOnCheckedChangeListener { _, isChecked ->
            crime.isSolved = isChecked
        }

        categorySpinner.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(parent: AdapterView<*>?, view: View?, position: Int, id: Long) {
                crime.category = categoryList[position]
            }

            override fun onNothingSelected(parent: AdapterView<*>?) {}
        }

        val pickContactIntent = Intent(Intent.ACTION_PICK, ContactsContract.Contacts.CONTENT_URI)
        suspectButton.setOnClickListener {
            val granted = ContextCompat.checkSelfPermission(
                requireContext(),
                Manifest.permission.READ_CONTACTS
            ) == PackageManager.PERMISSION_GRANTED

            if (granted) {
                startActivityForResult(pickContactIntent, REQUEST_CONTACT)
            } else {
                requestPermissions(
                    arrayOf(Manifest.permission.READ_CONTACTS),
                    REQUEST_READ_CONTACTS
                )
            }
        }

        val packageManager: PackageManager = requireActivity().packageManager
        val resolvedActivity: ResolveInfo? = packageManager.resolveActivity(
            pickContactIntent,
            PackageManager.MATCH_DEFAULT_ONLY
        )
        if (resolvedActivity == null) {
            suspectButton.isEnabled = false
        }

        callButton.setOnClickListener {
            if (crime.suspect.isBlank()) {
                showMessage(getString(R.string.msg_pick_suspect))
                return@setOnClickListener
            }
            val pos = categorySpinner.selectedItemPosition
            if (!checkCategoryLetter(crime.suspect, pos)) {
                showLetterError(pos)
                return@setOnClickListener
            }
            if (crime.phone.isBlank()) {
                showMessage(getString(R.string.msg_no_phone))
                return@setOnClickListener
            }
            val dialIntent = Intent(Intent.ACTION_DIAL, Uri.parse("tel:${crime.phone}"))
            startActivity(dialIntent)
        }

        reportButton.setOnClickListener {
            val pos = categorySpinner.selectedItemPosition
            if (crime.suspect.isNotBlank() && !checkCategoryLetter(crime.suspect, pos)) {
                showLetterError(pos)
                return@setOnClickListener
            }
            Intent(Intent.ACTION_SEND).apply {
                type = "text/plain"
                putExtra(Intent.EXTRA_TEXT, getCrimeReport())
                putExtra(Intent.EXTRA_SUBJECT, getString(R.string.crime_report_subject))
            }.also { intent ->
                val chooserIntent = Intent.createChooser(intent, getString(R.string.send_report))
                startActivity(chooserIntent)
            }
        }

        listButton.setOnClickListener {
            if (crime.title.isBlank() && crime.suspect.isBlank()) {
                val intent = Intent(requireContext(), CrimeListActivity::class.java)
                startActivity(intent)
                return@setOnClickListener
            }
            if (crime.title.isBlank()) {
                showMessage(getString(R.string.msg_enter_title))
                return@setOnClickListener
            }
            if (crime.suspect.isBlank()) {
                showMessage(getString(R.string.msg_pick_suspect))
                return@setOnClickListener
            }
            val pos = categorySpinner.selectedItemPosition
            if (!checkCategoryLetter(crime.suspect, pos)) {
                showLetterError(pos)
                return@setOnClickListener
            }
            crime.category = categoryList[pos]
            preferences.saveRecord(crime)
            val intent = Intent(requireContext(), CrimeListActivity::class.java)
            intent.putExtra(CrimeListActivity.KEY_SELECTED_ID, crime.id.toString())
            startActivity(intent)
        }
    }

    override fun onStop() {
        super.onStop()
        titleField.removeTextChangedListener(titleWatcher)
    }

    @Deprecated("Deprecated in Java")
    override fun onRequestPermissionsResult(
        requestCode: Int,
        permissions: Array<out String>,
        grantResults: IntArray
    ) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)
        if (requestCode == REQUEST_READ_CONTACTS) {
            if (grantResults.isEmpty() || grantResults[0] != PackageManager.PERMISSION_GRANTED) {
                showMessage(getString(R.string.msg_permission_needed))
            }
            val pickContactIntent = Intent(Intent.ACTION_PICK, ContactsContract.Contacts.CONTENT_URI)
            startActivityForResult(pickContactIntent, REQUEST_CONTACT)
        }
    }

    @Deprecated("Deprecated in Java")
    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        if (resultCode != Activity.RESULT_OK) {
            return
        }
        if (requestCode == REQUEST_CONTACT && data != null) {
            val contactUri: Uri = data.data ?: return
            val queryFields = arrayOf(
                ContactsContract.Contacts._ID,
                ContactsContract.Contacts.DISPLAY_NAME
            )
            var contactId = ""
            var suspectName = ""
            val cursor = requireActivity().contentResolver.query(
                contactUri,
                queryFields,
                null,
                null,
                null
            )
            cursor?.use {
                if (it.count == 0) {
                    return
                }
                it.moveToFirst()
                contactId = it.getString(0)
                suspectName = it.getString(1)
            }

            val pos = categorySpinner.selectedItemPosition
            if (!checkCategoryLetter(suspectName, pos)) {
                showLetterError(pos)
                return
            }

            crime.suspect = suspectName
            crime.phone = readPhoneNumber(contactId)
            crime.category = categoryList[pos]
            preferences.saveRecord(crime)
            updateUI()
        }
    }

    private fun readPhoneNumber(contactId: String): String {
        val granted = ContextCompat.checkSelfPermission(
            requireContext(),
            Manifest.permission.READ_CONTACTS
        ) == PackageManager.PERMISSION_GRANTED

        if (!granted || contactId.isBlank()) {
            return ""
        }

        val phoneCursor = requireActivity().contentResolver.query(
            ContactsContract.CommonDataKinds.Phone.CONTENT_URI,
            arrayOf(ContactsContract.CommonDataKinds.Phone.NUMBER),
            "${ContactsContract.CommonDataKinds.Phone.CONTACT_ID} = ?",
            arrayOf(contactId),
            null
        )
        phoneCursor?.use {
            if (it.moveToFirst()) {
                return it.getString(0) ?: ""
            }
        }
        return ""
    }

    private fun updateUI() {
        if (crime.suspect.isNotEmpty()) {
            suspectButton.text = crime.suspect
        } else {
            suspectButton.text = getString(R.string.crime_suspect_text)
        }
    }

    private fun checkCategoryLetter(name: String, index: Int): Boolean {
        val ch = name.trim().firstOrNull()?.uppercaseChar() ?: return false
        return when (index) {
            0 -> ch in 'А'..'Д' || ch in 'A'..'E'
            1 -> ch in 'Е'..'П' || ch in 'F'..'P'
            2 -> ch in 'Р'..'Я' || ch in 'Q'..'Z'
            else -> false
        }
    }

    private fun lettersRange(index: Int): String {
        return when (index) {
            0 -> "А-Д"
            1 -> "Е-П"
            2 -> "Р-Я"
            else -> ""
        }
    }

    private fun showLetterError(index: Int) {
        val text = getString(
            R.string.msg_letter_mismatch,
            categoryList[index],
            lettersRange(index)
        )
        Toast.makeText(requireContext(), text, Toast.LENGTH_LONG).show()
    }

    private fun showMessage(text: String) {
        Toast.makeText(requireContext(), text, Toast.LENGTH_SHORT).show()
    }

    private fun getCrimeReport(): String {
        val solvedString = if (crime.isSolved) {
            getString(R.string.crime_report_solved)
        } else {
            getString(R.string.crime_report_unsolved)
        }

        val dateString = DateFormat.format(DATE_FORMAT, crime.date).toString()
        val suspect = if (crime.suspect.isBlank()) {
            getString(R.string.crime_report_no_suspect)
        } else {
            getString(R.string.crime_report_suspect, crime.suspect)
        }

        return getString(
            R.string.crime_report,
            crime.title,
            dateString,
            solvedString,
            suspect,
            crime.category
        )
    }
}
