package com.example.data.firebase

import android.util.Log
import com.example.data.model.AppLanguage
import com.example.data.model.StudentGroup
import com.example.data.model.Subject
import com.example.data.model.UserProfile
import com.example.ui.viewmodel.LeaderboardEntry
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import com.google.firebase.firestore.SetOptions
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext

data class CloudSyncStatus(
    val isSyncing: Boolean = false,
    val lastSyncTime: Long = 0L,
    val isSuccess: Boolean = true,
    val message: String = ""
)

class FirestoreSyncManager {
    private val firestore: FirebaseFirestore? = try {
        FirebaseFirestore.getInstance()
    } catch (e: Throwable) {
        Log.w(TAG, "Firestore not initialized or available: ${e.message}")
        null
    }
    
    private val auth: FirebaseAuth? = try {
        FirebaseAuth.getInstance()
    } catch (e: Throwable) {
        Log.w(TAG, "FirebaseAuth not available in FirestoreSyncManager: ${e.message}")
        null
    }

    companion object {
        private const val TAG = "FirestoreSyncManager"
        private const val USERS_COLLECTION = "users"
        private const val LEADERBOARD_COLLECTION = "leaderboard"
    }

    /**
     * Upload / Sync local UserProfile to Firestore under `/users/{uid}`.
     * Also updates `/leaderboard/{uid}` for global multiplayer rankings.
     */
    suspend fun syncProfileToCloud(profile: UserProfile): Boolean = withContext(Dispatchers.IO) {
        val fs = firestore ?: return@withContext false
        val user = auth?.currentUser ?: return@withContext false
        val uid = user.uid

        try {
            val profileMap = hashMapOf(
                "uid" to uid,
                "name" to profile.name.ifEmpty { user.displayName ?: "Student" },
                "email" to (user.email ?: ""),
                "photoUrl" to (user.photoUrl?.toString() ?: ""),
                "grade" to profile.grade,
                "group" to profile.group.id,
                "age" to profile.age,
                "favoriteSubject" to profile.favoriteSubject.id,
                "language" to profile.language.code,
                "avatarId" to profile.avatarId,
                "themeId" to profile.themeId,
                "xp" to profile.xp,
                "level" to profile.level,
                "streak" to profile.streak,
                "lives" to profile.lives,
                "hintsLeft" to profile.hintsLeft,
                "coins" to profile.coins,
                "soundEnabled" to profile.soundEnabled,
                "unlockedAvatars" to profile.unlockedAvatars,
                "unlockedThemes" to profile.unlockedThemes,
                "updatedAt" to System.currentTimeMillis()
            )

            // Save user profile in Firestore
            fs.collection(USERS_COLLECTION)
                .document(uid)
                .set(profileMap, SetOptions.merge())
                .await()

            // Update leaderboard entry in Firestore
            val leaderboardMap = hashMapOf(
                "uid" to uid,
                "displayName" to profile.name.ifEmpty { user.displayName ?: "ছাত্র/ছাত্রী" },
                "avatarId" to profile.avatarId,
                "grade" to profile.grade,
                "xp" to profile.xp,
                "level" to profile.level,
                "streak" to profile.streak,
                "updatedAt" to System.currentTimeMillis()
            )

            fs.collection(LEADERBOARD_COLLECTION)
                .document(uid)
                .set(leaderboardMap, SetOptions.merge())
                .await()

            Log.d(TAG, "Successfully synced profile to Firestore for user: $uid")
            true
        } catch (e: Exception) {
            Log.e(TAG, "Failed to sync profile to Firestore", e)
            false
        }
    }

