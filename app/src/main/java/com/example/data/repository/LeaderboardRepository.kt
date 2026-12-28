package com.example.data.repository

import android.content.Context
import com.example.R
import com.example.data.models.LeaderboardEntry
import com.example.util.OperationType
import com.example.util.handleFirestoreError
import com.google.firebase.Firebase
import com.google.firebase.auth.AuthCredential
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.auth.auth
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import com.google.firebase.FirebaseApp
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await

class LeaderboardRepository(
    private val firestore: FirebaseFirestore? = null
) {
    constructor(context: Context) : this(
        try {
            val dbId = context.applicationContext.getString(R.string.firestore_database_id)
            if (dbId.isNotBlank() && dbId != "(default)") {
                FirebaseFirestore.getInstance(FirebaseApp.getInstance(), dbId)
            } else {
                FirebaseFirestore.getInstance()
            }
        } catch (_: Exception) {
            null
        }
    )

    private val auth by lazy {
        try {
            Firebase.auth
        } catch (_: Exception) {
            null
        }
    }

    fun getCurrentUser(): FirebaseUser? = auth?.currentUser
    fun isUserSignedIn(): Boolean = auth?.currentUser != null

    suspend fun signInWithCredential(credential: AuthCredential): FirebaseUser? {
        val a = auth ?: return null
        val result = a.signInWithCredential(credential).await()
        return result.user
    }

    fun signOut() {
        auth?.signOut()
    }

    /**
     * Curated Horn of Africa benchmark learners to keep competition lively and inspiring
     */
    fun getCuratedLeaderboard(languageId: String? = null): List<LeaderboardEntry> {
        val allCurated = listOf(
            LeaderboardEntry(
                userId = "seed_yohannes",
                displayName = "Yohannes Tekle (ዮሐንስ)",
                selectedLanguageId = "amharic",
                languageName = "Amharic",
                languageFlag = "🇪🇹",
                totalXp = 1420,
                streakDays = 28,
                wordsMastered = 160
            ),
            LeaderboardEntry(
                userId = "seed_selamawit",
                displayName = "Selamawit Habte (ሰላማዊት)",
                selectedLanguageId = "tigrinya",
                languageName = "Tigrinya",
                languageFlag = "🇪🇷",
                totalXp = 1290,
                streakDays = 21,
                wordsMastered = 145
            ),
            LeaderboardEntry(
                userId = "seed_caaltuu",
                displayName = "Caaltuu Tufaa (Qubee Scholar)",
                selectedLanguageId = "oromifa",
                languageName = "Afaan Oromoo",
                languageFlag = "🌳",
                totalXp = 1180,
                streakDays = 19,
                wordsMastered = 130
            ),
            LeaderboardEntry(
                userId = "seed_kassahun",
                displayName = "Abba Gebre Maryam (ሊቀ ማእምራን)",
                selectedLanguageId = "geez",
                languageName = "Ge'ez",
                languageFlag = "📜",
                totalXp = 1050,
                streakDays = 14,
                wordsMastered = 115
            ),
            LeaderboardEntry(
                userId = "seed_warsame",
                displayName = "Warsame Farah (Barbaariye)",
                selectedLanguageId = "somali",
                languageName = "Somali",
                languageFlag = "🇸🇴",
                totalXp = 980,
                streakDays = 16,
                wordsMastered = 105
            ),
            LeaderboardEntry(
                userId = "seed_almaz",
                displayName = "Almaz Bekele (አልማዝ)",
                selectedLanguageId = "amharic",
                languageName = "Amharic",
                languageFlag = "🇪🇹",
                totalXp = 860,
                streakDays = 12,
                wordsMastered = 90
            ),
            LeaderboardEntry(
                userId = "seed_bereket",
                displayName = "Bereket Mengistu (በረኸት)",
                selectedLanguageId = "tigrinya",
                languageName = "Tigrinya",
                languageFlag = "🇪🇷",
                totalXp = 750,
                streakDays = 10,
                wordsMastered = 80
            ),
            LeaderboardEntry(
                userId = "seed_obsa",
                displayName = "Obsaa Dibaba (Oromia)",
                selectedLanguageId = "oromifa",
                languageName = "Afaan Oromoo",
                languageFlag = "🌳",
                totalXp = 680,
                streakDays = 9,
                wordsMastered = 72
            ),
            LeaderboardEntry(
                userId = "seed_hodan",
                displayName = "Hodan Jama (Hargeisa)",
                selectedLanguageId = "somali",
                languageName = "Somali",
                languageFlag = "🇸🇴",
                totalXp = 610,
                streakDays = 8,
                wordsMastered = 65
            ),
            LeaderboardEntry(
                userId = "seed_meron",
                displayName = "Meron Zewde (Gondar Roots)",
                selectedLanguageId = "geez",
                languageName = "Ge'ez",
                languageFlag = "📜",
                totalXp = 540,
                streakDays = 7,
                wordsMastered = 58
            )
        )

        return if (languageId != null && languageId != "all") {
            allCurated.filter { it.selectedLanguageId == languageId }
        } else {
            allCurated
        }
    }

    fun observeGlobalLeaderboard(languageId: String? = null): Flow<List<LeaderboardEntry>> {
        val fs = firestore ?: return flowOf(getCuratedLeaderboard(languageId))
        val query = fs.collection("leaderboard")
            .orderBy("totalXp", Query.Direction.DESCENDING)
            .limit(100)

        return query.snapshots()
            .map { snapshot ->
                val docs = snapshot.documents.mapNotNull { doc ->
                    try {
                        val userId = doc.getString("userId") ?: doc.id
                        val displayName = doc.getString("displayName") ?: "Horn Scholar"
                        val photoUrl = doc.getString("photoUrl")
                        val langId = doc.getString("selectedLanguageId") ?: "amharic"
                        val langName = doc.getString("languageName") ?: "Amharic"
                        val langFlag = doc.getString("languageFlag") ?: "🇪🇹"
                        val totalXp = (doc.get("totalXp") as? Number)?.toInt() ?: 0
                        val streakDays = (doc.get("streakDays") as? Number)?.toInt() ?: 0
                        val wordsMastered = (doc.get("wordsMastered") as? Number)?.toInt() ?: 0
                        val updatedAt = doc.getTimestamp("updatedAt")

                        LeaderboardEntry(
                            userId = userId,
                            displayName = displayName,
                            photoUrl = photoUrl,
                            selectedLanguageId = langId,
                            languageName = langName,
                            languageFlag = langFlag,
                            totalXp = totalXp,
                            streakDays = streakDays,
                            wordsMastered = wordsMastered,
                            updatedAt = updatedAt
                        )
                    } catch (e: Exception) {
                        null
                    }
                }

                val fullList = if (docs.isEmpty()) {
                    getCuratedLeaderboard(languageId)
                } else {
                    // Filter in memory to prevent missing composite index requirements
                    val filtered = if (languageId != null && languageId != "all") {
                        docs.filter { it.selectedLanguageId == languageId }
                    } else {
                        docs
                    }
                    if (filtered.isEmpty()) getCuratedLeaderboard(languageId) else filtered
                }

                fullList.sortedByDescending { it.totalXp }
            }
            .catch { e ->
                if (e is Exception) {
                    handleFirestoreError(e, OperationType.LIST, "leaderboard")
                }
                emit(getCuratedLeaderboard(languageId))
            }
    }

    suspend fun publishUserScore(entry: LeaderboardEntry) {
        val fs = firestore ?: return
        val uid = auth?.currentUser?.uid ?: return
        val docRef = fs.collection("leaderboard").document(uid)
        val data = hashMapOf<String, Any>(
            "userId" to uid,
            "displayName" to entry.displayName.ifBlank { "Horn Scholar" },
            "selectedLanguageId" to entry.selectedLanguageId,
            "languageName" to entry.languageName,
            "languageFlag" to entry.languageFlag,
            "totalXp" to entry.totalXp,
            "streakDays" to entry.streakDays,
            "wordsMastered" to entry.wordsMastered,
            "updatedAt" to FieldValue.serverTimestamp()
        )
        if (entry.photoUrl != null) {
            data["photoUrl"] = entry.photoUrl
        }

        try {
            docRef.set(data).await()
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, docRef.path)
            throw e
        }
    }
}
