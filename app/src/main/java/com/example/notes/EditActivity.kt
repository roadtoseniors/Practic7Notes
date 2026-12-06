package com.example.notes

import android.content.ActivityNotFoundException
import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.core.widget.doAfterTextChanged
import com.example.notes.databinding.ActivityEditBinding

class EditActivity : AppCompatActivity() {

    private lateinit var binding: ActivityEditBinding
    private var noteId = 0L
    private var createdAt = 0L

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityEditBinding.inflate(layoutInflater)
        setContentView(binding.root)

        noteId = intent.getLongExtra(EXTRA_ID, 0)
        createdAt = intent.getLongExtra(EXTRA_CREATED, 0)
        if (noteId == 0L) {
            // новая заметка
            noteId = System.currentTimeMillis()
            createdAt = noteId
            binding.deleteButton.visibility = View.GONE
        }

        // TextWatcher №2: счётчик символов, при превышении лимита кнопка «Сохранить» блокируется
        binding.textInput.doAfterTextChanged { text ->
            val length = text?.length ?: 0
            binding.counter.text = getString(R.string.counter, length, LIMIT)
            val color = if (length > LIMIT) R.color.counter_over else R.color.counter_ok
            binding.counter.setTextColor(ContextCompat.getColor(this, color))
            binding.saveButton.isEnabled = length <= LIMIT
        }

        // при повороте текст восстановится сам (у полей есть id)
        if (savedInstanceState == null) {
            binding.titleInput.setText(intent.getStringExtra(EXTRA_TITLE))
            binding.textInput.setText(intent.getStringExtra(EXTRA_TEXT))
            binding.pinnedCheck.isChecked = intent.getBooleanExtra(EXTRA_PINNED, false)
        }

        binding.saveButton.setOnClickListener {
            val title = binding.titleInput.text.toString().trim()
            if (title.isEmpty()) {
                binding.titleLayout.error = getString(R.string.error_empty_title)
                return@setOnClickListener
            }
            binding.titleLayout.error = null

            val data = Intent()
            data.putExtra(EXTRA_ID, noteId)
            data.putExtra(EXTRA_TITLE, title)
            data.putExtra(EXTRA_TEXT, binding.textInput.text.toString().trim())
            data.putExtra(EXTRA_PINNED, binding.pinnedCheck.isChecked)
            data.putExtra(EXTRA_CREATED, createdAt)
            setResult(RESULT_OK, data)
            finish()
        }

        binding.deleteButton.setOnClickListener {
            val data = Intent()
            data.putExtra(EXTRA_ID, noteId)
            data.putExtra(EXTRA_DELETE, true)
            setResult(RESULT_OK, data)
            finish()
        }

        // неявный Intent ACTION_SEND
        binding.shareButton.setOnClickListener {
            val text = binding.textInput.text.toString().trim()
            if (text.isEmpty()) {
                Toast.makeText(this, R.string.error_empty_text, Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }
            val send = Intent(Intent.ACTION_SEND)
            send.type = "text/plain"
            send.putExtra(Intent.EXTRA_TEXT, text)
            try {
                startActivity(Intent.createChooser(send, getString(R.string.share)))
            } catch (e: ActivityNotFoundException) {
                Toast.makeText(this, R.string.error_no_app, Toast.LENGTH_SHORT).show()
            }
        }
    }

    companion object {
        const val LIMIT = 500
        const val EXTRA_ID = "extra_id"
        const val EXTRA_TITLE = "extra_title"
        const val EXTRA_TEXT = "extra_text"
        const val EXTRA_PINNED = "extra_pinned"
        const val EXTRA_CREATED = "extra_created"
        const val EXTRA_DELETE = "extra_delete"
    }
}
