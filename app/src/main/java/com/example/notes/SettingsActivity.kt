package com.example.notes

import android.os.Bundle
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.app.AppCompatDelegate
import com.example.notes.databinding.ActivitySettingsBinding

class SettingsActivity : AppCompatActivity() {

    private lateinit var binding: ActivitySettingsBinding
    private val viewModel: SettingsViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivitySettingsBinding.inflate(layoutInflater)
        setContentView(binding.root)

        if (savedInstanceState == null) {
            binding.darkSwitch.isChecked = intent.getBooleanExtra(EXTRA_DARK, false)
            binding.sortSwitch.isChecked = intent.getBooleanExtra(EXTRA_SORT, false)
        }

        binding.darkSwitch.setOnCheckedChangeListener { _, checked ->
            viewModel.save(checked, binding.sortSwitch.isChecked)
            AppCompatDelegate.setDefaultNightMode(
                if (checked) AppCompatDelegate.MODE_NIGHT_YES else AppCompatDelegate.MODE_NIGHT_NO
            )
        }

        binding.sortSwitch.setOnCheckedChangeListener { _, checked ->
            viewModel.save(binding.darkSwitch.isChecked, checked)
        }
    }

    companion object {
        const val EXTRA_DARK = "extra_dark"
        const val EXTRA_SORT = "extra_sort"
    }
}
