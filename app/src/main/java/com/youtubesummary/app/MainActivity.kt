package com.youtubesummary.app

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.ArrayAdapter
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.ViewModelProvider
import com.youtubesummary.app.databinding.ActivityMainBinding

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private lateinit var viewModel: SummaryViewModel

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        viewModel = ViewModelProvider(this)[SummaryViewModel::class.java]

        setupLanguageSpinner()
        setupObservers()
        setupClickListeners()

        // Gérer l'intent de partage
        handleShareIntent(intent)
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        handleShareIntent(intent)
    }

    private fun setupLanguageSpinner() {
        val languages = listOf(
            "Français", "English", "Español", "Deutsch", "Italiano",
            "Português", "中文", "日本語", "한국어", "Русский", "العربية"
        )
        val adapter = ArrayAdapter(this, android.R.layout.simple_spinner_item, languages)
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        binding.languageSpinner.adapter = adapter
    }

    private fun setupObservers() {
        viewModel.isLoading.observe(this) { isLoading ->
            binding.progressBar.visibility = if (isLoading) View.VISIBLE else View.GONE
            binding.summarizeButton.isEnabled = !isLoading
            binding.statusText.visibility = if (isLoading) View.VISIBLE else View.GONE
        }

        viewModel.statusText.observe(this) { status ->
            binding.statusText.text = status
        }

        viewModel.summary.observe(this) { summary ->
            if (summary != null) {
                binding.summaryText.text = summary
                binding.summaryCard.visibility = View.VISIBLE
            } else {
                binding.summaryCard.visibility = View.GONE
            }
        }

        viewModel.errorMessage.observe(this) { error ->
            error?.let {
                Toast.makeText(this, it, Toast.LENGTH_LONG).show()
            }
        }
    }

    private fun setupClickListeners() {
        binding.summarizeButton.setOnClickListener {
            val url = binding.urlEditText.text.toString().trim()
            if (url.isNotEmpty()) {
                // Vérifier que c'est bien une URL YouTube valide
                if (isYouTubeUrl(url) || extractYouTubeUrl(url) != null) {
                    val selectedLanguage = binding.languageSpinner.selectedItem.toString()
                    viewModel.summarizeVideo(url, selectedLanguage)
                } else {
                    Toast.makeText(
                        this,
                        "Veuillez entrer une URL YouTube valide",
                        Toast.LENGTH_SHORT
                    ).show()
                }
            } else {
                Toast.makeText(this, getString(R.string.error_invalid_url), Toast.LENGTH_SHORT)
                    .show()
            }
        }

        binding.copyButton.setOnClickListener {
            val summary = binding.summaryText.text.toString()
            if (summary.isNotEmpty()) {
                val clipboard = getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                val clip = ClipData.newPlainText("Résumé YouTube", summary)
                clipboard.setPrimaryClip(clip)
                Toast.makeText(
                    this,
                    getString(R.string.copied_to_clipboard),
                    Toast.LENGTH_SHORT
                ).show()
            }
        }
    }

    private fun handleShareIntent(intent: Intent?) {
        when (intent?.action) {
            Intent.ACTION_SEND -> {
                if (intent.type == "text/plain") {
                    val sharedText = intent.getStringExtra(Intent.EXTRA_TEXT)
                    sharedText?.let { text ->
                        extractYouTubeUrl(text)?.let { url ->
                            binding.urlEditText.setText(url)
                        }
                    }
                }
            }
            Intent.ACTION_VIEW -> {
                intent.dataString?.let { url ->
                    if (isYouTubeUrl(url)) {
                        binding.urlEditText.setText(url)
                    }
                }
            }
        }
    }

    private fun extractYouTubeUrl(text: String): String? {
        val patterns = listOf(
            Regex("(?:https?://)?(?:www\\.)?youtube\\.com/watch\\?v=([a-zA-Z0-9_-]+)"),
            Regex("(?:https?://)?(?:www\\.)?youtu\\.be/([a-zA-Z0-9_-]+)"),
            Regex("(?:https?://)?(?:www\\.)?youtube\\.com/embed/([a-zA-Z0-9_-]+)")
        )

        for (pattern in patterns) {
            val match = pattern.find(text)
            if (match != null) {
                val videoId = match.groupValues[1]
                return "https://www.youtube.com/watch?v=$videoId"
            }
        }
        return null
    }

    private fun isYouTubeUrl(url: String): Boolean {
        val patterns = listOf(
            Regex("(?:https?://)?(?:www\\.)?youtube\\.com/watch\\?v=[a-zA-Z0-9_-]+"),
            Regex("(?:https?://)?(?:www\\.)?youtu\\.be/[a-zA-Z0-9_-]+"),
            Regex("(?:https?://)?(?:www\\.)?youtube\\.com/embed/[a-zA-Z0-9_-]+"),
            Regex("(?:https?://)?(?:www\\.)?youtube\\.com/shorts/[a-zA-Z0-9_-]+")
        )
        return patterns.any { it.matches(url) || it.find(url) != null }
    }
}

