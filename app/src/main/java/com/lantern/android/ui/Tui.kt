package com.lantern.android.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.lantern.android.ui.theme.Black
import com.lantern.android.ui.theme.Border
import com.lantern.android.ui.theme.LanternTheme
import com.lantern.android.ui.theme.White
import com.lantern.android.ui.theme.Yellow
import kotlinx.coroutines.delay
import java.util.Date

// Terminal-style building blocks shared by the launcher and the lock cover.

@Composable
fun InfoLine(label: String, value: String, modifier: Modifier = Modifier) {
    Text(
        buildAnnotatedString {
            withStyle(SpanStyle(color = Yellow)) { append("$label: ") }
            append(value)
        },
        fontSize = 13.sp,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
        modifier = modifier,
    )
}

/** 1dp bordered box with an optional title cut into the top edge and a footer cut into the bottom edge. */
@Composable
fun Panel(
    modifier: Modifier = Modifier,
    title: String? = null,
    titleColor: Color = White,
    fillHeight: Boolean = false,
    footer: (@Composable () -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit,
) {
    // The title and footer are text sitting on the border, so with a larger font they grow
    // past it; scale the border inset and the content's clearance with them.
    val scale = LocalDensity.current.fontScale.coerceAtLeast(1f)
    Box(modifier.fillMaxWidth()) {
        Column(
            Modifier
                .fillMaxWidth()
                .then(if (fillHeight) Modifier.fillMaxHeight() else Modifier)
                .padding(vertical = 8.dp * scale)
                .border(1.dp, Border)
                .padding(horizontal = 12.dp, vertical = 12.dp * scale),
            content = content,
        )
        if (title != null) {
            Text(
                "│$title│",
                color = titleColor,
                fontSize = 13.sp,
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .background(Black)
                    // Read as the name, not the box-drawing bars.
                    .semantics { contentDescription = title; heading() },
            )
        }
        if (footer != null) {
            Box(Modifier.align(Alignment.BottomCenter).background(Black)) { footer() }
        }
    }
}

/** A key hint like `[Tab→ Apps]`; with [onClick] it can also be tapped. */
class Hint(val key: String, val label: String, val onClick: (() -> Unit)? = null)

@Composable
fun Hints(hints: List<Hint>) {
    Row(horizontalArrangement = Arrangement.Center) {
        hints.forEach { hint ->
            Text(
                buildAnnotatedString {
                    withStyle(SpanStyle(color = Yellow)) { append("[${hint.key}→ ") }
                    append(hint.label)
                    withStyle(SpanStyle(color = Yellow)) { append("]") }
                },
                fontSize = 12.sp,
                modifier = Modifier
                    .then(
                        hint.onClick?.let { Modifier.clickable(role = Role.Button, onClick = it) } ?: Modifier,
                    )
                    .semantics { contentDescription = "${hint.key}: ${hint.label}" }
                    .padding(horizontal = 3.dp),
            )
        }
    }
}

/** Current time, updated on each minute boundary. */
@Composable
fun rememberMinuteClock(): Date {
    val now by produceState(Date()) {
        while (true) {
            value = Date()
            delay(60_000 - System.currentTimeMillis() % 60_000)
        }
    }
    return now
}

@Preview(name = "Panel", showBackground = true, backgroundColor = 0xFF000000, widthDp = 360)
@Preview(name = "Panel, font 1.3", showBackground = true, backgroundColor = 0xFF000000, widthDp = 360, fontScale = 1.3f)
@Composable
private fun PanelPreview() {
    LanternTheme {
        Panel(title = "Info", footer = { Hints(listOf(Hint("tap", "Open"), Hint("Tab", "Apps") {})) }) {
            InfoLine("Time", "02:51")
            InfoLine("Date", "Wed 16 Dec")
        }
    }
}
