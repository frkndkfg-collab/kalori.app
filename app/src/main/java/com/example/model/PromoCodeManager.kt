package com.example.model

import java.security.MessageDigest
import java.util.Locale

sealed class PromoCodeResult {
    data object DeveloperUnlocked : PromoCodeResult()
    data class GiftBadge(val badgeId: Int, val codeHash: String) : PromoCodeResult()
    data object AlreadyRedeemed : PromoCodeResult()
    data object Invalid : PromoCodeResult()
}

/**
 * Verifies promotion codes strictly via salted SHA-256 digests so no plaintext
 * secret or gift code is stored in client code, UI, hints, or placeholders.
 */
object PromoCodeManager {
    const val MAX_NUMERIC_LENGTH = 6
    const val DEVELOPER_WELCOME_MESSAGE =
        "Geliştirici hesabına geçiş yapılmıştır. Patron hesabına hoş geldiniz."

    private const val SALT = "fkalori_promo_v1:"

    // SHA-256 digests of salted codes
    private const val DEVELOPER_HASH =
        "c90a444971fb7ef484ee6a61cdea09b130577eeec9c544fcc415724ae149639e"

    private val GIFT_BADGE_HASHES: Map<String, Int> = mapOf(
        "f30259663351e1a31b0e1cc7af9c33c88a673b39fe4de9149908a2627ae56c4b" to 7,
        "60ab6f5e04a0257f3cb88713576b6b8614db03e16522e21d956cf8fc2656d643" to 24,
        "e08843d2a2f3b72e084f60862a85cea2c2fed83007f6437878b2074122244759" to 48
    )

    fun normalizeInput(raw: String): String =
        raw.trim().uppercase(Locale.US)

    /**
     * Enforces a maximum of 6 digits for numeric codes while allowing hyphenated
     * gift codes up to 12 characters so single-use gift badges remain usable.
     */
    fun sanitizeFieldInput(raw: String): String {
        val cleaned = raw
            .replace("\n", "")
            .replace("\r", "")
            .replace(" ", "")
            .uppercase(Locale.US)
            .filter { it.isLetterOrDigit() || it == '-' }
        return if (cleaned.all { it.isDigit() }) {
            cleaned.take(MAX_NUMERIC_LENGTH)
        } else {
            cleaned.take(12)
        }
    }

    fun sha256Hex(normalizedCode: String): String {
        val bytes = MessageDigest.getInstance("SHA-256")
            .digest((SALT + normalizedCode).toByteArray(Charsets.UTF_8))
        val sb = StringBuilder(bytes.size * 2)
        for (b in bytes) {
            sb.append(String.format(Locale.US, "%02x", b))
        }
        return sb.toString()
    }

    fun evaluate(rawInput: String, alreadyRedeemedHashes: Set<String>): PromoCodeResult {
        val normalized = normalizeInput(rawInput)
        if (normalized.isBlank()) return PromoCodeResult.Invalid
        val digest = sha256Hex(normalized)
        if (digest == DEVELOPER_HASH) {
            return PromoCodeResult.DeveloperUnlocked
        }
        val badgeId = GIFT_BADGE_HASHES[digest] ?: return PromoCodeResult.Invalid
        return if (digest in alreadyRedeemedHashes) {
            PromoCodeResult.AlreadyRedeemed
        } else {
            PromoCodeResult.GiftBadge(badgeId = badgeId, codeHash = digest)
        }
    }
}
