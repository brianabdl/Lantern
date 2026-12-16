package com.lantern.android.xposed

import android.annotation.SuppressLint
import android.graphics.Typeface
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import com.lantern.android.ui.theme.Palette
import java.util.WeakHashMap

/**
 * Restyles SystemUI's own notification rows while the lock screen is up: terminal font and
 * colors, no card backgrounds, no app icons. The rows stay SystemUI's views, so tap,
 * swipe-to-dismiss and expand keep working. The same views appear in the pulled-down shade, so
 * every view changed is recorded and put back by [restore] when the lock screen goes away.
 */
class KeyguardNotifications(private val font: Typeface) {

    private var ids: Ids? = null

    /** How to put each changed view back, recorded before its first change. */
    private val originals = WeakHashMap<View, () -> Unit>()

    /** Called before every lock screen frame: SystemUI re-inflates and re-tints rows at will. */
    fun style(stack: ViewGroup) = walk(stack, ids ?: Ids(stack).also { ids = it })

    fun restore() {
        for (undo in originals.values) undo()
        originals.clear()
    }

    private fun walk(view: View, ids: Ids) {
        when {
            view.id in ids.chrome -> hide(view)
            view.id == ids.icon -> gone(view)
            // The shelf is only the overflow row of app icons.
            view.id == ids.shelf -> for (i in 0 until (view as ViewGroup).childCount) hide(view.getChildAt(i))
            view is TextView -> restyle(view, ids)
            view is ViewGroup -> for (i in 0 until view.childCount) walk(view.getChildAt(i), ids)
        }
    }

    private fun hide(view: View) {
        remember(view) { val alpha = view.alpha; { view.alpha = alpha } }
        if (view.alpha != 0f) view.alpha = 0f
    }

    private fun gone(view: View) {
        remember(view) { val visibility = view.visibility; { view.visibility = visibility } }
        if (view.visibility != View.GONE) view.visibility = View.GONE
    }

    private fun restyle(view: TextView, ids: Ids) {
        remember(view) {
            val typeface = view.typeface
            val colors = view.textColors
            { view.typeface = typeface; view.setTextColor(colors) }
        }
        // Compared first: both setters relayout or redraw even when the value is the same.
        if (view.typeface != font) view.typeface = font
        val color = when (view.id) {
            ids.title -> Palette.WHITE
            in ids.dim -> Palette.DIM
            else -> Palette.BORDER
        }
        if (view.currentTextColor != color || view.textColors.isStateful) view.setTextColor(color)
    }

    private inline fun remember(view: View, undo: () -> (() -> Unit)) {
        if (view !in originals) originals[view] = undo()
    }

    /** Notification templates come from the framework; the row chrome from SystemUI. */
    private class Ids(view: View) {
        private val res = view.resources
        val title = id("title", ANDROID)
        val icon = id("icon", ANDROID)
        val dim = setOf("time", "time_divider", "app_name_text", "header_text", "header_text_divider")
            .map { id(it, ANDROID) }.filter { it != 0 }.toSet()
        val chrome = setOf(id("backgroundNormal", SYSTEMUI), id("fake_shadow", SYSTEMUI)) - 0
        val shelf = id("notificationShelf", SYSTEMUI)

        @SuppressLint("DiscouragedApi")
        private fun id(name: String, pkg: String) = res.getIdentifier(name, "id", pkg)
    }

    private companion object {
        const val ANDROID = "android"
        const val SYSTEMUI = "com.android.systemui"
    }
}
