package com.example

import android.app.Application
import com.example.course.*
import com.example.data.repository.LanguageRepository
import com.google.firebase.FirebaseApp
import com.google.firebase.appcheck.FirebaseAppCheck

class HornApp : Application() {
    override fun onCreate() {
        super.onCreate()
        fun text(name: String) = assets.open(name).bufferedReader().use { it.readText() }
        GrammarBank.shared = GrammarBank(text("grammar/forms.tsv"))
        SoundBank.shared = SoundBank(text("sounds/pairs.tsv"))
        NounBank.shared = NounBank(text("grammar/somali_nouns.tsv"))
        Fidel.loadDoubling(text("pronunciation/amharic.tsv"))
        LanguageRepository(this).let { Fidel.showDoubling = it.showDoubling; Spelling.tigrinyaPha = it.tigrinyaPha }
        // Firebase is optional: without google-services.json the course still works in full.
        if (FirebaseApp.getApps(this).isNotEmpty()) FirebaseAppCheck.getInstance().installAppCheckProviderFactory(appCheckFactory())
    }
}
