package com.example.savio4

import android.location.Location
import android.location.LocationManager
import android.os.SystemClock

// Opis kvaliteta lokacije za SOS SMS: preciznost, izvor i starost.
// Spasilac iz ovoga vidi da li je lokacija sveža i koliko joj može verovati.
object LocationText {

    // Lokacija starija od ovoga se u SMS-u označava kao STARA
    private const val STALE_AFTER_S = 120L

    fun quality(location: Location): String {
        val accuracy = if (location.hasAccuracy()) "±${Math.round(location.accuracy)} m" else "nepoznata"
        val source = when (location.provider) {
            LocationManager.GPS_PROVIDER -> "GPS"
            LocationManager.NETWORK_PROVIDER -> "mreza"
            "fused" -> "kombinovano"
            LocationManager.PASSIVE_PROVIDER -> "pasivno"
            else -> location.provider ?: "nepoznat"
        }
        val ageS = ageSeconds(location)
        val ageText = when {
            ageS < 0L -> "nepoznata"
            ageS < 60L -> "sveza (${ageS} s)"
            ageS < 3600L -> "${ageS / 60} min"
            else -> "${ageS / 3600} h ${(ageS % 3600) / 60} min"
        }
        val warning = if (ageS >= STALE_AFTER_S) "\nPAZNJA: lokacija je STARA, osoba je mozda na drugom mestu." else ""
        return "Preciznost: $accuracy ($source)\nStarost lokacije: $ageText$warning"
    }

    // Starost u sekundama; koristi sat od paljenja telefona (ne zavisi od pogresno podesenog vremena)
    private fun ageSeconds(location: Location): Long {
        val nanos = location.elapsedRealtimeNanos
        return if (nanos > 0L) {
            (SystemClock.elapsedRealtimeNanos() - nanos) / 1_000_000_000L
        } else if (location.time > 0L) {
            (System.currentTimeMillis() - location.time) / 1000L
        } else -1L
    }
}
