package com.example.savio4

// SOS broj — JEDINO mesto u kodu gde se menja.
// Na ovaj broj idu svi SOS SMS-ovi (aktivacija, pomeranje, periodicni, baterija, otkazivanje)
// i test SMS iz "Provere spremnosti". Nastavlja da vazi i posle restarta telefona (BootReceiver).
object SosConfig {
    const val SOS_NUMBER = "+381652013323"
    val SOS_NUMBERS: List<String> = listOf(SOS_NUMBER)
}
