package com.example.notes

import android.content.Intent
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.view.View
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.core.widget.doAfterTextChanged
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.notes.databinding.ActivityMainBinding

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private val viewModel: NotesViewModel by viewModels()
    private val adapter = NotesAdapter { note -> openEditor(note) }

    private val handler = Handler(Looper.getMainLooper())
    private var searchRunnable: Runnable? = null

    // результат из редактора (Activity Result API)
    private val editLauncher = registerForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { result ->
        val data = result.data
        if (result.resultCode == RESULT_OK && data != null) {
            val id = data.getLongExtra(EditActivity.EXTRA_ID, 0)
            if (data.getBooleanExtra(EditActivity.EXTRA_DELETE, false)) {
                viewModel.delete(id)
            } else {
                viewModel.save(
                    Note(
                        id,
                        data.getStringExtra(EditActivity.EXTRA_TITLE) ?: "",
                        data.getStringExtra(EditActivity.EXTRA_TEXT) ?: "",
                        data.getBooleanExtra(EditActivity.EXTRA_PINNED, false),
                        data.getLongExtra(EditActivity.EXTRA_CREATED, 0)
                    )
                )
            }
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.recycler.layoutManager = LinearLayoutManager(this)
        binding.recycler.adapter = adapter

        viewModel.notes.observe(this) { showNotes() }

        // TextWatcher №1: поиск по заголовку с задержкой 400 мс
        binding.searchInput.doAfterTextChanged { text ->
            searchRunnable?.let { handler.removeCallbacks(it) }
            val r = Runnable {
                viewModel.query = text?.toString().orEmpty().trim()
                showNotes()
            }
            searchRunnable = r
            handler.postDelayed(r, 400)
        }

        binding.addButton.setOnClickListener { openEditor(null) }

        binding.settingsButton.setOnClickListener {
            val intent = Intent(this, SettingsActivity::class.java)
            intent.putExtra(SettingsActivity.EXTRA_DARK, viewModel.settings.dark)
            intent.putExtra(SettingsActivity.EXTRA_SORT, viewModel.settings.sortByTitle)
            startActivity(intent)
        }
    }

    override fun onResume() {
        super.onResume()
        viewModel.reloadSettings()
    }

    override fun onDestroy() {
        super.onDestroy()
        searchRunnable?.let { handler.removeCallbacks(it) }
    }

    private fun showNotes() {
        val all = viewModel.notes.value ?: emptyList()
        val q = viewModel.query
        val list = if (q.isEmpty()) all else all.filter { it.title.contains(q, ignoreCase = true) }
        adapter.submit(list)
        binding.emptyText.visibility = if (list.isEmpty()) View.VISIBLE else View.GONE
    }

    // явный Intent с id заметки
    private fun openEditor(note: Note?) {
        val intent = Intent(this, EditActivity::class.java)
        if (note != null) {
            intent.putExtra(EditActivity.EXTRA_ID, note.id)
            intent.putExtra(EditActivity.EXTRA_TITLE, note.title)
            intent.putExtra(EditActivity.EXTRA_TEXT, note.text)
            intent.putExtra(EditActivity.EXTRA_PINNED, note.pinned)
            intent.putExtra(EditActivity.EXTRA_CREATED, note.createdAt)
        }
        editLauncher.launch(intent)
    }
}
