package inc.`fun`.joyride.skydive

import android.view.accessibility.AccessibilityNodeInfo
import java.util.Locale

/**
 * Banking, payment and password apps. While one is visible Bulbul sends no pictures,
 * performs no actions and draws nothing. Only the package name is ever inspected here;
 * nothing the app shows is read, stored or logged.
 */
internal object SensitiveApps {
    // Edit freely. A package also matches when it continues one of these with another segment.
    private val exact = setOf(
        // UPI and wallets
        "com.phonepe.app",
        "com.google.android.apps.nbu.paisa.user",
        "net.one97.paytm",
        "in.org.npci.upiapp",
        "com.fampay.in",
        "com.dreamplug.androidapp",
        "com.mobikwik_new",
        "com.freecharge.android",
        "com.samsung.android.spay",
        // Banks
        "com.snapwork.hdfc",
        "com.csam.icici.bank.imobile",
        "com.sbi.lotusintouch",
        "com.axis.mobile",
        "com.msf.kbank.mobile",
        // Password managers and authenticators
        "com.x8bit.bitwarden",
        "com.bitwarden.authenticator",
        "com.lastpass.lpandroid",
        "com.onepassword.android",
        "com.agilebits.onepassword",
        "com.callpod.android_apps.keeper",
        "com.google.android.apps.authenticator2",
        "com.authy.authy",
        "com.azure.authenticator",
        "proton.android.pass",
        "com.nordpass.android.app.password.manager",
        "keepass2android.keepass2android",
    )

    // Catch the many banking apps no fixed list can keep up with.
    private val fragments = listOf("bank", "wallet", "password", "authenticator")

    fun matches(pkg: CharSequence?): Boolean {
        val name = pkg?.toString()?.lowercase(Locale.ROOT)?.takeIf { it.isNotBlank() } ?: return false
        if (exact.any { name == it || name.startsWith("$it.") }) return true
        return name.split('.').any { part ->
            fragments.any { part.contains(it) } ||
                part == "upi" || part.startsWith("upi") || part.endsWith("upi")
        }
    }

    private val clues = Regex(
        "otp|cvv|cvc|passcode|password|passwd|one.?time|verification.?code|security.?code|\\bpin\\b",
        RegexOption.IGNORE_CASE)

    /** An OTP, PIN, CVV or password box that Android did not flag as a password field. */
    fun looksLikeCredentialField(node: AccessibilityNodeInfo): Boolean {
        val text = listOfNotNull(node.viewIdResourceName, node.hintText, node.contentDescription)
            .joinToString(" ").replace(Regex("[_/:.\\-]"), " ")
        return text.isNotBlank() && clues.containsMatchIn(text)
    }
}
