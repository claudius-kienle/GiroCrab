package de.girocrab.app.ui.screens

/**
 * Ergebnis beim Einlesen einer Enable-Banking-Schlüsseldatei (`.pem`).
 */
data class ParsedEnableBankingKey(
    val pem: String,
    val applicationId: String?,
)

/**
 * Hilfsfunktionen für die Enable-Banking-(PSD2)-Schlüsseldatei, analog zu
 * `EnableBankingKeyFile` in `GiroCrabApp/Sources/GiroCrabUI/EnableBankingSetup.swift`.
 */
object EnableBankingKeyFile {
    const val KEY_APPLICATION_ID = "enablebanking.application_id"
    const val KEY_PRIVATE_KEY_PEM = "enablebanking.private_key_pem"
    const val KEY_REDIRECT_URL = "enablebanking.redirect_url"
    const val DEFAULT_REDIRECT_URL = "https://localhost/girocrab/callback"

    /** Obergrenze beim Einlesen einer `.pem`-Datei aus dem Dateiwähler (256 KB). */
    const val MAX_PEM_BYTES = 256 * 1024

    private val UUID_REGEX =
        Regex("[0-9a-fA-F]{8}-[0-9a-fA-F]{4}-[0-9a-fA-F]{4}-[0-9a-fA-F]{4}-[0-9a-fA-F]{12}")

    const val INVALID_PEM_MESSAGE =
        "Das ist kein privater Schlüssel. Bitte die .pem-Datei wählen, die enablebanking.com beim Registrieren heruntergeladen hat."

    /**
     * Die `.pem`-Datei von enablebanking.com trägt die Application-ID im Dateinamen (`<uuid>.pem`).
     * Gibt die gefundene UUID in Kleinbuchstaben zurück oder `null`, wenn keine enthalten ist.
     */
    fun applicationIdFromFileName(name: String): String? =
        UUID_REGEX.find(name)?.value?.lowercase()

    /** Prüft grob, ob der Text einen PEM-formatierten privaten Schlüssel enthält. */
    fun looksLikePrivateKey(text: String): Boolean =
        text.contains("-----BEGIN") && text.contains("PRIVATE KEY-----")

    /**
     * Validiert den Inhalt einer gewählten `.pem`-Datei und extrahiert optional die Application-ID
     * aus dem Dateinamen.
     */
    fun parsePemFile(fileName: String, content: String): Result<ParsedEnableBankingKey> {
        if (!looksLikePrivateKey(content)) {
            return Result.failure(IllegalArgumentException(INVALID_PEM_MESSAGE))
        }
        return Result.success(
            ParsedEnableBankingKey(
                pem = content.trim(),
                applicationId = applicationIdFromFileName(fileName),
            ),
        )
    }
}
