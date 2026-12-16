package com.lantern.android.xposed

import android.annotation.SuppressLint
import android.view.View
import android.view.ViewGroup
import android.view.ViewTreeObserver
import de.robv.android.xposed.IXposedHookLoadPackage
import de.robv.android.xposed.XC_MethodHook
import de.robv.android.xposed.XposedBridge
import de.robv.android.xposed.XposedHelpers
import de.robv.android.xposed.callbacks.XC_LoadPackage

/**
 * LSPosed entry (assets/xposed_init), scoped to SystemUI.
 *
 * TECNO HiOS lock screen layout (from the live view tree):
 *   legacy_window_root
 *     ... scrims, keyguard_root_view ...
 *     panel_view_pager / notification_panel   <- [LockScreenView] goes in here at index 1
 *         keyguard_long_press, notification_container_parent (keyguard_status_view = clock),
 *         keyguard_bottom_area (torch/camera shortcuts), lock_icon_view, keyguard_header
 *     slide_host_overlap (magazine wallpaper / "Discover" cards)
 *     keyguard_bouncer_container  <- PIN prompt, drawn above the panel, so it stays usable
 *
 * The system's own lock screen parts are made transparent instead of removed, so SystemUI's
 * controllers keep working (swipe-up to unlock, notifications, fingerprint) untouched.
 * Every hook body is guarded: an exception here must never crash SystemUI.
 */
class SystemUiHook : IXposedHookLoadPackage {

    override fun handleLoadPackage(lpparam: XC_LoadPackage.LoadPackageParam) {
        if (lpparam.packageName != SYSTEMUI) return
        // Hooking View attach (not a SystemUI class) survives TECNO renaming its classes.
        XposedHelpers.findAndHookMethod(View::class.java, "onAttachedToWindow", object : XC_MethodHook() {
            override fun afterHookedMethod(param: MethodHookParam) {
                val view = param.thisObject as? ViewGroup ?: return
                try {
                    if (view.id != View.NO_ID && view.id == id(view, "notification_panel")) install(view)
                } catch (t: Throwable) {
                    XposedBridge.log("Lantern: install failed: $t")
                }
            }
        })
    }

    private fun install(panel: ViewGroup) {
        if (panel.findViewWithTag<View>(TAG) != null) return
        val lock = LockScreenView(panel.context).apply { tag = TAG }
        val hiddenIds = HIDDEN.map { id(panel, it) }.filter { it != 0 }
        val shortcutsId = id(panel, "keyguard_bottom_view")
        val statusId = id(panel, "keyguard_status_view")
        val stackId = id(panel, "notification_stack_scroller")
        val notifications = KeyguardNotifications(lock.font)
        // Re-applied before every frame: SystemUI animates these views' alpha and visibility.
        val enforce = object : ViewTreeObserver.OnPreDrawListener {
            private var wasOnKeyguard = false

            override fun onPreDraw(): Boolean {
                try {
                    val root = lock.rootView
                    // SystemUI shows its clock only in the lock screen state (not the pulled-down
                    // shade), so its visibility tells whether our lock screen should be up.
                    val onKeyguard = root.findViewById<View>(statusId)?.visibility == View.VISIBLE
                    lock.setVisibilityIfChanged(if (onKeyguard) View.VISIBLE else View.GONE)
                    if (onKeyguard) {
                        for (hidden in hiddenIds) root.findViewById<View>(hidden)?.let { if (it.alpha != 0f) it.alpha = 0f }
                        // Invisible, not just transparent: these still take taps otherwise.
                        root.findViewById<View>(shortcutsId)?.setVisibilityIfChanged(View.INVISIBLE)
                        root.findViewById<ViewGroup>(stackId)?.let(notifications::style)
                    } else if (wasOnKeyguard) {
                        // The shade shows the same rows; give them back their system look.
                        notifications.restore()
                    }
                    wasOnKeyguard = onKeyguard
                } catch (t: Throwable) {
                    XposedBridge.log("Lantern: enforce failed: $t")
                }
                return true
            }
        }
        // Bound to our view's attachment: SystemUI re-inflates the panel, and a listener left on
        // the window from a dropped panel would keep fighting the live one over the same rows.
        lock.addOnAttachStateChangeListener(object : View.OnAttachStateChangeListener {
            override fun onViewAttachedToWindow(v: View) = v.viewTreeObserver.addOnPreDrawListener(enforce)

            override fun onViewDetachedFromWindow(v: View) {
                v.viewTreeObserver.removeOnPreDrawListener(enforce)
                notifications.restore()
            }
        })
        // Added last: attaching fires the listener above.
        panel.addView(lock, minOf(1, panel.childCount), ViewGroup.LayoutParams(-1, -1))
    }

    private fun View.setVisibilityIfChanged(value: Int) {
        if (visibility != value) visibility = value
    }

    /** SystemUI's view IDs are only reachable by name from a module. */
    @SuppressLint("DiscouragedApi")
    private fun id(view: View, name: String) = view.resources.getIdentifier(name, "id", SYSTEMUI)

    private companion object {
        const val SYSTEMUI = "com.android.systemui"
        const val TAG = "lantern-lock"

        /** System lock screen parts drawn over or around Lantern's view. */
        val HIDDEN = listOf(
            "keyguard_status_view", // clock
            "keyguard_header", // carrier + status icons
            "lock_icon_view",
            "keyguard_indication_area", // "Use fingerprint or swipe up"
            "ll_trans_ribbon",
            "slide_host_overlap", // magazine wallpaper and cards
        )
    }
}
