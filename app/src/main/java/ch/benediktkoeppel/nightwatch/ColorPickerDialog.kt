package ch.benediktkoeppel.nightwatch

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.drag
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.PointerInputScope
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp

@Composable
fun ColorPickerDialog(
    title: String,
    initial: Int,
    onDismiss: () -> Unit,
    onConfirm: (Int) -> Unit,
) {
    val start = initial.toHsv()
    var hue by rememberSaveable { mutableFloatStateOf(start[0]) }
    var saturation by rememberSaveable { mutableFloatStateOf(start[1]) }
    var value by rememberSaveable { mutableFloatStateOf(start[2]) }
    // The text is what gets saved, so that a typed hex value is kept exactly.
    var hex by rememberSaveable { mutableStateOf(initial.toHex()) }
    val color = parseHex(hex)

    fun picked() {
        hex = android.graphics.Color.HSVToColor(floatArrayOf(hue, saturation, value)).toHex()
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(title) },
        text = {
            Column(
                Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(16.dp),
            ) {
                SaturationValueArea(hue, saturation, value) { s, v ->
                    saturation = s
                    value = v
                    picked()
                }
                HueBar(hue) {
                    hue = it
                    picked()
                }
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(16.dp),
                ) {
                    Box(
                        Modifier
                            .size(48.dp)
                            .background(Color(color ?: initial), RoundedCornerShape(12.dp)),
                    )
                    OutlinedTextField(
                        value = hex,
                        onValueChange = { text ->
                            hex = text.take(7)
                            parseHex(hex)?.toHsv()?.let {
                                hue = it[0]
                                saturation = it[1]
                                value = it[2]
                            }
                        },
                        label = { Text(stringResource(R.string.hex)) },
                        isError = color == null,
                        singleLine = true,
                    )
                }
            }
        },
        confirmButton = {
            TextButton(onClick = { color?.let(onConfirm) }, enabled = color != null) {
                Text(stringResource(R.string.ok))
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text(stringResource(R.string.cancel)) }
        },
    )
}

@Composable
private fun SaturationValueArea(
    hue: Float,
    saturation: Float,
    value: Float,
    onChange: (Float, Float) -> Unit,
) {
    val currentOnChange by rememberUpdatedState(onChange)
    val label = stringResource(R.string.saturation_brightness)
    Canvas(
        Modifier
            .fillMaxWidth()
            .height(160.dp)
            .clip(RoundedCornerShape(12.dp))
            .semantics { contentDescription = label }
            .pointerInput(Unit) { trackTouch { x, y -> currentOnChange(x, 1 - y) } },
    ) {
        drawRect(Brush.horizontalGradient(listOf(Color.White, Color.hsv(hue, 1f, 1f))))
        drawRect(Brush.verticalGradient(listOf(Color.Transparent, Color.Black)))
        drawMarker(Offset(saturation * size.width, (1 - value) * size.height))
    }
}

@Composable
private fun HueBar(hue: Float, onChange: (Float) -> Unit) {
    val currentOnChange by rememberUpdatedState(onChange)
    val label = stringResource(R.string.hue)
    Canvas(
        Modifier
            .fillMaxWidth()
            .height(36.dp)
            .clip(RoundedCornerShape(12.dp))
            .semantics { contentDescription = label }
            .pointerInput(Unit) { trackTouch { x, _ -> currentOnChange(x * 360) } },
    ) {
        drawRect(Brush.horizontalGradient(List(7) { Color.hsv(it * 60f, 1f, 1f) }))
        drawMarker(Offset(hue / 360 * size.width, size.height / 2))
    }
}

private fun DrawScope.drawMarker(center: Offset) {
    drawCircle(Color.Black, 10.dp.toPx(), center, style = Stroke(4.dp.toPx()))
    drawCircle(Color.White, 10.dp.toPx(), center, style = Stroke(2.dp.toPx()))
}

/** Reports the touch position as fractions of the size, from the first touch and while dragging. */
private suspend fun PointerInputScope.trackTouch(onTouch: (Float, Float) -> Unit) {
    fun report(position: Offset) = onTouch(
        (position.x / size.width).coerceIn(0f, 1f),
        (position.y / size.height).coerceIn(0f, 1f),
    )
    awaitEachGesture {
        val down = awaitFirstDown()
        down.consume()
        report(down.position)
        drag(down.id) {
            it.consume()
            report(it.position)
        }
    }
}

private fun Int.toHsv() = FloatArray(3).also { android.graphics.Color.colorToHSV(this, it) }
