package com.example.savio4

import android.annotation.SuppressLint
import android.location.Location
import android.location.LocationListener
import android.location.LocationManager
import android.os.Build
import android.os.Looper

// Lokacija iz svih izvora odjednom, po uzoru na Vatrogasci GPS:
//  - GPS      : precizan napolju, slab u zgradi
//  - NETWORK  : Wi-Fi i bazne stanice, radi u zgradi
//  - PASSIVE  : besplatno preuzima lokacije koje traže druge aplikacije
//  - FUSED    : Androidov spojeni izvor (Android 12+), najbolji u zatvorenom
// Pozivalac mora pre poziva proveriti dozvolu ACCESS_FINE_LOCATION.
object LocationSources {

    // Koliko dugo bez GPS fiksa pre nego što prihvatimo mrežnu/fused lokaciju umesto GPS-a
    const val GPS_PREFERENCE_MS = 20_000L

    @SuppressLint("MissingPermission")
    fun register(
        lm: LocationManager,
        listener: LocationListener,
        looper: Looper,
        intervalMs: Long = 5_000L
    ) {
        try { lm.requestLocationUpdates(LocationManager.GPS_PROVIDER, intervalMs, 0f, listener, looper) } catch (_: Exception) {}
        try { lm.requestLocationUpdates(LocationManager.NETWORK_PROVIDER, intervalMs * 2, 0f, listener, looper) } catch (_: Exception) {}
        try { lm.requestLocationUpdates(LocationManager.PASSIVE_PROVIDER, 0L, 0f, listener, looper) } catch (_: Exception) {}
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            try { lm.requestLocationUpdates(LocationManager.FUSED_PROVIDER, intervalMs, 0f, listener, looper) } catch (_: Exception) {}
        }
    }

    // Za jednokratno traženje (prva SOS lokacija): svi izvori koji su uključeni
    fun singleUpdateProviders(lm: LocationManager): List<String> {
        val list = mutableListOf(LocationManager.GPS_PROVIDER, LocationManager.NETWORK_PROVIDER)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) list.add(LocationManager.FUSED_PROVIDER)
        return list.filter { p -> try { lm.isProviderEnabled(p) } catch (_: Exception) { false } }
    }

    // Najnovija poznata lokacija iz svih izvora (ranije: GPS je uvek imao prednost, čak i kad je star satima)
    @SuppressLint("MissingPermission")
    fun freshestLastKnown(lm: LocationManager): Location? {
        val providers = mutableListOf(
            LocationManager.GPS_PROVIDER, LocationManager.NETWORK_PROVIDER, LocationManager.PASSIVE_PROVIDER
        )
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) providers.add(LocationManager.FUSED_PROVIDER)
        return providers
            .mapNotNull { p -> try { lm.getLastKnownLocation(p) } catch (_: Exception) { null } }
            .maxByOrNull { it.time }
    }

    // Da li novu lokaciju treba prihvatiti. GPS se uvek prihvata; ostali izvori samo ako
    // GPS ćuti duže od GPS_PREFERENCE_MS (u zgradi) — isto pravilo kao u Vatrogasci GPS.
    fun shouldAccept(location: Location, lastGpsFixMs: Long, nowMs: Long = System.currentTimeMillis()): Boolean {
        if (location.provider == LocationManager.GPS_PROVIDER) return true
        return nowMs - lastGpsFixMs > GPS_PREFERENCE_MS
    }
}
