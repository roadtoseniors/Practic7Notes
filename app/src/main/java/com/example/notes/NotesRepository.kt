package com.example.notes

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject
import java.io.File

// Хранение: два файла во внутренней памяти (notes.json и settings.json)
class NotesRepository(context: Context) {

    private val notesFile = File(context.filesDir, "notes.json")
    private val settingsFile = File(context.filesDir, "settings.json")

    fun loadNotes(): List<Note> {
        return try {
            val arr = JSONArray(notesFile.readText())
            List(arr.length()) { i ->
                val o = arr.getJSONObject(i)
                Note(
                    o.getLong("id"),
                    o.getString("title"),
                    o.getString("text"),
                    o.getBoolean("pinned"),
                    o.getLong("created")
                )
            }
        } catch (e: Exception) {
            emptyList() // файла ещё нет или он пустой
        }
    }

    fun saveNotes(list: List<Note>) {
        val arr = JSONArray()
        for (n in list) {
            arr.put(
                JSONObject()
                    .put("id", n.id)
                    .put("title", n.title)
                    .put("text", n.text)
                    .put("pinned", n.pinned)
                    .put("created", n.createdAt)
            )
        }
        notesFile.writeText(arr.toString())
    }

    fun loadSettings(): AppSettings {
        return try {
            val o = JSONObject(settingsFile.readText())
            AppSettings(o.getBoolean("dark"), o.getBoolean("sortByTitle"))
        } catch (e: Exception) {
            AppSettings(false, false)
        }
    }

    fun saveSettings(s: AppSettings) {
        settingsFile.writeText(
            JSONObject().put("dark", s.dark).put("sortByTitle", s.sortByTitle).toString()
        )
    }
}
