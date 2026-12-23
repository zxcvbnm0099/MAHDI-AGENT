package ai.mahdi12.data.receiver

import ai.mahdi12.SafeActivity
import android.os.Bundle

open class TermuxOpenActivity : SafeActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        try {
            intent?.let {
                TermuxOpenReceiver.handleOpen(this, it)
            }
        } finally {
            finish()
        }
    }
}
