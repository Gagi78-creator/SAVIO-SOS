package com.example.savio4

import android.Manifest
import android.content.Intent
import android.graphics.Color
import android.graphics.drawable.GradientDrawable
import android.os.Build
import android.os.Bundle
import android.view.Gravity
import android.widget.*
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.core.app.ActivityCompat
import com.example.savio4.PhoneReadiness.Item

// PRIPREMA TELEFONA — po uzoru na Vatrogasci GPS.
// Spisak ✅/❌ za sve što SOS treba. Uz svaku stavku piše ZAŠTO je potrebna
// i dugme koje vodi pravo na mesto gde se odobrava. Nastavak je moguć
// tek kad su SVE stavke ✅ (nema "PRESKOČI").
// Isti ekran se otvara i iz glavnog ekrana kad nešto kasnije prestane da važi.
class OnboardingActivity : AppCompatActivity() {

    companion object {
        // true = otvoreno iz glavnog ekrana (posle "Nastavi" samo se zatvara)
        const val EXTRA_FROM_MAIN = "fromMain"
    }

    private val permissionRequestCode = 201

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        buildScreen()
    }

    override fun onResume() {
        super.onResume()
        // Osveži spisak kada se korisnik vrati iz sistemskih podešavanja
        buildScreen()
    }

    private fun buildScreen() {
        val scrollView = ScrollView(this)
        scrollView.setBackgroundColor(Color.rgb(10, 12, 16))

        val container = LinearLayout(this)
        container.orientation = LinearLayout.VERTICAL
        container.setPadding(32, 50, 32, 32)

        val title = TextView(this)
        title.text = t("⚙️ PRIPREMA TELEFONA", "⚙️ PHONE SETUP", "⚙️ ПОДГОТОВКА ТЕЛЕФОНА", "⚙️ TELEFON-VORBEREITUNG")
        title.textSize = 26f
        title.setTextColor(Color.WHITE)
        title.typeface = android.graphics.Typeface.DEFAULT_BOLD
        title.setPadding(0, 0, 0, 8)

        val subtitle = TextView(this)
        subtitle.text = t(
            "Da bi SOS stigao do spasilaca i kad je ekran zaključan, sve stavke moraju biti ✅. Dodirnite dugme ispod stavke sa ❌ i uradite ono što piše.",
            "For SOS to reach rescuers even with the screen locked, all items must be ✅. Tap the button under each ❌ item and do what it says.",
            "Чтобы SOS дошёл до спасателей даже при заблокированном экране, все пункты должны быть ✅. Нажмите кнопку под пунктом с ❌.",
            "Damit SOS die Retter auch bei gesperrtem Bildschirm erreicht, müssen alle Punkte ✅ sein. Tippen Sie auf die Schaltfläche unter jedem ❌."
        )
        subtitle.textSize = 14f
        subtitle.setTextColor(Color.rgb(180, 180, 180))
        subtitle.setPadding(0, 0, 0, 24)

        container.addView(title)
        container.addView(subtitle)

        val items = PhoneReadiness.visibleItems()
        val missing = PhoneReadiness.missing(this)

        // Rezime
        val summary = TextView(this)
        summary.text = if (missing.isEmpty())
            t("✅ TELEFON JE SPREMAN ZA SOS", "✅ PHONE IS READY FOR SOS", "✅ ТЕЛЕФОН ГОТОВ К SOS", "✅ TELEFON IST SOS-BEREIT")
        else
            t("❌ NIJE SPREMNO: ", "❌ NOT READY: ", "❌ НЕ ГОТОВО: ", "❌ NICHT BEREIT: ") +
                "${items.size - missing.size}/${items.size}"
        summary.textSize = 16f
        summary.typeface = android.graphics.Typeface.DEFAULT_BOLD
        summary.setTextColor(Color.WHITE)
        summary.setPadding(24, 16, 24, 16)
        val sumBg = GradientDrawable()
        sumBg.setColor(if (missing.isEmpty()) Color.rgb(27, 94, 32) else Color.rgb(127, 29, 29))
        sumBg.cornerRadius = 12f
        summary.background = sumBg
        val sumParams = LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT)
        sumParams.setMargins(0, 0, 0, 20)
        summary.layoutParams = sumParams
        container.addView(summary)

        items.forEachIndexed { index, item ->
            container.addView(buildItemCard(index + 1, item, PhoneReadiness.isOk(this, item)))
        }

        // ─── NASTAVI — aktivno samo kad je SVE ✅ ───
        val allOk = missing.isEmpty()
        val btnContinue = Button(this)
        btnContinue.text = if (allOk)
            t("NASTAVI →", "CONTINUE →", "ПРОДОЛЖИТЬ →", "WEITER →")
        else
            t("⚠ NAJPRE URADITE SVE STAVKE SA ❌", "⚠ FIRST COMPLETE ALL ❌ ITEMS", "⚠ СНАЧАЛА ВЫПОЛНИТЕ ВСЕ ПУНКТЫ С ❌", "⚠ ZUERST ALLE ❌-PUNKTE ERLEDIGEN")
        btnContinue.setTextColor(Color.WHITE)
        btnContinue.setBackgroundColor(if (allOk) Color.rgb(0, 130, 60) else Color.rgb(80, 80, 80))
        btnContinue.textSize = 16f
        btnContinue.isEnabled = allOk
        if (!allOk) btnContinue.alpha = 0.5f
        val btnParams = LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT)
        btnParams.setMargins(0, 8, 0, 16)
        btnContinue.layoutParams = btnParams
        btnContinue.setOnClickListener { onContinue() }
        container.addView(btnContinue)

        scrollView.addView(container)
        setContentView(scrollView)
    }

    private fun onContinue() {
        if (!PhoneReadiness.allOk(this)) {
            buildScreen()
            return
        }
        val prefs = getSharedPreferences("savio_prefs", MODE_PRIVATE)
        prefs.edit().putBoolean("onboardingDone", true).apply()
        if (intent.getBooleanExtra(EXTRA_FROM_MAIN, false) || prefs.getBoolean("profileSaved", false)) {
            finish()
        } else {
            startActivity(Intent(this, ProfileActivity::class.java))
            finish()
        }
    }

    // ─────────────────────────────────────────────
    // STAVKE
    // ─────────────────────────────────────────────

    private fun itemTitle(item: Item): String = when (item) {
        Item.LOCATION -> t("Lokacija (precizna)", "Location (precise)", "Местоположение (точное)", "Standort (genau)")
        Item.LOCATION_ALWAYS -> t("Lokacija: dozvoli UVEK", "Location: allow ALL THE TIME", "Местоположение: разрешить ВСЕГДА", "Standort: IMMER erlauben")
        Item.SMS -> t("Slanje SMS poruka", "Sending SMS", "Отправка SMS", "SMS senden")
        Item.NOTIFICATIONS -> t("Obaveštenja", "Notifications", "Уведомления", "Benachrichtigungen")
        Item.FULL_SCREEN -> t("Upozorenje preko celog ekrana", "Full-screen alert", "Полноэкранное оповещение", "Vollbild-Warnung")
        Item.BATTERY -> t("Rad u pozadini (baterija)", "Background work (battery)", "Работа в фоне (батарея)", "Hintergrundbetrieb (Akku)")
        Item.GPS_ON -> t("Lokacija uključena na telefonu", "Location turned on", "Геолокация включена", "Standort eingeschaltet")
        Item.VENDOR -> t("Podešavanje proizvođača telefona", "Phone manufacturer setting", "Настройка производителя", "Herstellereinstellung")
    }

    private fun itemWhy(item: Item): String = when (item) {
        Item.LOCATION -> t(
            "Bez ovoga aplikacija ne može da odredi gde ste.",
            "Without this the app cannot determine where you are.",
            "Без этого приложение не может определить, где вы.",
            "Ohne dies kann die App Ihren Standort nicht bestimmen.")
        Item.LOCATION_ALWAYS -> t(
            "Da lokacija stiže i kad je ekran zaključan ili je aplikacija u pozadini. Na sledećem ekranu izaberite „Dozvoli uvek“ (ili „Uvek dozvoli“).",
            "So location keeps working with the screen locked or the app in the background. On the next screen choose \"Allow all the time\".",
            "Чтобы местоположение передавалось при заблокированном экране. На следующем экране выберите «Разрешить всегда».",
            "Damit der Standort auch bei gesperrtem Bildschirm übertragen wird. Wählen Sie auf dem nächsten Bildschirm „Immer zulassen“.")
        Item.SMS -> t(
            "SOS poruka sa lokacijom ide SMS-om, pa radi i bez interneta.",
            "The SOS message with location is sent by SMS, so it works without internet.",
            "SOS-сообщение с местоположением отправляется по SMS, работает без интернета.",
            "Die SOS-Nachricht mit Standort wird per SMS gesendet, auch ohne Internet.")
        Item.NOTIFICATIONS -> t(
            "Bez obaveštenja nećete videti upozorenje o pomeranju, slaboj bateriji ili isključenoj lokaciji. Podesite ih na najviši nivo (iskačući prozor, zvuk).",
            "Without notifications you won't see movement, low battery or location-off alerts. Set them to the highest level (pop-up, sound).",
            "Без уведомлений вы не увидите предупреждения. Установите максимальный уровень (всплывающее окно, звук).",
            "Ohne Benachrichtigungen sehen Sie keine Warnungen. Auf höchste Stufe stellen (Pop-up, Ton).")
        Item.FULL_SCREEN -> t(
            "Da se upozorenje prikaže preko celog ekrana i kad je telefon zaključan. Uključite prekidač za SAVIO SOS.",
            "So the alert shows full-screen even when the phone is locked. Turn on the switch for SAVIO SOS.",
            "Чтобы предупреждение показывалось на весь экран даже на заблокированном телефоне. Включите переключатель для SAVIO SOS.",
            "Damit die Warnung auch bei gesperrtem Telefon als Vollbild erscheint. Schalter für SAVIO SOS einschalten.")
        Item.BATTERY -> t(
            "Inače Android može da ugasi praćenje lokacije da bi štedeo bateriju. Na sledećem ekranu pritisnite „Dozvoli“.",
            "Otherwise Android may stop location tracking to save battery. Press \"Allow\" on the next screen.",
            "Иначе Android может остановить отслеживание для экономии батареи. Нажмите «Разрешить».",
            "Sonst kann Android die Ortung zum Akkusparen stoppen. Auf dem nächsten Bildschirm „Zulassen“ drücken.")
        Item.GPS_ON -> t(
            "Lokacija (GPS) je isključena na telefonu. Uključite je, inače spasioci ne vide gde ste.",
            "Location (GPS) is turned off on the phone. Turn it on, otherwise rescuers cannot see where you are.",
            "Геолокация (GPS) выключена. Включите её, иначе спасатели не увидят, где вы.",
            "Standort (GPS) ist ausgeschaltet. Einschalten, sonst sehen die Retter nicht, wo Sie sind.")
        Item.VENDOR -> vendorText()
    }

    private fun vendorText(): String = when (PhoneReadiness.vendorKind()) {
        "huawei" -> t(
            "Huawei/Honor: Podešavanja → Baterija → Pokretanje aplikacija → SAVIO SOS → isključi „Upravljaj automatski“ i uključi SVA TRI prekidača (Automatsko pokretanje, Sekundarno pokretanje, Rad u pozadini). Zatim u listi nedavnih aplikacija zaključaj aplikaciju (katanac).",
            "Huawei/Honor: Settings → Battery → App launch → SAVIO SOS → turn off \"Manage automatically\" and turn on ALL THREE switches (Auto-launch, Secondary launch, Run in background). Then lock the app in the recent apps list (padlock).",
            "Huawei/Honor: Настройки → Батарея → Запуск приложений → SAVIO SOS → выключите «Управлять автоматически» и включите ВСЕ ТРИ переключателя. Затем закрепите приложение в списке недавних (замок).",
            "Huawei/Honor: Einstellungen → Akku → App-Start → SAVIO SOS → „Automatisch verwalten“ aus und ALLE DREI Schalter ein. Dann App in der Liste der letzten Apps sperren (Schloss).")
        "xiaomi" -> t(
            "Xiaomi: Podešavanja → Aplikacije → SAVIO SOS → uključi Autostart, a Štednja baterije → Bez ograničenja. Zaključaj aplikaciju u listi nedavnih.",
            "Xiaomi: Settings → Apps → SAVIO SOS → turn on Autostart, and Battery saver → No restrictions. Lock the app in the recent apps list.",
            "Xiaomi: Настройки → Приложения → SAVIO SOS → включите Автозапуск, Экономия батареи → Без ограничений. Закрепите приложение в списке недавних.",
            "Xiaomi: Einstellungen → Apps → SAVIO SOS → Autostart ein, Akkusparmodus → Keine Einschränkungen. App in der Liste der letzten Apps sperren.")
        "samsung" -> t(
            "Samsung: Podešavanja → Baterija → Ograničenja pozadinske upotrebe → Aplikacije koje nikad ne spavaju → dodaj SAVIO SOS.",
            "Samsung: Settings → Battery → Background usage limits → Never sleeping apps → add SAVIO SOS.",
            "Samsung: Настройки → Батарея → Ограничения фонового использования → Приложения, которые никогда не спят → добавьте SAVIO SOS.",
            "Samsung: Einstellungen → Akku → Hintergrundnutzungslimits → Nie schlafende Apps → SAVIO SOS hinzufügen.")
        else -> t(
            "Dozvoli Autostart i rad u pozadini za SAVIO SOS u podešavanjima baterije i aplikacije, i zaključaj aplikaciju u listi nedavnih.",
            "Allow Autostart and background activity for SAVIO SOS in battery and app settings, and lock the app in the recent apps list.",
            "Разрешите автозапуск и работу в фоне для SAVIO SOS и закрепите приложение в списке недавних.",
            "Autostart und Hintergrundaktivität für SAVIO SOS erlauben und App in der Liste der letzten Apps sperren.")
    }

    private fun itemButton(item: Item): String = when (item) {
        Item.LOCATION -> t("DOZVOLI LOKACIJU", "ALLOW LOCATION", "РАЗРЕШИТЬ", "STANDORT ERLAUBEN")
        Item.LOCATION_ALWAYS -> t("DOZVOLI UVEK", "ALLOW ALL THE TIME", "РАЗРЕШИТЬ ВСЕГДА", "IMMER ERLAUBEN")
        Item.SMS -> t("DOZVOLI SMS", "ALLOW SMS", "РАЗРЕШИТЬ SMS", "SMS ERLAUBEN")
        Item.NOTIFICATIONS -> t("DOZVOLI OBAVEŠTENJA", "ALLOW NOTIFICATIONS", "РАЗРЕШИТЬ УВЕДОМЛЕНИЯ", "BENACHRICHTIGUNGEN ERLAUBEN")
        Item.FULL_SCREEN -> t("OTVORI PODEŠAVANJE", "OPEN SETTING", "ОТКРЫТЬ НАСТРОЙКУ", "EINSTELLUNG ÖFFNEN")
        Item.BATTERY -> t("DOZVOLI RAD U POZADINI", "ALLOW BACKGROUND WORK", "РАЗРЕШИТЬ РАБОТУ В ФОНЕ", "HINTERGRUND ERLAUBEN")
        Item.GPS_ON -> t("UKLJUČI LOKACIJU", "TURN ON LOCATION", "ВКЛЮЧИТЬ ГЕОЛОКАЦИЮ", "STANDORT EINSCHALTEN")
        Item.VENDOR -> t("OTVORI PODEŠAVANJA PROIZVOĐAČA", "OPEN MANUFACTURER SETTINGS", "ОТКРЫТЬ НАСТРОЙКИ ПРОИЗВОДИТЕЛЯ", "HERSTELLEREINSTELLUNGEN ÖFFNEN")
    }

    private fun onItemAction(item: Item) {
        when (item) {
            Item.LOCATION -> requestOrSettings(
                arrayOf(Manifest.permission.ACCESS_FINE_LOCATION, Manifest.permission.ACCESS_COARSE_LOCATION), "askedLocation")
            Item.LOCATION_ALWAYS -> {
                if (!PhoneReadiness.isOk(this, Item.LOCATION)) {
                    Toast.makeText(this, t("Najpre odobrite stavku „Lokacija (precizna)“.", "First allow \"Location (precise)\".", "Сначала разрешите «Местоположение (точное)».", "Zuerst „Standort (genau)“ erlauben."), Toast.LENGTH_LONG).show()
                    return
                }
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                    requestOrSettings(arrayOf(Manifest.permission.ACCESS_BACKGROUND_LOCATION), "askedBgLocation")
                }
            }
            Item.SMS -> requestOrSettings(arrayOf(Manifest.permission.SEND_SMS), "askedSms")
            Item.NOTIFICATIONS -> {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
                    !PhoneReadiness.granted(this, Manifest.permission.POST_NOTIFICATIONS)) {
                    requestOrSettings(arrayOf(Manifest.permission.POST_NOTIFICATIONS), "askedNotif")
                } else {
                    PhoneReadiness.openNotificationSettings(this)
                }
            }
            Item.FULL_SCREEN -> PhoneReadiness.openFullScreenSettings(this)
            Item.BATTERY -> PhoneReadiness.openBatterySettings(this)
            Item.GPS_ON -> PhoneReadiness.openLocationSourceSettings(this)
            Item.VENDOR -> PhoneReadiness.openVendorSettings(this)
        }
    }

    // Prvi put traži dozvolu sistemskim prozorom. Ako ju je korisnik već odbio tako da
    // Android više ne prikazuje prozor, otvara podešavanja aplikacije sa uputstvom.
    private fun requestOrSettings(permissions: Array<String>, askedKey: String) {
        val prefs = getSharedPreferences("savio_prefs", MODE_PRIVATE)
        val askedBefore = prefs.getBoolean(askedKey, false)
        val canShowDialog = permissions.any { ActivityCompat.shouldShowRequestPermissionRationale(this, it) }
        if (askedBefore && !canShowDialog) {
            AlertDialog.Builder(this)
                .setTitle(t("Odobrite ručno", "Allow manually", "Разрешите вручную", "Manuell erlauben"))
                .setMessage(t(
                    "Android više ne prikazuje prozor za ovu dozvolu jer je ranije odbijena.\n\nNa sledećem ekranu otvorite „Dozvole“ i odobrite: ${itemTitleFor(permissions)}.",
                    "Android no longer shows the dialog because it was denied before.\n\nOn the next screen open \"Permissions\" and allow: ${itemTitleFor(permissions)}.",
                    "Android больше не показывает окно, так как ранее было отказано.\n\nОткройте «Разрешения» и разрешите: ${itemTitleFor(permissions)}.",
                    "Android zeigt den Dialog nicht mehr an, da er abgelehnt wurde.\n\nÖffnen Sie „Berechtigungen“ und erlauben Sie: ${itemTitleFor(permissions)}."
                ))
                .setPositiveButton(t("OTVORI PODEŠAVANJA", "OPEN SETTINGS", "ОТКРЫТЬ НАСТРОЙКИ", "EINSTELLUNGEN ÖFFNEN")) { _, _ ->
                    PhoneReadiness.openAppSettings(this)
                }
                .setNegativeButton(t("ODUSTANI", "CANCEL", "ОТМЕНА", "ABBRECHEN"), null)
                .show()
            return
        }
        prefs.edit().putBoolean(askedKey, true).apply()
        ActivityCompat.requestPermissions(this, permissions, permissionRequestCode)
    }

    private fun itemTitleFor(permissions: Array<String>): String = when (permissions.first()) {
        Manifest.permission.ACCESS_BACKGROUND_LOCATION -> t("Lokacija → Dozvoli uvek", "Location → Allow all the time", "Местоположение → Разрешить всегда", "Standort → Immer zulassen")
        Manifest.permission.SEND_SMS -> t("SMS", "SMS", "SMS", "SMS")
        Manifest.permission.POST_NOTIFICATIONS -> t("Obaveštenja", "Notifications", "Уведомления", "Benachrichtigungen")
        else -> t("Lokacija", "Location", "Местоположение", "Standort")
    }

    override fun onRequestPermissionsResult(requestCode: Int, permissions: Array<out String>, grantResults: IntArray) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)
        if (requestCode == permissionRequestCode) buildScreen()
    }

    // ─────────────────────────────────────────────
    // IZGLED KARTICE
    // ─────────────────────────────────────────────

    private fun buildItemCard(number: Int, item: Item, ok: Boolean): LinearLayout {
        val card = LinearLayout(this)
        card.orientation = LinearLayout.VERTICAL
        card.setPadding(24, 20, 24, 20)

        val cardBg = GradientDrawable()
        cardBg.setColor(Color.rgb(18, 22, 30))
        cardBg.cornerRadius = 16f
        cardBg.setStroke(2, if (ok) Color.rgb(0, 110, 50) else Color.rgb(150, 40, 40))
        card.background = cardBg

        val cardParams = LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT)
        cardParams.setMargins(0, 0, 0, 16)
        card.layoutParams = cardParams

        val headerRow = LinearLayout(this)
        headerRow.orientation = LinearLayout.HORIZONTAL
        headerRow.gravity = Gravity.CENTER_VERTICAL
        headerRow.setPadding(0, 0, 0, 8)

        val numberBadge = TextView(this)
        numberBadge.text = number.toString()
        numberBadge.textSize = 16f
        numberBadge.setTextColor(Color.WHITE)
        numberBadge.gravity = Gravity.CENTER
        val badgeBg = GradientDrawable()
        badgeBg.shape = GradientDrawable.OVAL
        badgeBg.setColor(if (ok) Color.rgb(0, 130, 60) else Color.rgb(180, 40, 40))
        numberBadge.background = badgeBg
        val badgeParams = LinearLayout.LayoutParams(dpToPx(36), dpToPx(36))
        badgeParams.setMargins(0, 0, 16, 0)
        numberBadge.layoutParams = badgeParams
        numberBadge.typeface = android.graphics.Typeface.DEFAULT_BOLD

        val titleText = TextView(this)
        titleText.text = (if (ok) "✅ " else "❌ ") + itemTitle(item)
        titleText.textSize = 16f
        titleText.setTextColor(Color.WHITE)
        titleText.typeface = android.graphics.Typeface.DEFAULT_BOLD

        headerRow.addView(numberBadge)
        headerRow.addView(titleText)
        card.addView(headerRow)

        if (ok) return card

        val descText = TextView(this)
        descText.text = itemWhy(item)
        descText.textSize = 13f
        descText.setTextColor(Color.rgb(190, 190, 190))
        descText.setPadding(0, 0, 0, 16)
        card.addView(descText)

        val btn = Button(this)
        btn.text = itemButton(item)
        btn.setTextColor(Color.WHITE)
        btn.setBackgroundColor(Color.rgb(0, 100, 180))
        btn.textSize = 14f
        btn.setOnClickListener { onItemAction(item) }
        card.addView(btn)

        // Podešavanje proizvođača Android ne može da proveri — korisnik potvrđuje sam
        if (item == Item.VENDOR) {
            val btnDone = Button(this)
            btnDone.text = t("✔ URADIO SAM", "✔ DONE", "✔ ГОТОВО", "✔ ERLEDIGT")
            btnDone.setTextColor(Color.WHITE)
            btnDone.setBackgroundColor(Color.rgb(0, 130, 60))
            btnDone.textSize = 14f
            val doneParams = LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT)
            doneParams.setMargins(0, 12, 0, 0)
            btnDone.layoutParams = doneParams
            btnDone.setOnClickListener {
                PhoneReadiness.confirmVendorSetup(this)
                buildScreen()
            }
            card.addView(btnDone)
        }

        return card
    }

    private fun dpToPx(dp: Int): Int = (dp * resources.displayMetrics.density).toInt()

    private fun currentLanguage(): String {
        return getSharedPreferences("savio_prefs", MODE_PRIVATE).getString("language", "sr") ?: "sr"
    }

    private fun t(sr: String, en: String, ru: String, de: String): String {
        return when (currentLanguage()) { "en" -> en; "ru" -> ru; "de" -> de; else -> sr }
    }
}
