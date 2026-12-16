package com.lantern.android

import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.provider.Settings
import androidx.core.content.edit
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

data class AppEntry(
    val label: String,
    val packageName: String,
    val className: String,
) {
    val key: String get() = "$packageName/$className"
}

class AppRepository(private val context: Context) {

    private val prefs = context.getSharedPreferences("lantern", Context.MODE_PRIVATE)
    // App key -> launch count, used to rank search matches.
    private val launchCounts = context.getSharedPreferences("lantern_launches", Context.MODE_PRIVATE)

    suspend fun loadApps(): List<AppEntry> = withContext(Dispatchers.Default) {
        val pm = context.packageManager
        val intent = Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER)
        pm.queryIntentActivities(intent, 0)
            .asSequence()
            .map { it.activityInfo }
            .filter { it.packageName != context.packageName }
            .map { AppEntry(it.loadLabel(pm).toString(), it.packageName, it.name) }
            .distinctBy { it.key }
            .sortedBy { it.label.lowercase() }
            .toList()
    }

    /** Returns false if the app could not be started (e.g. uninstalled meanwhile). */
    fun launch(app: AppEntry): Boolean {
        val intent = Intent(Intent.ACTION_MAIN)
            .addCategory(Intent.CATEGORY_LAUNCHER)
            .setClassName(app.packageName, app.className)
            .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_RESET_TASK_IF_NEEDED)
        return try {
            context.startActivity(intent)
            launchCounts.edit { putInt(app.key, launchCounts.getInt(app.key, 0) + 1) }
            true
        } catch (_: ActivityNotFoundException) {
            false
        } catch (_: SecurityException) {
            false
        }
    }

    fun openAppInfo(app: AppEntry) {
        val intent = Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS)
            .setData(Uri.fromParts("package", app.packageName, null))
            .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        try {
            context.startActivity(intent)
        } catch (_: ActivityNotFoundException) {
        }
    }

    fun launches(): Map<String, Int> =
        launchCounts.all.mapNotNull { (key, count) -> (count as? Int)?.let { key to it } }.toMap()

    /** Ordered list of favorite app keys. */
    fun favorites(): List<String> =
        prefs.getString(KEY_FAVORITES, null)
            ?.split(SEPARATOR)
            ?.filter { it.isNotEmpty() }
            .orEmpty()

    fun hidden(): Set<String> = prefs.getStringSet(KEY_HIDDEN, emptySet()).orEmpty().toSet()

    fun toggleFavorite(app: AppEntry): List<String> {
        val current = favorites()
        val updated = if (app.key in current) current - app.key else current + app.key
        prefs.edit { putString(KEY_FAVORITES, updated.joinToString(SEPARATOR)) }
        return updated
    }

    fun toggleHidden(app: AppEntry): Set<String> {
        val current = hidden()
        val updated = if (app.key in current) current - app.key else current + app.key
        prefs.edit { putStringSet(KEY_HIDDEN, updated) }
        return updated
    }

    private companion object {
        const val KEY_FAVORITES = "favorites"
        const val KEY_HIDDEN = "hidden"
        // Package and class names never contain '|'.
        const val SEPARATOR = "|"
    }
}
