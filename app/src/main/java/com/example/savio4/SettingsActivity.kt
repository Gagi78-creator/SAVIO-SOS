package com.example.savio4

import android.content.Intent
import android.graphics.Color
import android.net.Uri
import android.os.Bundle
import android.provider.Settings
import android.widget.*
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.app.AppCompatDelegate
import androidx.core.os.LocaleListCompat

class SettingsActivity : AppCompatActivity() {

    private var selectedLanguage = "sr"

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val prefs = getSharedPreferences("savio_prefs", MODE_PRIVATE)
        selectedLanguage = prefs.getString("language", "sr") ?: "sr"

        val container = LinearLayout(this)
        container.orientation = LinearLayout.VERTICAL
        container.setPadding(32, 50, 32, 32)
        container.setBackgroundColor(Color.rgb(10, 12, 16))

        val title = TextView(this)
        title.text = t("PODEŠAVANJA", "SETTINGS", "НАСТРОЙКИ", "EINSTELLUNGEN")
        title.textSize = 28f
        title.setTextColor(Color.WHITE)

        val btnReadiness = Button(this)
        btnReadiness.text = t("✅ PROVERA SPREMNOSTI", "✅ READINESS CHECK", "✅ ПРОВЕРКА ГОТОВНОСТИ", "✅ BEREITSCHAFTSPRÜFUNG")
        btnReadiness.textSize = 18f
        btnReadiness.setTextColor(Color.WHITE)
        btnReadiness.setBackgroundColor(Color.rgb(0, 120, 200))
        btnReadiness.setOnClickListener { startActivity(Intent(this, ReadinessActivity::class.java)) }

        // ─── DUGME ZA OBAVEŠTENJA ───
        val btnNotifications = Button(this)
        btnNotifications.text = t(
            "🔔 PODEŠAVANJA OBAVEŠTENJA",
            "🔔 NOTIFICATION SETTINGS",
            "🔔 НАСТРОЙКИ УВЕДОМЛЕНИЙ",
            "🔔 BENACHRICHTIGUNGSEINSTELLUNGEN"
        )
        btnNotifications.textSize = 18f
        btnNotifications.setTextColor(Color.WHITE)
        btnNotifications.setBackgroundColor(Color.rgb(150, 80, 0))

        val notifNote = TextView(this)
        notifNote.text = t(
            "ℹ️ Postavite obaveštenja na 'Iskačući prozor sa detaljima' da ne propustite SOS alarm.",
            "ℹ️ Set notifications to 'Pop-up with details' to never miss a SOS alert.",
            "ℹ️ Установите уведомления на 'Всплывающее окно с деталями'.",
            "ℹ️ Benachrichtigungen auf 'Popup mit Details' setzen."
        )
        notifNote.textSize = 13f
        notifNote.setTextColor(Color.rgb(180, 140, 0))
        notifNote.setPadding(0, 4, 0, 16)

