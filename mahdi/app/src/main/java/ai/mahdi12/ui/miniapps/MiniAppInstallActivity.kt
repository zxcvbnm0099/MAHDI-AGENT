package ai.mahdi12.ui.miniapps

import ai.mahdi12.redirectToAlphaPreview
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import ai.mahdi12.SafeComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import ai.mahdi12.theme.GeminiTheme

/**
 * MAHDI's mini app installer, the way Android's package installer is for .apk files: tapping an .agapp in
 * WhatsApp, Telegram, Gmail, Files, a browser's downloads or MAHDI's own file explorer (or sharing one to
 * "Mini app") opens this over the app it came from: install / update screen, then Open / Done.
 */
class MiniAppInstallActivity : SafeComponentActivity() {
    private var source by mutableStateOf<InstallSource?>(null)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        if (redirectToAlphaPreview()) return
        source = sourceOf(intent)
        if (source == null) { finish(); return }
        setContent {
            GeminiTheme {
                source?.let { s -> key(s) { PackageInstaller(s) { finish() } } }
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        sourceOf(intent)?.let { source = it }
    }

    private fun sourceOf(i: Intent?): InstallSource? {
        @Suppress("DEPRECATION")
        val uri: Uri? = when (i?.action) {
            Intent.ACTION_VIEW -> i.data
            Intent.ACTION_SEND -> i.getParcelableExtra(Intent.EXTRA_STREAM)
            else -> null
        }
        if (uri == null || (uri.scheme != "content" && uri.scheme != "file")) return null
        // another app can't point the installer at MAHDI's own private files (file:// or MAHDI's own providers)
        if (!ai.mahdi12.data.files.IncomingUriGuard.allowed(this, i, uri)) {
            ai.mahdi12.data.files.IncomingUriGuard.toastRefused(this)
            return null
        }
        return InstallSource.FromUri(uri)
    }

    override fun finish() {
        super.finish()
        @Suppress("DEPRECATION") overridePendingTransition(0, 0)
    }
}
