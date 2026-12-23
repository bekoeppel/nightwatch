package ch.benediktkoeppel.nightwatch

import android.content.ActivityNotFoundException
import android.content.Intent
import android.os.Bundle
import android.provider.Settings
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ListItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Slider
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView

class SettingsActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val transparent = android.graphics.Color.TRANSPARENT
        enableEdgeToEdge(SystemBarStyle.dark(transparent), SystemBarStyle.dark(transparent))
        val prefs = Prefs(this)
        setContent {
            // Always dark, since this is mostly opened in a dark room.
            MaterialTheme(colorScheme = NightColors) {
                SettingsScreen(prefs, onBack = ::finish, onScreensaver = ::openScreensaverSettings)
            }
        }
    }

    private fun openScreensaverSettings() {
        try {
            startActivity(Intent(Settings.ACTION_DREAM_SETTINGS))
        } catch (_: ActivityNotFoundException) {
            startActivity(Intent(Settings.ACTION_DISPLAY_SETTINGS))
        }
    }
}

private val NightColors = darkColorScheme(
    primary = Color(0xFFFFB4A8),
    onPrimary = Color(0xFF690100),
    secondaryContainer = Color(0xFF442925),
    background = Color.Black,
    surface = Color.Black,
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun SettingsScreen(prefs: Prefs, onBack: () -> Unit, onScreensaver: () -> Unit) {
    var textColor by remember { mutableIntStateOf(prefs.textColor) }
    var backgroundColor by remember { mutableIntStateOf(prefs.backgroundColor) }
    var font by remember { mutableStateOf(prefs.font) }
    var brightness by remember { mutableFloatStateOf(prefs.brightness) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(stringResource(R.string.settings)) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(painterResource(R.drawable.ic_back), stringResource(R.string.back))
                    }
                },
            )
        },
    ) { insets ->
        Box(
            Modifier.fillMaxWidth().verticalScroll(rememberScrollState()).padding(insets),
            contentAlignment = Alignment.TopCenter,
        ) {
            Column(Modifier.widthIn(max = 560.dp)) {
                AndroidView(
                    factory = { ClockView(it) },
                    modifier = Modifier
                        .padding(16.dp)
                        .fillMaxWidth()
                        .aspectRatio(2f)
                        .clip(RoundedCornerShape(16.dp))
                        .border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(16.dp)),
                    update = {
                        // Read here, so that a change redraws the preview from the saved settings.
                        @Suppress("UNUSED_EXPRESSION")
                        Triple(textColor, backgroundColor, font)
                        it.invalidate()
                    },
                )
                ColorSetting(stringResource(R.string.text_color), textColor) {
                    prefs.textColor = it
                    textColor = it
                }
                ColorSetting(stringResource(R.string.background_color), backgroundColor) {
                    prefs.backgroundColor = it
                    backgroundColor = it
                }
                FontSetting(font) {
                    prefs.font = it
                    font = it
                }
                val brightnessLabel = stringResource(R.string.brightness)
                ListItem(
                    headlineContent = { Text(brightnessLabel) },
                    supportingContent = {
                        Column {
                            Text(stringResource(R.string.brightness_hint))
                            Slider(
                                value = brightness,
                                onValueChange = { brightness = it },
                                onValueChangeFinished = { prefs.brightness = brightness },
                                modifier = Modifier.semantics { contentDescription = brightnessLabel },
                            )
                        }
                    },
                )
                ListItem(
                    headlineContent = { Text(stringResource(R.string.screensaver)) },
                    supportingContent = { Text(stringResource(R.string.screensaver_hint)) },
                    modifier = Modifier.clickable(onClick = onScreensaver),
                )
            }
        }
    }
}

@Composable
private fun FontSetting(font: ClockFont, onChange: (ClockFont) -> Unit) {
    var open by rememberSaveable { mutableStateOf(false) }
    ListItem(
        headlineContent = { Text(stringResource(R.string.font)) },
        supportingContent = { Text(stringResource(font.label)) },
        modifier = Modifier.clickable { open = true },
    )
    if (!open) return
    AlertDialog(
        onDismissRequest = { open = false },
        title = { Text(stringResource(R.string.font)) },
        text = {
            Column(Modifier.verticalScroll(rememberScrollState()).selectableGroup()) {
                ClockFont.entries.forEach { option ->
                    Row(
                        Modifier
                            .fillMaxWidth()
                            .heightIn(min = 52.dp)
                            .selectable(selected = option == font, role = Role.RadioButton) {
                                onChange(option)
                                open = false
                            },
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        RadioButton(selected = option == font, onClick = null)
                        Text(
                            stringResource(option.label),
                            Modifier.padding(start = 16.dp).weight(1f),
                            style = MaterialTheme.typography.bodyLarge,
                        )
                        Text("12:34", fontFamily = FontFamily(option.typeface), fontSize = 28.sp)
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = { open = false }) { Text(stringResource(R.string.cancel)) }
        },
    )
}

@Composable
private fun ColorSetting(label: String, color: Int, onChange: (Int) -> Unit) {
    var open by rememberSaveable { mutableStateOf(false) }
    ListItem(
        headlineContent = { Text(label) },
        supportingContent = { Text(color.toHex()) },
        trailingContent = {
            Box(
                Modifier
                    .size(40.dp)
                    .background(Color(color), CircleShape)
                    .border(1.dp, MaterialTheme.colorScheme.outline, CircleShape),
            )
        },
        modifier = Modifier.clickable { open = true },
    )
    if (open) {
        ColorPickerDialog(
            title = label,
            initial = color,
            onDismiss = { open = false },
            onConfirm = {
                onChange(it)
                open = false
            },
        )
    }
}
