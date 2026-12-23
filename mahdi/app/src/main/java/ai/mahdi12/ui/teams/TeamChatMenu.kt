package ai.mahdi12.ui.teams

import ai.mahdi12.ui.components.ChatMenuDivider
import ai.mahdi12.ui.components.ChatMenuRow
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Groups
import androidx.compose.material.icons.outlined.PersonAdd
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import ai.mahdi12.data.teams.TeamCore
import ai.mahdi12.domain.model.Conversation
import ai.mahdi12.ui.chat.ChatViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import ai.mahdi12.i18n.L

/** A chat handed to a member from the chat's ⋮ menu (docs/teams/03-conversations.md § DMs). */
object TeamChatMenu {
    data class Action(val adopt: Boolean, val conv: Conversation, val task: Boolean = false)
    val action = MutableStateFlow<Action?>(null)
}

/** The Teams items of a chat's ⋮ menu: "Continue with a member…" and "Make this chat a member's…". */
@Composable
fun TeamChatMenuItems(conv: Conversation, onClose: () -> Unit) {
    val members by TeamCore.members.collectAsState()
    if (!TeamCore.attached || members.isEmpty() || conv.readOnly) return
    ChatMenuDivider()
    if (TeamCore.memberOfChat(conv.id) != null) {
        // A member's chat continues in a fresh chat with a summary.
        ChatMenuRow(L.teams.teamChatMenu.startFreshNow, Icons.Outlined.Groups) {
            onClose()
            if (TeamCore.startFreshNext(conv.id)) ai.mahdi12.ui.components.AppToastHelper.showToast(
                L.teams.teamChatMenu.yourNextMessageContinuesInA, ai.mahdi12.ui.components.ChatToastType.INFO)
        }
        return
    }
    ChatMenuRow(L.teams.teamChatMenu.continueWithAMember, Icons.Outlined.Groups) {
        onClose()
        TeamChatMenu.action.value = TeamChatMenu.Action(adopt = false, conv = conv)
    }
    ChatMenuRow(L.teams.teamChatMenu.giveAsTask, Icons.Outlined.Groups) {
        onClose()
        TeamChatMenu.action.value = TeamChatMenu.Action(adopt = false, conv = conv, task = true)
    }
    if (members.any { it.agentKind == conv.agent }) {
        ChatMenuRow(L.teams.teamChatMenu.makeThisChatAMembers, Icons.Outlined.PersonAdd) {
            onClose()
            TeamChatMenu.action.value = TeamChatMenu.Action(adopt = true, conv = conv)
        }
    }
}

/** The member picker those items open (lives on the chat screen: the menu itself closes first). */
@Composable
fun TeamChatMenuDialogs(vm: ChatViewModel) {
    val action by TeamChatMenu.action.collectAsState()
    val a = action ?: return
    if (a.task) {
        val msgs = if (vm.currentConversation.value?.id == a.conv.id) vm.messages.value else emptyList()
        val tail = remember(a) { ai.mahdi12.data.teams.run.FreshChats.transcriptOf(msgs, maxChars = 6_000) }
        NewTaskDialog(presetBrief = L.teams.teamChatMenu.takeOverTheWorkOfMy(a.conv.title.take(60), tail),
            onDismiss = { TeamChatMenu.action.value = null }, onCreated = { TeamsNav.openTask(it) })
        return
    }
    val members by TeamCore.members.collectAsState()
    val choices = if (a.adopt) members.filter { it.agentKind == a.conv.agent } else members
    MemberPickDialog(choices, onDismiss = { TeamChatMenu.action.value = null }) { m ->
        TeamChatMenu.action.value = null
        if (a.adopt) {
            TeamCore.adoptChat(a.conv.id, m.id)
                .onSuccess { ai.mahdi12.ui.components.AppToastHelper.showToast(L.teams.teamChatMenu.thisChatIsNowNameS(m.name), ai.mahdi12.ui.components.ChatToastType.INFO) }
                .onFailure { ai.mahdi12.ui.components.AppToastHelper.showToast(it.message ?: L.teams.teamChatMenu.couldNotHandOverTheChat, ai.mahdi12.ui.components.ChatToastType.ERROR) }
        } else if (a.conv.agent == ai.mahdi12.domain.model.AgentKind.LOCAL) {
            TeamsNav.showUnsupportedAgent()
        } else {
            val msgs = if (vm.currentConversation.value?.id == a.conv.id) vm.messages.value else emptyList()
            TeamCore.continueWith(m.id, a.conv, msgs)
        }
    }
}
