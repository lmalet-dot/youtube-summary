package com.youtubesummary.app

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.launch

class SummaryViewModel : ViewModel() {

    private val repository = SummaryRepository()

    private val _isLoading = MutableLiveData<Boolean>(false)
    val isLoading: LiveData<Boolean> = _isLoading

    private val _statusText = MutableLiveData<String>()
    val statusText: LiveData<String> = _statusText

    private val _summary = MutableLiveData<String?>()
    val summary: LiveData<String?> = _summary

    private val _errorMessage = MutableLiveData<String?>()
    val errorMessage: LiveData<String?> = _errorMessage

    fun summarizeVideo(url: String, language: String) {
        viewModelScope.launch {
            try {
                _isLoading.value = true
                _errorMessage.value = null
                _summary.value = null

                // Extraire l'ID de la vidéo
                val videoId = extractVideoId(url)
                if (videoId == null) {
                    _errorMessage.value = "URL YouTube invalide. Veuillez vérifier le lien."
                    _isLoading.value = false
                    return@launch
                }

                // Extraire la transcription
                _statusText.value = "Extraction de la transcription..."
                val transcript = repository.getYouTubeTranscript(videoId)
                if (transcript == null || transcript.isEmpty()) {
                    _errorMessage.value = "Aucune transcription disponible pour cette vidéo. " +
                            "Assurez-vous que la vidéo a des sous-titres activés. " +
                            "ID vidéo: $videoId"
                    _isLoading.value = false
                    return@launch
                }
                
                _statusText.value = "Transcription extraite (${transcript.length} caractères)"

                // Générer le résumé avec ChatGPT
                _statusText.value = "Génération du résumé en $language..."
                val summaryText = repository.generateSummary(transcript, language)
                if (summaryText != null && summaryText.isNotEmpty()) {
                    _summary.value = summaryText
                } else {
                    _errorMessage.value = "Erreur lors de la génération du résumé. " +
                            "Vérifiez votre connexion Internet et votre clé API OpenAI si configurée."
                }

            } catch (e: Exception) {
                val errorMsg = when {
                    e.message?.contains("timeout", ignoreCase = true) == true -> 
                        "Délai d'attente dépassé. Vérifiez votre connexion Internet."
                    e.message?.contains("network", ignoreCase = true) == true -> 
                        "Erreur réseau. Vérifiez votre connexion Internet."
                    e.message?.contains("API", ignoreCase = true) == true -> 
                        "Erreur API: ${e.message}"
                    else -> "Une erreur est survenue: ${e.message ?: "Erreur inconnue"}"
                }
                _errorMessage.value = errorMsg
            } finally {
                _isLoading.value = false
                _statusText.value = ""
            }
        }
    }

    private fun extractVideoId(url: String): String? {
        val patterns = listOf(
            Regex("(?:youtube\\.com/watch\\?v=|youtu\\.be/|youtube\\.com/embed/)([a-zA-Z0-9_-]+)"),
            Regex("v=([a-zA-Z0-9_-]+)"),
            Regex("youtu\\.be/([a-zA-Z0-9_-]+)"),
            Regex("youtube\\.com/watch\\?v=([a-zA-Z0-9_-]+)")
        )

        for (pattern in patterns) {
            val match = pattern.find(url)
            if (match != null) {
                val videoId = match.groupValues[1]
                // Nettoyer l'ID (enlever les paramètres comme ?si=...)
                return videoId.split("?")[0].split("&")[0]
            }
        }
        return null
    }
}

