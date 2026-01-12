package com.example.smartdailyplanner.activities

import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.example.smartdailyplanner.R
import com.example.smartdailyplanner.databinding.ActivitySettingsBinding
import com.example.smartdailyplanner.utils.ThemeManager

class SettingsActivity : AppCompatActivity() {

    private lateinit var binding: ActivitySettingsBinding
    private lateinit var themeManager: ThemeManager

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivitySettingsBinding.inflate(layoutInflater)
        setContentView(binding.root)

        title = getString(R.string.settings)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)

        themeManager = ThemeManager.getInstance(this)

        loadCurrentTheme()
        setupThemeListeners()
        applyCurrentTheme()
    }

    private fun loadCurrentTheme() {
        val currentTheme = themeManager.getCurrentTheme()

        when(currentTheme) {
            ThemeManager.Theme.DEFAULT -> binding.radioDefault.isChecked = true
            ThemeManager.Theme.BLUE -> binding.radioBlue.isChecked = true
            ThemeManager.Theme.GREEN -> binding.radioGreen.isChecked = true
            ThemeManager.Theme.PURPLE -> binding.radioPurple.isChecked = true
            ThemeManager.Theme.ORANGE -> binding.radioOrange.isChecked = true
            ThemeManager.Theme.PINK -> binding.radioPink.isChecked = true
            ThemeManager.Theme.TEAL -> binding.radioTeal.isChecked = true
            ThemeManager.Theme.DARK -> binding.radioDark.isChecked = true
        }
    }

    private fun setupThemeListeners() {
        binding.radioGroupTheme.setOnCheckedChangeListener { _, checkedId ->
            val theme = when(checkedId) {
                R.id.radioDefault -> ThemeManager.Theme.DEFAULT
                R.id.radioBlue -> ThemeManager.Theme.BLUE
                R.id.radioGreen -> ThemeManager.Theme.GREEN
                R.id.radioPurple -> ThemeManager.Theme.PURPLE
                R.id.radioOrange -> ThemeManager.Theme.ORANGE
                R.id.radioPink -> ThemeManager.Theme.PINK
                R.id.radioTeal -> ThemeManager.Theme.TEAL
                R.id.radioDark -> ThemeManager.Theme.DARK
                else -> ThemeManager.Theme.DEFAULT
            }

            saveAndApplyTheme(theme)
        }
    }

    private fun saveAndApplyTheme(theme: ThemeManager.Theme) {
        themeManager.saveTheme(theme)
        applyCurrentTheme()

        // Show confirmation
        Toast.makeText(
            this,
            getString(R.string.theme_applied),
            Toast.LENGTH_SHORT
        ).show()
    }

    private fun applyCurrentTheme() {
        val themeColor = themeManager.getThemeColor(this)

        // Apply to background
        binding.root.setBackgroundColor(themeColor)

        // Apply to preview card
        binding.cardPreview.setCardBackgroundColor(themeColor)
    }

    override fun onSupportNavigateUp(): Boolean {
        finish()
        return true
    }
}