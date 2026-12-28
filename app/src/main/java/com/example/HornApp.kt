package com.example

import android.app.Application
import com.example.course.GrammarBank
import com.google.firebase.FirebaseApp
import com.google.firebase.appcheck.FirebaseAppCheck

class HornApp : Application() {
    override fun onCreate() {
        super.onCreate()
        GrammarBank.shared = GrammarBank(assets.open("grammar/forms.tsv").bufferedReader().use { it.readText() })
        // Firebase is optional: without google-services.json the course still works in full.
        if (FirebaseApp.getApps(this).isNotEmpty()) FirebaseAppCheck.getInstance().installAppCheckProviderFactory(appCheckFactory())
    }
}
