package com.lantern.android.xposed

import android.annotation.SuppressLint
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.Typeface
import android.hardware.camera2.CameraCharacteristics
import android.hardware.camera2.CameraManager
import android.os.BatteryManager
import android.os.Build
import android.os.Handler
import android.os.Looper
import android.os.PowerManager
import android.os.SystemClock
import android.provider.MediaStore
import android.text.SpannableStringBuilder
import android.text.format.DateFormat
import android.text.Spanned
import android.text.style.ForegroundColorSpan
import android.util.TypedValue
import android.view.Gravity
import android.view.View
import android.widget.FrameLayout
import android.widget.LinearLayout
import android.widget.TextView
import androidx.core.content.res.ResourcesCompat
import com.lantern.android.R
import com.lantern.android.ui.theme.Palette
import de.robv.android.xposed.XposedBridge
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/**
 * Lantern's lock screen, built from plain Views because it runs inside SystemUI's process.
 * The background is not clickable, so swipes fall through to SystemUI (swipe up = unlock,
 * swipe down = shade); only the action labels take taps.
 */
// Runs inside SystemUI: its resources are only reachable by name.
@SuppressLint("ViewConstructor", "SetTextI18n", "DiscouragedApi", "InternalInsetResource")
class LockScreenView(context: Context) : FrameLayout(context) {

    /** Shared with [KeyguardNotifications] so SystemUI's rows match. */
    val font: Typeface = runCatching {
        // SystemUI's own context cannot see our resources; ResourcesCompat also covers API 24-25.
        ResourcesCompat.getFont(context.createPackageContext(LANTERN, 0), R.font.dejavu_sans_mono)!!
    }.getOrDefault(Typeface.MONOSPACE)

    private val cameras = context.getSystemService(CameraManager::class.java)
    private val torchId: String? = runCatching {
        cameras.cameraIdList.firstOrNull {
            cameras.getCameraCharacteristics(it).get(CameraCharacteristics.FLASH_INFO_AVAILABLE) == true
        }
    }.getOrNull()
    private var torchOn = false

    private val statusBarHeight = resources.getIdentifier("status_bar_height", "dimen", "android")
        .let { if (it != 0) resources.getDimensionPixelSize(it) else dp(32) }
    private val inset = dp(8).toFloat()
    private val borderTop = statusBarHeight + dp(12)
    private val borderPaint = Paint().apply {
        color = Palette.BORDER
        style = Paint.Style.STROKE
        strokeWidth = dp(1).toFloat()
    }

    private val clock = text(72f, Palette.WHITE)
    private val date = text(14f, Palette.DIM)
    private val battery = text(13f, Palette.WHITE)
    private val torch = action("torch:off") { toggleTorch() }

    private val receiver = object : BroadcastReceiver() {
        override fun onReceive(context: Context, intent: Intent) = refresh()
    }
    private val torchCallback = object : CameraManager.TorchCallback() {
        override fun onTorchModeChanged(cameraId: String, enabled: Boolean) {
            if (cameraId == torchId) {
                torchOn = enabled
                refresh()
            }
        }
    }

    init {
        setBackgroundColor(Palette.BLACK)
        setWillNotDraw(false)
        isClickable = false

        // Top of the frame: SystemUI lays its notification rows out below the space its own
        // (hidden) clock reserves, which starts around the middle of the screen.
        val header = LinearLayout(context).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER_HORIZONTAL
            // Explicit wrap_content: a vertical LinearLayout defaults children to match_parent,
            // which collapsed the whole column to the 1px width of the spacers.
            fun add(child: View) = addView(child, child.layoutParams ?: LinearLayout.LayoutParams(-2, -2))
            add(clock)
            add(date)
            add(spacer(16))
            add(battery)
            add(spacer(16))
            add(LinearLayout(context).apply {
                orientation = LinearLayout.HORIZONTAL
                addView(action("camera") { openCamera() })
                if (torchId != null) addView(torch)
                addView(action("lock") { sleep() })
            })
        }
        addView(header, LayoutParams(-2, -2, Gravity.TOP or Gravity.CENTER_HORIZONTAL).apply {
            topMargin = borderTop + dp(24)
        })

