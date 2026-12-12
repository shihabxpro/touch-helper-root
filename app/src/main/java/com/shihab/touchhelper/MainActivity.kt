package com.shihab.touchhelper

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.provider.Settings
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Bluetooth
import androidx.compose.material.icons.rounded.Brightness6
import androidx.compose.material.icons.rounded.DisplaySettings
import androidx.compose.material.icons.rounded.Layers
import androidx.compose.material.icons.rounded.Notifications
import androidx.compose.material.icons.rounded.OpenInNew
import androidx.compose.material.icons.rounded.PowerSettingsNew
import androidx.compose.material.icons.rounded.ScreenRotation
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material.icons.rounded.Wifi
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val colors = darkColorScheme(
                primary = Color(0xFF8CC8FF),
                onPrimary = Color(0xFF06263F),
                secondaryContainer = Color(0xFF233140),
                onSecondaryContainer = Color(0xFFD8E7F7),
                surface = Color(0xFF101216),
                background = Color(0xFF101216),
                onSurface = Color(0xFFECEFF3),
                onBackground = Color(0xFFECEFF3)
            )
            MaterialTheme(colorScheme = colors) {
                Surface(modifier = Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
                    ControlScreen(
                        onStartOverlay = { startOverlay() },
                        onStopOverlay = { stopOverlay() },
                        onRequestOverlayPermission = { requestOverlayPermission() },
                        hasOverlayPermission = { Settings.canDrawOverlays(this) }
                    )
                }
            }
        }
    }

    private fun startOverlay() {
        if (!Settings.canDrawOverlays(this)) {
            requestOverlayPermission()
            Toast.makeText(this, "Overlay permission দিন, তারপর আবার চালু করুন", Toast.LENGTH_LONG).show()
            return
        }
        val intent = Intent(this, OverlayService::class.java).setAction(OverlayService.ACTION_SHOW)
        startForegroundService(intent)
        Toast.makeText(this, "Floating control চালু হয়েছে", Toast.LENGTH_SHORT).show()
    }

    private fun stopOverlay() {
        val intent = Intent(this, OverlayService::class.java).setAction(OverlayService.ACTION_HIDE)
        startService(intent)
    }

    private fun requestOverlayPermission() {
        val intent = Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION, Uri.parse("package:$packageName"))
        startActivity(intent)
    }
}

