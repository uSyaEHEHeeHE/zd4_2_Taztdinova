package com.bignerdranch.android.criminalintent_taztdinova

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject
import java.util.Date
import java.util.UUID

private const val PREFS_FILE = "taztdinova_crimes"
private const val KEY_LIST = "crimes_json"

class CrimePreferences(context: Context) {

    private val sharedPrefs = context.getSharedPreferences(PREFS_FILE, Context.MODE_PRIVATE)

    fun loadAll(): MutableList<Crime> {
        val items = mutableListOf<Crime>()
        val text = sharedPrefs.getString(KEY_LIST, null) ?: return items
        val jsonArray = JSONArray(text)
        for (index in 0 until jsonArray.length()) {
            val row = jsonArray.getJSONObject(index)
            items.add(
                Crime(
                    id = UUID.fromString(row.getString("id")),
                    title = row.optString("title", ""),
                    date = Date(row.optLong("date", System.currentTimeMillis())),
                    isSolved = row.optBoolean("solved", false),
                    suspect = row.optString("suspect", ""),
                    phone = row.optString("phone", ""),
                    category = row.optString("category", "")
                )
            )
        }
        return items
    }

    fun findById(id: UUID): Crime? {
        for (record in loadAll()) {
            if (record.id == id) {
                return record
            }
        }
        return null
    }

    fun saveRecord(crime: Crime) {
        val records = loadAll()
        var replaced = false
        for (i in records.indices) {
            if (records[i].id == crime.id) {
                records[i] = crime
                replaced = true
                break
            }
        }
        if (!replaced) {
            records.add(crime)
        }

        val jsonArray = JSONArray()
        for (record in records) {
            val row = JSONObject()
            row.put("id", record.id.toString())
            row.put("title", record.title)
            row.put("date", record.date.time)
            row.put("solved", record.isSolved)
            row.put("suspect", record.suspect)
            row.put("phone", record.phone)
            row.put("category", record.category)
            jsonArray.put(row)
        }
        sharedPrefs.edit().putString(KEY_LIST, jsonArray.toString()).apply()
    }
}
