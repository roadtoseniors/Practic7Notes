package com.example.notes

data class Note(
    val id: Long,
    val title: String,
    val text: String,
    val pinned: Boolean,
    val createdAt: Long
)

data class AppSettings(val dark: Boolean, val sortByTitle: Boolean)
