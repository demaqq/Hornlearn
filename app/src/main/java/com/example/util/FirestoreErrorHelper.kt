package com.example.util

import android.util.Log
import com.google.firebase.firestore.FirebaseFirestoreException

enum class OperationType(val value: String) {
    CREATE("create"),
    UPDATE("update"),
    DELETE("delete"),
    LIST("list"),
    GET("get"),
    WRITE("write"),
}

/** Logs what failed, and nothing about the person: other tools can read a phone's log. */
fun handleFirestoreError(exception: Exception, operationType: OperationType, collection: String?) {
    val code = (exception as? FirebaseFirestoreException)?.code?.name ?: exception.javaClass.simpleName
    Log.e("FirestoreError", "${operationType.value} ${collection?.substringBefore('/')}: $code")
}
