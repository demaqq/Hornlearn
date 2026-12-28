package com.example

import android.app.Application
import com.google.firebase.FirebaseApp
import com.google.firebase.appcheck.FirebaseAppCheck

class HornApp : Application() {
    override fun onCreate() {
        super.onCreate()
        // Firebase is optional: without google-services.json the course still works in full.
        if (FirebaseApp.getApps(this).isNotEmpty()) FirebaseAppCheck.getInstance().installAppCheckProviderFactory(appCheckFactory())
    }
}