        btnNotifications.setOnClickListener {
            try {
                val intent = Intent(Settings.ACTION_APP_NOTIFICATION_SETTINGS)
                intent.putExtra(Settings.EXTRA_APP_PACKAGE, packageName)
                startActivity(intent)
            } catch (e: Exception) {
                try {
                    val intent = Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS)
                    intent.data = Uri.parse("package:$packageName")
                    startActivity(intent)
                } catch (_: Exception) {}
            }
        }

        // ─── SOS BROJ ───
        val sosLabel = TextView(this)
        sosLabel.text = t("SOS broj (primalac poruka)", "SOS number (message recipient)", "SOS номер (получатель)", "SOS-Nummer (Empfänger)")
        sosLabel.textSize = 18f
        sosLabel.setTextColor(Color.WHITE)
        sosLabel.setPadding(0, 24, 0, 8)

        val sosNote = TextView(this)
        sosNote.text = t(
            "ℹ️ Na ovaj broj se šalju sve SOS SMS poruke. Unesite u formatu +381...",
            "ℹ️ All SOS SMS messages are sent to this number. Enter in format +381...",
            "ℹ️ Все SOS SMS отправляются на этот номер. Формат: +381...",
            "ℹ️ Alle SOS-SMS werden an diese Nummer gesendet. Format: +381..."
        )
        sosNote.textSize = 13f
        sosNote.setTextColor(Color.rgb(180, 140, 0))
        sosNote.setPadding(0, 0, 0, 8)

        val sosInput = EditText(this)
        sosInput.setText(prefs.getString("sosPhone", "+381652013323"))
        sosInput.setTextColor(Color.WHITE)
        sosInput.setHintTextColor(Color.GRAY)
        sosInput.hint = "+381..."
        sosInput.textSize = 16f
        sosInput.setBackgroundColor(Color.rgb(25, 30, 42))
        sosInput.setPadding(16, 12, 16, 12)
        sosInput.inputType = android.text.InputType.TYPE_CLASS_PHONE

        val btnSaveSos = Button(this)
        btnSaveSos.text = t("SAČUVAJ SOS BROJ", "SAVE SOS NUMBER", "СОХРАНИТЬ SOS НОМЕР", "SOS-NUMMER SPEICHERN")
        btnSaveSos.setTextColor(Color.WHITE)
        btnSaveSos.setBackgroundColor(Color.rgb(0, 100, 180))
        btnSaveSos.setOnClickListener {
            val number = sosInput.text.toString().trim()
            if (number.startsWith("+") && number.length >= 8) {
                prefs.edit().putString("sosPhone", number).apply()
                Toast.makeText(this, t("SOS broj sačuvan.", "SOS number saved.", "SOS номер сохранён.", "SOS-Nummer gespeichert."), Toast.LENGTH_SHORT).show()
            } else {
                Toast.makeText(this, t("Neispravan format broja.", "Invalid number format.", "Неверный формат номера.", "Ungültiges Nummernformat."), Toast.LENGTH_SHORT).show()
            }
        }

        val languageLabel = TextView(this)
        languageLabel.text = t("Jezik aplikacije", "Application language", "Язык приложения", "Sprache der Anwendung")
        languageLabel.textSize = 18f
        languageLabel.setTextColor(Color.WHITE)
        languageLabel.setPadding(0, 24, 0, 8)

        val radioGroup = RadioGroup(this)

        val sr = RadioButton(this)
        sr.text = "Srpski"
        sr.setTextColor(Color.WHITE)

        val en = RadioButton(this)
        en.text = "English"
        en.setTextColor(Color.WHITE)

        val ru = RadioButton(this)
        ru.text = "Русский"
        ru.setTextColor(Color.WHITE)

        val de = RadioButton(this)
        de.text = "Deutsch"
        de.setTextColor(Color.WHITE)

        radioGroup.addView(sr)
        radioGroup.addView(en)
        radioGroup.addView(ru)
        radioGroup.addView(de)

        when (selectedLanguage) {
            "en" -> en.isChecked = true
            "ru" -> ru.isChecked = true
            "de" -> de.isChecked = true
            else -> sr.isChecked = true
        }

        radioGroup.setOnCheckedChangeListener { _, checkedId ->
            selectedLanguage = when (checkedId) {
                en.id -> "en"
                ru.id -> "ru"
                de.id -> "de"
                else -> "sr"
            }
        }

        val btnSaveLanguage = Button(this)
        btnSaveLanguage.text = t("SAČUVAJ JEZIK", "SAVE LANGUAGE", "СОХРАНИТЬ ЯЗЫК", "SPRACHE SPEICHERN")

        btnSaveLanguage.setOnClickListener {
            prefs.edit().putString("language", selectedLanguage).apply()
            applyAppLanguage(selectedLanguage)
            Toast.makeText(this, t("Jezik je sačuvan.", "Language saved.", "Язык сохранён.", "Sprache gespeichert."), Toast.LENGTH_SHORT).show()
            recreate()
        }

        val btnEditProfile = Button(this)
        btnEditProfile.text = t("IZMENI PROFIL", "EDIT PROFILE", "РЕДАКТИРОВАТЬ ПРОФИЛЬ", "PROFIL BEARBEITEN")
        btnEditProfile.setOnClickListener { startActivity(Intent(this, ProfileActivity::class.java)) }

        val version = TextView(this)
        version.text = t("Verzija aplikacije: SAVIO SOS v1.4 TEST", "Application version: SAVIO SOS v1.4 TEST", "Версия приложения: SAVIO SOS v1.4 TEST", "App-Version: SAVIO SOS v1.4 TEST")
        version.textSize = 16f
        version.setTextColor(Color.LTGRAY)
        version.setPadding(0, 24, 0, 24)

        val btnReset = Button(this)
        btnReset.text = t("RESET APLIKACIJE", "RESET APPLICATION", "СБРОС ПРИЛОЖЕНИЯ", "APP ZURÜCKSETZEN")

        btnReset.setOnClickListener {
            prefs.edit().clear().apply()
            applyAppLanguage("sr")
            Toast.makeText(this, t("Aplikacija je resetovana.", "Application has been reset.", "Приложение сброшено.", "App wurde zurückgesetzt."), Toast.LENGTH_LONG).show()
            startActivity(Intent(this, WelcomeActivity::class.java))
            finish()
        }

        val btnBack = Button(this)
        btnBack.text = t("NAZAD", "BACK", "НАЗАД", "ZURÜCK")
        btnBack.setOnClickListener { finish() }

        container.addView(title)
        container.addView(btnReadiness)
        container.addView(btnNotifications)
        container.addView(notifNote)
        container.addView(sosLabel)
        container.addView(sosNote)
        container.addView(sosInput)
        container.addView(btnSaveSos)
        container.addView(languageLabel)
        container.addView(radioGroup)
        container.addView(btnSaveLanguage)
        container.addView(btnEditProfile)
        container.addView(version)
        container.addView(btnReset)
        container.addView(btnBack)

        setContentView(container)
    }

    private fun applyAppLanguage(language: String) {
        val localeTag = when (language) { "en" -> "en"; "ru" -> "ru"; "de" -> "de"; else -> "" }
        AppCompatDelegate.setApplicationLocales(LocaleListCompat.forLanguageTags(localeTag))
    }

    private fun currentLanguage(): String {
        return getSharedPreferences("savio_prefs", MODE_PRIVATE).getString("language", "sr") ?: "sr"
    }

    private fun t(sr: String, en: String, ru: String, de: String): String {
        return when (currentLanguage()) { "en" -> en; "ru" -> ru; "de" -> de; else -> sr }
    }
}
