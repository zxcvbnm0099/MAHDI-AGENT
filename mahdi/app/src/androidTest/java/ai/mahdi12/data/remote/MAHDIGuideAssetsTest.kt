package ai.mahdi12.data.remote

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import kotlinx.coroutines.runBlocking
import org.junit.Assert.*
import org.junit.Test

class MAHDIGuideAssetsTest {
    @Test fun packagedSkillLinksToReadableWorkflowsAndAgentSettings() = runBlocking {
        val context = ApplicationProvider.getApplicationContext<Context>()
        fun asset(name: String) = context.assets.open("skills/mahdi/$name").bufferedReader().use { it.readText() }
        val skill = asset("SKILL.md")
        assertTrue(skill.startsWith("---\nname: mahdi\n"))
        assertTrue(skill.contains("references/app.md"))
        assertTrue(skill.contains("references/settings.md"))
        val app = asset("references/app.md")
        assertTrue(app.contains("/mahdi"))
        assertTrue(app.contains("/playground"))
        val settings = asset("references/settings.md")
        assertTrue(settings.contains("## Settings → Chat & navigation → Header shortcuts"))
        assertTrue(settings.contains("## Settings → Agents → Claude Code → MCP servers"))
        val permissions = settings.substringAfter("## Settings → Agents → Codex → Permissions\n", "").substringBefore("\n## ")
        assertTrue(permissions.contains("permission mode sandbox ask auto"))
        val cloud = MAHDIGuide.prepare(context, "Codex sandbox permissions", cloud = true)
        assertTrue(cloud.contains("Settings → Agents → Codex → Permissions"))
        assertFalse(cloud.contains("~/.mahdi/"))
    }
}
