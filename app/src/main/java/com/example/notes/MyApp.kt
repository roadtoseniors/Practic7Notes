package com.example.notes

import android.app.Application
import android.os.Handler
import android.os.Looper
import androidx.appcompat.app.AppCompatDelegate
import kotlin.concurrent.thread

class MyApp : Application() {
    override fun onCreate() {
        super.onCreate()
        // читаем сохранённую тему не в главном потоке
        thread {
            val dark = NotesRepository(this).loadSettings().dark
            Handler(Looper.getMainLooper()).post {
                AppCompatDelegate.setDefaultNightMode(
                    if (dark) AppCompatDelegate.MODE_NIGHT_YES else AppCompatDelegate.MODE_NIGHT_NO
                )
            }
        }
    }
}