    /**
     * Pull remote user profile from Firestore if it exists (e.g. after fresh login on another device).
     */
    suspend fun fetchProfileFromCloud(): UserProfile? = withContext(Dispatchers.IO) {
        val fs = firestore ?: return@withContext null
        val user = auth?.currentUser ?: return@withContext null
        val uid = user.uid

        try {
            val doc = fs.collection(USERS_COLLECTION).document(uid).get().await()
            if (doc.exists()) {
                val name = doc.getString("name") ?: user.displayName ?: ""
                val grade = (doc.getLong("grade") ?: 3L).toInt()
                val groupId = doc.getString("group") ?: StudentGroup.GENERAL.id
                val age = (doc.getLong("age") ?: 8L).toInt()
                val favSubId = doc.getString("favoriteSubject") ?: Subject.MATH.id
                val langCode = doc.getString("language") ?: "bn"
                val avatarId = doc.getString("avatarId") ?: "student_boy_1"
                val themeId = doc.getString("themeId") ?: "rainbow"
                val xp = (doc.getLong("xp") ?: 0L).toInt()
                val level = (doc.getLong("level") ?: 1L).toInt()
                val streak = (doc.getLong("streak") ?: 1L).toInt()
                val lives = (doc.getLong("lives") ?: 5L).toInt()
                val hints = (doc.getLong("hintsLeft") ?: 3L).toInt()
                val coins = (doc.getLong("coins") ?: 100L).toInt()
                val sound = doc.getBoolean("soundEnabled") ?: true

                @Suppress("UNCHECKED_CAST")
                val avatars = (doc.get("unlockedAvatars") as? List<String>) ?: listOf("student_boy_1", "student_girl_1")
                @Suppress("UNCHECKED_CAST")
                val themes = (doc.get("unlockedThemes") as? List<String>) ?: listOf("rainbow")

                UserProfile(
                    id = 1,
                    name = name,
                    grade = grade,
                    group = StudentGroup.fromId(groupId),
                    age = age,
                    favoriteSubject = Subject.entries.find { it.id == favSubId } ?: Subject.MATH,
                    language = if (langCode == "en") AppLanguage.ENGLISH else AppLanguage.BANGLA,
                    avatarId = avatarId,
                    themeId = themeId,
                    xp = xp,
                    level = level,
                    streak = streak,
                    lives = lives,
                    hintsLeft = hints,
                    coins = coins,
                    soundEnabled = sound,
                    unlockedAvatars = avatars,
                    unlockedThemes = themes
                )
            } else {
                null
            }
        } catch (e: Exception) {
            Log.e(TAG, "Failed to fetch profile from cloud", e)
            null
        }
    }

    /**
     * Real-time listener for the Global Firestore Leaderboard.
     */
    fun getLiveFirestoreLeaderboard(): Flow<List<LeaderboardEntry>> = callbackFlow {
        val fs = firestore
        val currentUid = auth?.currentUser?.uid
        if (fs == null) {
            trySend(emptyList())
            awaitClose { }
            return@callbackFlow
        }

        try {
            val subscription = fs.collection(LEADERBOARD_COLLECTION)
                .orderBy("xp", Query.Direction.DESCENDING)
                .limit(30)
                .addSnapshotListener { snapshot, error ->
                    if (error != null) {
                        Log.w(TAG, "Leaderboard listen failed", error)
                        trySend(emptyList())
                        return@addSnapshotListener
                    }

                    if (snapshot != null && !snapshot.isEmpty) {
                        val entries = snapshot.documents.mapIndexed { index, doc ->
                            val uid = doc.getString("uid") ?: ""
                            val name = doc.getString("displayName") ?: "খেলোয়াড়"
                            val avatar = doc.getString("avatarId") ?: "student_boy_1"
                            val xp = (doc.getLong("xp") ?: 0L).toInt()
                            val emoji = when (avatar) {
                                "student_girl_1" -> "👧"
                                "student_boy_2" -> "🧑"
                                "student_girl_2" -> "👩"
                                "superhero" -> "🦸"
                                "astronaut" -> "👨‍🚀"
                                "scientist" -> "🧑‍🔬"
                                "robot" -> "🤖"
                                "owl" -> "🦉"
                                else -> "👦"
                            }
                            LeaderboardEntry(
                                rank = index + 1,
                                nickName = name,
                                avatarEmoji = emoji,
                                xp = xp,
                                isCurrentUser = uid == currentUid
                            )
                        }
                        trySend(entries)
                    } else {
                        trySend(emptyList())
                    }
                }

            awaitClose { subscription.remove() }
        } catch (e: Throwable) {
            Log.w(TAG, "Failed to subscribe to leaderboard", e)
            trySend(emptyList())
            awaitClose { }
        }
    }
}
