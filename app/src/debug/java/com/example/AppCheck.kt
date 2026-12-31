package com.example

import com.google.firebase.appcheck.AppCheckProviderFactory
import com.google.firebase.appcheck.debug.DebugAppCheckProviderFactory

/** Prints a token to Logcat to register in the Firebase console. */
fun appCheckFactory(): AppCheckProviderFactory = DebugAppCheckProviderFactory.getInstance()
