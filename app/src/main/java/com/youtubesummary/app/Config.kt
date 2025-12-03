package com.youtubesummary.app

object Config {
    // Remplacez cette valeur par votre clé API OpenAI
    // Pour plus de sécurité, vous pouvez utiliser BuildConfig ou un fichier de configuration local
    const val OPENAI_API_KEY = "YOUR_OPENAI_API_KEY_HERE"
    
    // Vérifier si la clé API est configurée
    fun isApiKeyConfigured(): Boolean {
        return OPENAI_API_KEY.isNotEmpty() && OPENAI_API_KEY != "YOUR_OPENAI_API_KEY_HERE"
    }
}

