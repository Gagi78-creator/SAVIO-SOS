package com.example.savio4

import android.Manifest
import android.app.NotificationManager
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.location.LocationManager
import android.net.Uri
import android.os.Build
import android.os.PowerManager
import android.provider.Settings
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat

// "Priprema telefona" — po uzoru na Vatrogasci GPS.
// Jedno mesto koje zna da li je telefon spreman za SOS; koriste ga
// OnboardingActivity (spisak ✅/❌) i MainActivity (crveni baner ako nešto fali).
object PhoneReadiness {

    enum class Item { LOCATION, LOCATION_ALWAYS, SMS, NOTIFICATIONS, FULL_SCREEN, BATTERY, GPS_ON, VENDOR }

    private const val PREFS = "savio_prefs"
    private const val KEY_VENDOR_DONE = "vendorSetupConfirmed"

    fun granted(ctx: Context, permission: String): Boolean =
        ContextCompat.checkSelfPermission(ctx, permission) == PackageManager.PERMISSION_GRANTED

    fun isOk(ctx: Context, item: Item): Boolean = when (item) {
        Item.LOCATION -> granted(ctx, Manifest.permission.ACCESS_FINE_LOCATION)
        Item.LOCATION_ALWAYS ->
            Build.VERSION.SDK_INT < Build.VERSION_CODES.Q ||
                granted(ctx, Manifest.permission.ACCESS_BACKGROUND_LOCATION)
        Item.SMS -> granted(ctx, Manifest.permission.SEND_SMS)
        Item.NOTIFICATIONS ->
            (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU ||
                granted(ctx, Manifest.permission.POST_NOTIFICATIONS)) &&
                NotificationManagerCompat.from(ctx).areNotificationsEnabled()
        Item.FULL_SCREEN ->
            Build.VERSION.SDK_INT < 34 ||
                (ctx.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager).canUseFullScreenIntent()
        Item.BATTERY ->
            (ctx.getSystemService(Context.POWER_SERVICE) as PowerManager).isIgnoringBatteryOptimizations(ctx.packageName)
        Item.GPS_ON -> try {
            (ctx.getSystemService(Context.LOCATION_SERVICE) as LocationManager)
                .isProviderEnabled(LocationManager.GPS_PROVIDER)
        } catch (_: Exception) { false }
        Item.VENDOR ->
            vendorKind().isEmpty() || ctx.getSharedPreferences(PREFS, Context.MODE_PRIVATE).getBoolean(KEY_VENDOR_DONE, false)
    }

    // Stavke koje se prikazuju na ovom telefonu (npr. "proizvođač" samo za Huawei/Xiaomi/Samsung/Oppo)
    fun visibleItems(): List<Item> = Item.values().filter { item ->
        when (item) {
            Item.LOCATION_ALWAYS -> Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q
            Item.FULL_SCREEN -> Build.VERSION.SDK_INT >= 34
            Item.VENDOR -> vendorKind().isNotEmpty()
            else -> true
        }
    }

    fun missing(ctx: Context): List<Item> = visibleItems().filter { !isOk(ctx, it) }

    fun allOk(ctx: Context): Boolean = missing(ctx).isEmpty()

    fun confirmVendorSetup(ctx: Context) {
        ctx.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit().putBoolean(KEY_VENDOR_DONE, true).apply()
    }

    // ─── PROIZVOĐAČ ─── (isti spisak kao u Vatrogasci GPS)
    fun vendorKind(): String {
        val m = (Build.MANUFACTURER ?: "").lowercase()
        return when {
            m.contains("huawei") || m.contains("honor") -> "huawei"
            m.contains("xiaomi") || m.contains("redmi") || m.contains("poco") -> "xiaomi"
            m.contains("samsung") -> "samsung"
            m.contains("oppo") || m.contains("realme") || m.contains("oneplus") || m.contains("vivo") -> "oppo"
            else -> ""
        }
    }

    // ─── OTVARANJE PODEŠAVANJA ───
    fun openAppSettings(ctx: Context) {
        try {
            ctx.startActivity(Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS, Uri.parse("package:${ctx.packageName}")))
        } catch (_: Exception) {}
    }

    fun openNotificationSettings(ctx: Context) {
        try {
            ctx.startActivity(Intent(Settings.ACTION_APP_NOTIFICATION_SETTINGS).putExtra(Settings.EXTRA_APP_PACKAGE, ctx.packageName))
        } catch (_: Exception) {
            openAppSettings(ctx)
        }
    }

    fun openFullScreenSettings(ctx: Context) {
        try {
            ctx.startActivity(Intent("android.settings.MANAGE_APP_USE_FULL_SCREEN_INTENT", Uri.parse("package:${ctx.packageName}")))
        } catch (_: Exception) {
            openNotificationSettings(ctx)
        }
    }

    fun openBatterySettings(ctx: Context) {
        try {
            ctx.startActivity(Intent(Settings.ACTION_REQUEST_IGNORE_BATTERY_OPTIMIZATIONS, Uri.parse("package:${ctx.packageName}")))
        } catch (_: Exception) {
            try {
                ctx.startActivity(Intent(Settings.ACTION_IGNORE_BATTERY_OPTIMIZATION_SETTINGS))
            } catch (_: Exception) {
                openAppSettings(ctx)
            }
        }
    }

    fun openLocationSourceSettings(ctx: Context) {
        try {
            ctx.startActivity(Intent(Settings.ACTION_LOCATION_SOURCE_SETTINGS))
        } catch (_: Exception) {}
    }

    fun openVendorSettings(ctx: Context) {
        val comps = when (vendorKind()) {
            "huawei" -> listOf(
                ComponentName("com.huawei.systemmanager", "com.huawei.systemmanager.startupmgr.ui.StartupNormalAppListActivity"),
                ComponentName("com.huawei.systemmanager", "com.huawei.systemmanager.appcontrol.activity.StartupAppControlActivity"),
                ComponentName("com.huawei.systemmanager", "com.huawei.systemmanager.optimize.process.ProtectActivity"))
            "xiaomi" -> listOf(ComponentName("com.miui.securitycenter", "com.miui.permcenter.autostart.AutoStartManagementActivity"))
            "samsung" -> listOf(ComponentName("com.samsung.android.lool", "com.samsung.android.sm.battery.ui.BatteryActivity"))
            else -> listOf()
        }
        for (c in comps) {
            try {
                ctx.startActivity(Intent().setComponent(c))
                return
            } catch (_: Exception) {}
        }
        openAppSettings(ctx)
    }
}
