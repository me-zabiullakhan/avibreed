package com.example.data.repository

import android.content.Context
import com.example.R
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreSettings
import com.google.firebase.firestore.PersistentCacheSettings

object FirestoreProvider {
    @Volatile
    private var cachedDb: FirebaseFirestore? = null

    fun getDatabase(context: Context): FirebaseFirestore {
        cachedDb?.let { return it }
        synchronized(this) {
            cachedDb?.let { return it }
            val appCtx = context.applicationContext
            val db = try {
                FirebaseFirestore.getInstance()
            } catch (_: Exception) {
                val databaseId = runCatching { appCtx.getString(R.string.firestore_database_id) }.getOrNull().orEmpty()
                if (databaseId.isNotBlank() && databaseId != "(default)") {
                    FirebaseFirestore.getInstance(databaseId)
                } else {
                    FirebaseFirestore.getInstance()
                }
            }
            try {
                val settings = FirebaseFirestoreSettings.Builder()
                    .setLocalCacheSettings(
                        PersistentCacheSettings.newBuilder()
                            .setSizeBytes(FirebaseFirestoreSettings.CACHE_SIZE_UNLIMITED)
                            .build()
                    )
                    .build()
                db.firestoreSettings = settings
            } catch (_: IllegalStateException) {
                // Settings already initialized on this instance
            }
            cachedDb = db
            return db
        }
    }
}
