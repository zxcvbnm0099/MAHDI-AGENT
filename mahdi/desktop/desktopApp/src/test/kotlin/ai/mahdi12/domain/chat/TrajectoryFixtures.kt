package ai.mahdi12.domain.chat

import ai.mahdi12.data.media.DesktopInlineMediaCache

/** Same uninitialized disk state as Android local tests before Application.onCreate. */
internal fun TrajectoryEngine(toolPreviews: Boolean = false) = TrajectoryEngine(
    cache = DesktopInlineMediaCache(null),
    modelForName = { null },
    sizeLabel = { "$it B" },
    files = { _, _ -> emptyList() },
    toolPreviews = toolPreviews,
)