@Composable
private fun ControlScreen(
    onStartOverlay: () -> Unit,
    onStopOverlay: () -> Unit,
    onRequestOverlayPermission: () -> Unit,
    hasOverlayPermission: () -> Boolean
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var status by remember { mutableStateOf("প্রস্তুত") }
    var brightness by remember { mutableStateOf<Int?>(null) }
    var overlayGranted by remember { mutableStateOf(hasOverlayPermission()) }

    fun refresh() {
        scope.launch {
            brightness = RootActions.getBrightness()
            overlayGranted = hasOverlayPermission()
        }
    }

    LaunchedEffect(Unit) { refresh() }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 24.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Spacer(Modifier.height(8.dp))
        Text("Touch Helper", fontSize = 32.sp, fontWeight = FontWeight.SemiBold)
        Text(
            "উপরের স্ক্রিনের টাচ কাজ না করলেও ফোন চালানোর কন্ট্রোল।",
            color = Color(0xFFB7C0CA),
            fontSize = 15.sp
        )

        StatusCard(status = status, brightness = brightness, overlayGranted = overlayGranted, onRefresh = { refresh() })

        SectionLabel("ফ্লোটিং কন্ট্রোল")
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
            Button(
                onClick = {
                    onStartOverlay()
                    status = "Floating control চালু করা হয়েছে"
                    refresh()
                },
                modifier = Modifier.weight(1f).height(54.dp),
                shape = RoundedCornerShape(16.dp)
            ) {
                Icon(Icons.Rounded.Layers, contentDescription = null)
                Spacer(Modifier.size(8.dp))
                Text("চালু করুন")
            }
            OutlinedButton(
                onClick = {
                    onStopOverlay()
                    status = "Floating control বন্ধ করা হয়েছে"
                },
                modifier = Modifier.weight(1f).height(54.dp),
                shape = RoundedCornerShape(16.dp)
            ) {
                Icon(Icons.Rounded.PowerSettingsNew, contentDescription = null)
                Spacer(Modifier.size(8.dp))
                Text("বন্ধ করুন")
            }
        }
        if (!overlayGranted) {
            FilledTonalButton(
                onClick = {
                    onRequestOverlayPermission()
                    status = "Overlay permission পেজ খোলা হয়েছে"
                },
                modifier = Modifier.fillMaxWidth().height(50.dp),
                shape = RoundedCornerShape(14.dp)
            ) {
                Icon(Icons.Rounded.OpenInNew, contentDescription = null)
                Spacer(Modifier.size(8.dp))
                Text("Overlay permission দিন")
            }
        }

        SectionLabel("ব্রাইটনেস")
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
            ActionTile("কমান", Icons.Rounded.Brightness6, Modifier.weight(1f)) {
                scope.launch {
                    val r = RootActions.changeBrightness(-25)
                    status = if (r.ok) "ব্রাইটনেস: ${r.output}" else "ব্যর্থ: ${r.error}"
                    brightness = RootActions.getBrightness()
                }
            }
            ActionTile("বাড়ান", Icons.Rounded.Brightness6, Modifier.weight(1f)) {
                scope.launch {
                    val r = RootActions.changeBrightness(25)
                    status = if (r.ok) "ব্রাইটনেস: ${r.output}" else "ব্যর্থ: ${r.error}"
                    brightness = RootActions.getBrightness()
                }
            }
        }

        SectionLabel("প্যানেল")
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
            ActionTile("Quick Settings", Icons.Rounded.Tune, Modifier.weight(1f)) {
                scope.launch { status = resultText("Quick Settings খোলা হয়েছে", RootActions.expandQuickSettings()) }
            }
            ActionTile("Notification", Icons.Rounded.Notifications, Modifier.weight(1f)) {
                scope.launch { status = resultText("Notification খোলা হয়েছে", RootActions.expandNotifications()) }
            }
        }

        SectionLabel("সেটিংস শর্টকাট")
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
            ActionTile("Display", Icons.Rounded.DisplaySettings, Modifier.weight(1f)) { openSettings(context, Settings.ACTION_DISPLAY_SETTINGS) }
            ActionTile("Wi-Fi", Icons.Rounded.Wifi, Modifier.weight(1f)) { openSettings(context, Settings.ACTION_WIFI_SETTINGS) }
        }
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
            ActionTile("Bluetooth", Icons.Rounded.Bluetooth, Modifier.weight(1f)) { openSettings(context, Settings.ACTION_BLUETOOTH_SETTINGS) }
            ActionTile("সব সেটিংস", Icons.Rounded.Settings, Modifier.weight(1f)) { openSettings(context, Settings.ACTION_SETTINGS) }
        }
        ActionTile("অটো-রোটেশন অন/অফ", Icons.Rounded.ScreenRotation, Modifier.fillMaxWidth()) {
            scope.launch {
                val r = RootActions.toggleAutoRotate()
                status = if (r.ok) "অটো-রোটেশন: ${if (r.output == "on") "চালু" else "বন্ধ"}" else "ব্যর্থ: ${r.error}"
            }
        }

        Text(
            "Root permission লাগবে। Floating bubble টেনে সরাতে পারবেন; ট্যাপ করলে প্যানেল খুলবে।",
            color = Color(0xFF8F98A3),
            fontSize = 13.sp,
            modifier = Modifier.padding(top = 6.dp, bottom = 20.dp)
        )
    }
}

@Composable
private fun StatusCard(status: String, brightness: Int?, overlayGranted: Boolean, onRefresh: () -> Unit) {
    Card(
        colors = CardDefaults.cardColors(containerColor = Color(0xFF181C22)),
        shape = RoundedCornerShape(20.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text("অবস্থা", color = Color(0xFF9FB2C8), fontSize = 13.sp)
            Text(status, fontSize = 16.sp, fontWeight = FontWeight.Medium)
            Text("ব্রাইটনেস: ${brightness?.toString() ?: "জানা নেই"}", color = Color(0xFFB7C0CA))
            Text("Overlay permission: ${if (overlayGranted) "আছে" else "নেই"}", color = Color(0xFFB7C0CA))
            FilledTonalButton(onClick = onRefresh, shape = RoundedCornerShape(12.dp)) { Text("রিফ্রেশ") }
        }
    }
}

@Composable
private fun SectionLabel(text: String) {
    Text(text, color = Color(0xFF9FB2C8), fontSize = 13.sp, fontWeight = FontWeight.Medium)
}

@Composable
private fun ActionTile(label: String, icon: ImageVector, modifier: Modifier = Modifier, onClick: () -> Unit) {
    FilledTonalButton(
        onClick = onClick,
        modifier = modifier.height(64.dp),
        shape = RoundedCornerShape(18.dp),
        colors = ButtonDefaults.filledTonalButtonColors(
            containerColor = Color(0xFF1E2732),
            contentColor = Color(0xFFEAF1F8)
        )
    ) {
        Box(modifier = Modifier.fillMaxWidth()) {
            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.align(Alignment.CenterStart)) {
                Icon(icon, contentDescription = null, modifier = Modifier.size(20.dp))
                Spacer(Modifier.size(10.dp))
                Text(label, fontSize = 15.sp)
            }
        }
    }
}

private fun resultText(success: String, r: RootActions.Result): String = if (r.ok) success else "ব্যর্থ: ${r.error}"

private fun openSettings(context: android.content.Context, action: String) {
    try {
        context.startActivity(Intent(action).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
    } catch (e: Exception) {
        Toast.makeText(context, "খোলা যায়নি: ${e.message}", Toast.LENGTH_SHORT).show()
    }
}
