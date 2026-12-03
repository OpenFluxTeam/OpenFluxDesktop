package io.openflux.desktop

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.hoverable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsHoveredAsState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.window.WindowDraggableArea
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.WindowPlacement
import androidx.compose.ui.window.WindowScope
import androidx.compose.ui.window.WindowState
import io.openflux.app.theme.AppTheme

@Composable
internal fun WindowScope.WindowTitleBar(state: WindowState, onClose: () -> Unit) {
    val colors = AppTheme.colors
    val maximized = state.placement != WindowPlacement.Floating
    val toggleMaximized = {
        state.placement = if (maximized) WindowPlacement.Floating else WindowPlacement.Maximized
    }
    Row(
        Modifier.fillMaxWidth().height(32.dp)
            .background(colors.sidebar)
            .drawBehind { drawLine(colors.border, Offset(0f, size.height - 0.5f), Offset(size.width, size.height - 0.5f)) },
    ) {
        Box(
            Modifier.weight(1f).fillMaxHeight().pointerInput(maximized) {
                detectTapGestures(onDoubleTap = { toggleMaximized() })
            },
        ) {
            if (!maximized) WindowDraggableArea(Modifier.fillMaxSize())
        }
        CaptionButton(CaptionAction.Minimize) { state.isMinimized = true }
        CaptionButton(if (maximized) CaptionAction.Restore else CaptionAction.Maximize, toggleMaximized)
        CaptionButton(CaptionAction.Close, onClose)
    }
}

private enum class CaptionAction(val label: String) {
    Minimize("Свернуть окно"),
    Maximize("Развернуть окно"),
    Restore("Восстановить размер окна"),
    Close("Закрыть окно"),
}

@Composable
private fun CaptionButton(action: CaptionAction, onClick: () -> Unit) {
    val colors = AppTheme.colors
    val interaction = remember { MutableInteractionSource() }
    val hovered by interaction.collectIsHoveredAsState()
    val closing = hovered && action == CaptionAction.Close
    val background = when {
        closing -> colors.danger
        hovered -> colors.surfaceHigh
        else -> Color.Transparent
    }
    val foreground = if (closing) colors.background else colors.textSecondary
    Box(
        Modifier.width(44.dp).fillMaxHeight()
            .background(background)
            .hoverable(interaction)
            .clickable(interactionSource = interaction, indication = androidx.compose.foundation.LocalIndication.current, role = Role.Button, onClick = onClick)
            .semantics { contentDescription = action.label },
        contentAlignment = Alignment.Center,
    ) {
        Canvas(Modifier.size(12.dp)) {
            val stroke = 1.25.dp.toPx()
            val edge = stroke / 2
            val end = size.width - edge
            when (action) {
                CaptionAction.Minimize -> drawLine(foreground, Offset(edge, center.y), Offset(end, center.y), stroke)
                CaptionAction.Maximize -> drawRect(foreground, Offset(edge, edge), Size(end - edge, end - edge), style = Stroke(stroke))
                CaptionAction.Restore -> {
                    val inset = 3.dp.toPx()
                    val side = end - edge - inset
                    drawRect(foreground, Offset(edge, edge + inset), Size(side, side), style = Stroke(stroke))
                    drawLine(foreground, Offset(edge + inset, edge), Offset(end, edge), stroke)
                    drawLine(foreground, Offset(end, edge), Offset(end, end - inset), stroke)
                }
                CaptionAction.Close -> {
                    drawLine(foreground, Offset(edge, edge), Offset(end, end), stroke)
                    drawLine(foreground, Offset(end, edge), Offset(edge, end), stroke)
                }
            }
        }
    }
}
