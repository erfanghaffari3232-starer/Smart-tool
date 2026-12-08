package com.smarttools.app

import android.content.Context
import android.content.Intent
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import android.os.BatteryManager
import android.os.Bundle
import android.os.StatFs
import android.provider.Settings
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import java.util.Locale

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { SmartToolsApp() }
    }
}

@Composable
fun SmartToolsApp() {
    val context = LocalContext.current
    var dark by remember { mutableStateOf(false) }
    var persian by remember { mutableStateOf(true) }
    var refresh by remember { mutableIntStateOf(0) }
    val storage = remember(refresh) { storageInfo() }
    val memory = remember(refresh) { memoryInfo(context) }
    val battery = remember(refresh) { batteryInfo(context) }
    val network = remember(refresh) { networkInfo(context) }
    val title = if (persian) "ابزارهای هوشمند" else "Smart Tools"

    MaterialTheme(colorScheme = if (dark) darkColorScheme() else lightColorScheme()) {
        Scaffold { padding ->
            Column(
                Modifier.fillMaxSize().padding(padding).verticalScroll(rememberScrollState()).padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(title, style = MaterialTheme.typography.headlineMedium)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedButton(onClick = { persian = !persian }) {
                        Text(if (persian) "فارسی" else "English")
                    }
                    OutlinedButton(onClick = { dark = !dark }) {
                        Text(if (dark) (if (persian) "تم روشن" else "Light theme") else (if (persian) "تم تیره" else "Dark theme"))
                    }
                    OutlinedButton(onClick = { refresh++ }) {
                        Text(if (persian) "به‌روزرسانی" else "Refresh")
                    }
                }
                InfoCard(if (persian) "فضای ذخیره‌سازی" else "Storage", storage)
                InfoCard(if (persian) "حافظه RAM" else "Memory", memory)
                InfoCard(if (persian) "باتری" else "Battery", battery)
                InfoCard(if (persian) "شبکه" else "Network", network)
                Button(onClick = {
                    context.cacheDir.listFiles()?.forEach { it.deleteRecursively() }
                    refresh++
                }, modifier = Modifier.fillMaxWidth()) {
                    Text(if (persian) "پاک‌سازی حافظه موقت برنامه" else "Clear app cache")
                }
                OutlinedButton(onClick = {
                    openSettings(context, Settings.ACTION_APPLICATION_SETTINGS)
                }, modifier = Modifier.fillMaxWidth()) {
                    Text(if (persian) "مدیریت برنامه‌ها" else "App management")
                }
                OutlinedButton(onClick = {
                    openSettings(context, Settings.ACTION_INTERNAL_STORAGE_SETTINGS)
                }, modifier = Modifier.fillMaxWidth()) {
                    Text(if (persian) "تنظیمات حافظه" else "Storage settings")
                }
                OutlinedButton(onClick = {
                    openSettings(context, Settings.ACTION_WIFI_SETTINGS)
                }, modifier = Modifier.fillMaxWidth()) {
                    Text(if (persian) "تنظیمات Wi-Fi" else "Wi-Fi settings")
                }
                Text(
                    if (persian) "توجه: اندروید اجازه پاک‌کردن حافظه خصوصی سایر برنامه‌ها را بدون دسترسی ویژه نمی‌دهد."
                    else "Note: Android does not allow clearing other apps' private cache without privileged access.",
                    style = MaterialTheme.typography.bodySmall
                )
            }
        }
    }
}

@Composable
private fun InfoCard(label: String, value: String) {
    ElevatedCard(Modifier.fillMaxWidth()) {
        Column(Modifier.padding(16.dp)) {
            Text(label, style = MaterialTheme.typography.titleMedium)
            Text(value, style = MaterialTheme.typography.bodyLarge)
        }
    }
}

private fun storageInfo(): String {
    val stat = StatFs(android.os.Environment.getDataDirectory().path)
    val total = stat.totalBytes / (1024.0 * 1024 * 1024)
    val free = stat.availableBytes / (1024.0 * 1024 * 1024)
    return String.format(Locale.US, "%.1f GB free / %.1f GB total", free, total)
}

private fun memoryInfo(context: Context): String {
    val manager = context.getSystemService(Context.ACTIVITY_SERVICE) as android.app.ActivityManager
    val info = android.app.ActivityManager.MemoryInfo()
    manager.getMemoryInfo(info)
    val total = info.totalMem / (1024.0 * 1024 * 1024)
    val available = info.availMem / (1024.0 * 1024 * 1024)
    return String.format(Locale.US, "%.1f GB available / %.1f GB total", available, total)
}

private fun batteryInfo(context: Context): String {
    val manager = context.getSystemService(Context.BATTERY_SERVICE) as BatteryManager
    return "${manager.getIntProperty(BatteryManager.BATTERY_PROPERTY_CAPACITY)}%"
}

private fun networkInfo(context: Context): String {
    val manager = context.getSystemService(Context.CONNECTIVITY_SERVICE) as ConnectivityManager
    val network = manager.activeNetwork ?: return "Offline"
    val caps = manager.getNetworkCapabilities(network) ?: return "Offline"
    return when {
        caps.hasTransport(NetworkCapabilities.TRANSPORT_WIFI) -> "Wi-Fi"
        caps.hasTransport(NetworkCapabilities.TRANSPORT_CELLULAR) -> "Mobile data"
        caps.hasTransport(NetworkCapabilities.TRANSPORT_ETHERNET) -> "Ethernet"
        else -> "Connected"
    }
}

private fun openSettings(context: Context, action: String) {
    runCatching { context.startActivity(Intent(action).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)) }
}
