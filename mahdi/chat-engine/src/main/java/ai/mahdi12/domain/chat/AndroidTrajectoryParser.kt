package ai.mahdi12.domain.chat

import ai.mahdi12.data.media.InlineMediaStore
import android.util.Log

/** Keep the original Android entry point and its application-owned media cache. */
object TrajectoryParser : JsonTrajectoryParser(InlineMediaStore, { operation, error ->
    Log.e("TrajectoryParser", "$operation error: ${error.message}")
})