        // Title and footer sit on the border line, like the launcher's panels.
        addView(onBorder("│lantern-lock│", Palette.WHITE).apply {
            // Read as the name, not the box-drawing bars.
            contentDescription = "Lantern lock"
        }, LayoutParams(-2, -2, Gravity.TOP or Gravity.CENTER_HORIZONTAL).apply {
            topMargin = borderTop - dp(9)
        })
        addView(text(12f, Palette.DIM).apply { text = "swipe up to unlock" },
            LayoutParams(-2, -2, Gravity.BOTTOM or Gravity.CENTER_HORIZONTAL).apply { bottomMargin = dp(48) })
        addView(onBorder("", Palette.WHITE).apply {
            text = SpannableStringBuilder().colored("[↑→ ", Palette.YELLOW).append("Unlock").colored("]", Palette.YELLOW)
            // Same message as "swipe up to unlock" above; skip it rather than read it twice.
            importantForAccessibility = IMPORTANT_FOR_ACCESSIBILITY_NO
        }, LayoutParams(-2, -2, Gravity.BOTTOM or Gravity.CENTER_HORIZONTAL).apply { bottomMargin = dp(16) })
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        val bottom = height - dp(24).toFloat()
        canvas.drawRect(inset, borderTop.toFloat(), width - inset, bottom, borderPaint)
    }

    override fun onAttachedToWindow() {
        super.onAttachedToWindow()
        guard {
            val filter = IntentFilter().apply {
                addAction(Intent.ACTION_TIME_TICK)
                addAction(Intent.ACTION_TIME_CHANGED)
                addAction(Intent.ACTION_TIMEZONE_CHANGED)
                addAction(Intent.ACTION_BATTERY_CHANGED)
            }
            if (Build.VERSION.SDK_INT >= 33) {
                context.registerReceiver(receiver, filter, Context.RECEIVER_NOT_EXPORTED)
            } else {
                context.registerReceiver(receiver, filter)
            }
            if (torchId != null) cameras.registerTorchCallback(torchCallback, Handler(Looper.getMainLooper()))
        }
        refresh()
    }

    override fun onDetachedFromWindow() {
        guard {
            context.unregisterReceiver(receiver)
            if (torchId != null) cameras.unregisterTorchCallback(torchCallback)
        }
        super.onDetachedFromWindow()
    }

    override fun onVisibilityChanged(changedView: View, visibility: Int) {
        super.onVisibilityChanged(changedView, visibility)
        // TIME_TICK can lag after the screen wakes; refresh whenever we are shown.
        if (visibility == VISIBLE) refresh()
    }

    private fun refresh() = guard {
        val now = Date()
        // Follows the system 12/24-hour setting; changing it broadcasts TIME_CHANGED.
        val pattern = if (DateFormat.is24HourFormat(context)) "HH:mm" else "h:mm"
        clock.text = SimpleDateFormat(pattern, Locale.getDefault()).format(now)
        date.text = SimpleDateFormat("EEEE, dd MMMM yyyy", Locale.getDefault()).format(now)
        val level = context.getSystemService(BatteryManager::class.java)
            .getIntProperty(BatteryManager.BATTERY_PROPERTY_CAPACITY)
        battery.text = SpannableStringBuilder().colored("Batt: ", Palette.YELLOW).append("$level%")
        torch.text = label(if (torchOn) "torch:on" else "torch:off")
        torch.contentDescription = if (torchOn) "Torch on" else "Torch off"
    }

    private fun openCamera() = guard {
        // The secure variant opens over the lock screen without unlocking.
        context.startActivity(
            Intent(MediaStore.INTENT_ACTION_STILL_IMAGE_CAMERA_SECURE).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK),
        )
    }

    private fun toggleTorch() = guard { torchId?.let { cameras.setTorchMode(it, !torchOn) } }

    /** Screen off. The phone is already locked here; SystemUI holds DEVICE_POWER for this hidden API. */
    private fun sleep() = guard {
        val power = context.getSystemService(PowerManager::class.java)
        PowerManager::class.java.getMethod("goToSleep", Long::class.javaPrimitiveType)
            .invoke(power, SystemClock.uptimeMillis())
    }

    private fun text(sp: Float, color: Int) = TextView(context).apply {
        typeface = font
        setTextSize(TypedValue.COMPLEX_UNIT_SP, sp)
        setTextColor(color)
        gravity = Gravity.CENTER
    }

    private fun onBorder(value: String, color: Int) = text(13f, color).apply {
        text = value
        setBackgroundColor(Palette.BLACK)
        setPadding(dp(4), 0, dp(4), 0)
    }

    private fun action(name: String, onClick: () -> Unit) = text(16f, Palette.WHITE).apply {
        text = label(name)
        contentDescription = name
        setPadding(dp(6), dp(12), dp(6), dp(12))
        setOnClickListener { onClick() }
    }

    private fun label(name: String) =
        SpannableStringBuilder().colored("[ ", Palette.YELLOW).append(name).colored(" ]", Palette.YELLOW)

    private fun SpannableStringBuilder.colored(value: String, color: Int) = apply {
        val start = length
        append(value)
        setSpan(ForegroundColorSpan(color), start, length, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE)
    }

    private fun spacer(heightDp: Int) = View(context).apply {
        layoutParams = LinearLayout.LayoutParams(0, dp(heightDp))
    }

    private fun dp(value: Int) = (value * resources.displayMetrics.density).toInt()

    /** Never let a failure here take SystemUI down. */
    private inline fun guard(block: () -> Unit) {
        try {
            block()
        } catch (t: Throwable) {
            XposedBridge.log("Lantern: lock screen: $t")
        }
    }

    private companion object {
        const val LANTERN = "com.lantern.android"
    }
}
