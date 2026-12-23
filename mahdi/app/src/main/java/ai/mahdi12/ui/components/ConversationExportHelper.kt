package ai.mahdi12.ui.components

import android.content.ContentValues
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.os.Environment
import android.provider.MediaStore
import android.util.Log
import android.widget.Toast
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.core.content.FileProvider
import ai.mahdi12.data.remote.AgyHubClient
import ai.mahdi12.domain.chat.TrajectoryEngine
import ai.mahdi12.domain.model.ChatMessage
import ai.mahdi12.domain.model.MessageRole
import ai.mahdi12.domain.model.ToolCall
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import ai.mahdi12.i18n.L

object ConversationExportHelper {
    private const val TAG = "ConversationExport"

    enum class ExportFormat(val extension: String, val mimeType: String, private val displayNameText: () -> String) {
        MARKDOWN("md", "text/markdown", { L.components.conversationExportHelper.markdownMd }),
        HTML("html", "text/html", { L.components.conversationExportHelper.standaloneHtmlHtml })
    ;
    val displayName: String get() = displayNameText()
}

    /**
     * Exports a conversation by ID, saving it to Downloads/MAHDI/Exports and opening it.
     * [loadAgentMessages]: set for a Claude / OpenCode / Codex chat, which loads its messages from that agent (its
     * errors are shown as they are); null for an Antigravity chat, which loads from the hub.
     */
    suspend fun exportConversation(
        context: Context,
        conversationId: String,
        title: String,
        format: ExportFormat,
        loadAgentMessages: (suspend () -> List<ChatMessage>)? = null,
        agyHubClient: AgyHubClient = AgyHubClient(),
        snackbarHostState: SnackbarHostState? = null
    ) = withContext(Dispatchers.IO) {
        try {
            val messages: List<ChatMessage> = if (loadAgentMessages != null) {
                loadAgentMessages()
            } else {
                // Fetch trajectory steps from hub and parse
                val stepsRes = agyHubClient.getCascadeTrajectorySteps(conversationId)
                if (stepsRes.isSuccess) {
                    val engine = TrajectoryEngine()
                    engine.ingestStepsDirect(stepsRes.getOrThrow(), conversationId)
                } else {
                    withContext(Dispatchers.Main) {
                        AppToastHelper.showToast(L.components.conversationExportHelper.failedToLoadConversationValue(stepsRes.exceptionOrNull()?.message), ChatToastType.ERROR)
                    }
                    return@withContext
                }
            }

            if (messages.isEmpty()) {
                withContext(Dispatchers.Main) {
                    AppToastHelper.showToast(L.components.conversationExportHelper.noMessagesToExport, ChatToastType.INFO)
                }
                return@withContext
            }

            val fileName = ConversationExportCore.sanitizeExportFileName(title, format.extension)

            val content = when (format) {
                ExportFormat.MARKDOWN -> ConversationExportCore.generateMarkdown(title, conversationId, messages)
                ExportFormat.HTML -> ConversationExportCore.generateHtml(title, conversationId, messages)
            }

            // Save to Downloads/MAHDI/Exports
            val (savedUri, mimeType, savedFileName) = saveToMAHDIExports(context, fileName, content, format.mimeType)

            withContext(Dispatchers.Main) {
                if (savedUri != null) {
                    if (snackbarHostState != null) {
                        val result = snackbarHostState.showSnackbar(
                            message = L.components.conversationExportHelper.savedfilenameSavedToDownloadsMAHDI(savedFileName),
                            actionLabel = L.common.open,
                            duration = SnackbarDuration.Short
                        )
                        if (result == SnackbarResult.ActionPerformed) {
                            openFile(context, savedUri, mimeType)
                        }
                    } else {
                        AppToastHelper.showToast(L.components.conversationExportHelper.savedfilenameSavedToDownloadsMAHDI(savedFileName), ChatToastType.SUCCESS)
                        openFile(context, savedUri, mimeType)
                    }
                } else {
                    AppToastHelper.showToast(L.components.conversationExportHelper.failedToSaveExportToDownloads, ChatToastType.ERROR)
                }
            }
        } catch (e: Exception) {
            Log.e(TAG, "Export failed: ${e.message}", e)
            withContext(Dispatchers.Main) {
                AppToastHelper.showToast(L.components.conversationExportHelper.exportErrorMessage(e.message), ChatToastType.ERROR)
            }
        }
    }

    private fun openFile(context: Context, uri: Uri, mimeType: String) {
        try {
            val intent = Intent(Intent.ACTION_VIEW).apply {
                setDataAndType(uri, mimeType.ifBlank { "*/*" })
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            val chooser = Intent.createChooser(intent, L.components.conversationExportHelper.openExportedConversation).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(chooser)
        } catch (e: Exception) {
            Log.w(TAG, "No default app to open file: ${e.message}")
            try {
                Toast.makeText(context, L.components.conversationExportHelper.noAppFoundToOpenFile, Toast.LENGTH_SHORT).show()
            } catch (_: Exception) {}
        }
    }

    private fun saveToMAHDIExports(
        context: Context,
        fileName: String,
        content: String,
        mimeType: String
    ): Triple<Uri?, String, String> {
        val bytes = content.toByteArray(Charsets.UTF_8)
        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                val contentValues = ContentValues().apply {
                    put(MediaStore.MediaColumns.DISPLAY_NAME, fileName)
                    put(MediaStore.MediaColumns.MIME_TYPE, mimeType)
                    put(MediaStore.MediaColumns.RELATIVE_PATH, "${Environment.DIRECTORY_DOWNLOADS}/MAHDI/Exports")
                    put(MediaStore.MediaColumns.IS_PENDING, 1)
                }

                val resolver = context.contentResolver
                val collection = MediaStore.Downloads.getContentUri(MediaStore.VOLUME_EXTERNAL_PRIMARY)
                val itemUri = resolver.insert(collection, contentValues) ?: return Triple(null, mimeType, fileName)

                resolver.openOutputStream(itemUri)?.use { out ->
                    out.write(bytes)
                    out.flush()
                }

                contentValues.clear()
                contentValues.put(MediaStore.MediaColumns.IS_PENDING, 0)
                resolver.update(itemUri, contentValues, null, null)

                return Triple(itemUri, mimeType, fileName)
            } else {
                val downloadsDir = File(Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS), "MAHDI/Exports")
                if (!downloadsDir.exists()) downloadsDir.mkdirs()
                val targetFile = File(downloadsDir, fileName)
                targetFile.writeBytes(bytes)

                val fileUri = try {
                    FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", targetFile)
                } catch (_: Exception) {
                    Uri.fromFile(targetFile)
                }
                return Triple(fileUri, mimeType, fileName)
            }
        } catch (e: Exception) {
            Log.e(TAG, "Failed saving to MAHDI/Exports: ${e.message}", e)
            return Triple(null, mimeType, fileName)
        }
    }
}
