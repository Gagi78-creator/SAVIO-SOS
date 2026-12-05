package com.example.savio4

// Pretvara tekst u oblik koji staje u GSM-7 SMS (160 znakova po delu umesto 70).
// Srpska latinica: š→s, č→c, ć→c, ž→z, đ→dj; srpska ćirilica se preslovljava u latinicu.
// Koristi se za SVE SOS poruke (MainActivity i LocationMonitorService).
object SmsText {

    private val map: Map<Char, String> = mapOf(
        // latinica sa kvačicama
        'š' to "s", 'Š' to "S", 'č' to "c", 'Č' to "C", 'ć' to "c", 'Ć' to "C",
        'ž' to "z", 'Ž' to "Z", 'đ' to "dj", 'Đ' to "Dj",
        // srpska ćirilica
        'а' to "a", 'б' to "b", 'в' to "v", 'г' to "g", 'д' to "d", 'ђ' to "dj", 'е' to "e",
        'ж' to "z", 'з' to "z", 'и' to "i", 'ј' to "j", 'к' to "k", 'л' to "l", 'љ' to "lj",
        'м' to "m", 'н' to "n", 'њ' to "nj", 'о' to "o", 'п' to "p", 'р' to "r", 'с' to "s",
        'т' to "t", 'ћ' to "c", 'у' to "u", 'ф' to "f", 'х' to "h", 'ц' to "c", 'ч' to "c",
        'џ' to "dz", 'ш' to "s",
        'А' to "A", 'Б' to "B", 'В' to "V", 'Г' to "G", 'Д' to "D", 'Ђ' to "Dj", 'Е' to "E",
        'Ж' to "Z", 'З' to "Z", 'И' to "I", 'Ј' to "J", 'К' to "K", 'Л' to "L", 'Љ' to "Lj",
        'М' to "M", 'Н' to "N", 'Њ' to "Nj", 'О' to "O", 'П' to "P", 'Р' to "R", 'С' to "S",
        'Т' to "T", 'Ћ' to "C", 'У' to "U", 'Ф' to "F", 'Х' to "H", 'Ц' to "C", 'Ч' to "C",
        'Џ' to "Dz", 'Ш' to "S",
        // interpunkcija van GSM-7
        '—' to "-", '–' to "-", '„' to "\"", '“' to "\"", '”' to "\"", '’' to "'", '‘' to "'",
        '…' to "...", '→' to "->", '°' to " st."
    )

    fun toGsm(text: String): String {
        val sb = StringBuilder(text.length)
        for (ch in text) sb.append(map[ch] ?: ch.toString())
        return sb.toString()
    }
}
