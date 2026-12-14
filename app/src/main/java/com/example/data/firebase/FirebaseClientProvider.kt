package com.example.data.firebase

import android.content.Context
import com.example.model.FirebaseConnectionState
import com.google.firebase.FirebaseApp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore

/**
 * Safely inspects whether Google Services resources from app/google-services.json are present
 * before accessing FirebaseApp, FirebaseAuth, or FirebaseFirestore.
 *
 * This prevents crashes while google-services.json is pending and never creates or connects to
 * an unauthorized Firebase project.
 */
class FirebaseClientProvider(private val context: Context) {

  private fun readOptionalStringResource(name: String): String? {
    val resId = context.resources.getIdentifier(name, "string", context.packageName)
    if (resId == 0) return null
    return runCatching { context.getString(resId).trim() }.getOrNull()?.takeIf { it.isNotEmpty() }
  }

  fun connectionState(): FirebaseConnectionState {
    val googleAppId = readOptionalStringResource("google_app_id")
    val projectId = readOptionalStringResource("project_id")
    if (googleAppId.isNullOrBlank() || projectId.isNullOrBlank()) {
      return FirebaseConnectionState.MissingConfigFile
    }

    val databaseId = readOptionalStringResource("firestore_database_id") ?: "(default)"
    return FirebaseConnectionState.Configured(
      projectId = projectId,
      databaseId = databaseId,
    )
  }

  fun isConfigured(): Boolean = connectionState() is FirebaseConnectionState.Configured

  private fun requireFirebaseApp(): FirebaseApp? {
    if (!isConfigured()) return null
    val existing = FirebaseApp.getApps(context).firstOrNull()
    return existing ?: runCatching { FirebaseApp.initializeApp(context) }.getOrNull()
  }

  fun authOrNull(): FirebaseAuth? {
    val app = requireFirebaseApp() ?: return null
    return FirebaseAuth.getInstance(app)
  }

  fun firestoreOrNull(): FirebaseFirestore? {
    val app = requireFirebaseApp() ?: return null
    val customDatabaseId = readOptionalStringResource("firestore_database_id")
    return if (!customDatabaseId.isNullOrBlank()) {
      FirebaseFirestore.getInstance(app, customDatabaseId)
    } else {
      FirebaseFirestore.getInstance(app)
    }
  }
}
