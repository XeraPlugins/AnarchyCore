/*
 * AnarchyCore
 * Copyright (c) 2026 AnarchyTeam
 * 
 * Do not send issue requests or pull requests.
 * Zero warranty. Zero support.
 */

package me.anarchy.core.command.commands

import me.anarchy.core.Main
import me.anarchy.core.command.BaseCommand
import me.anarchy.core.database.GeneralDatabase
import org.bukkit.command.CommandSender
import org.bukkit.entity.Player
import me.anarchy.core.util.GlobalUtils.sendPrefixedLocalizedMessage

class ToggleJoinMessagesCommand(private val plugin: Main) : BaseCommand(
    "togglejoinmessages",
    "/togglejoinmessages",
    "anarchycore.command.togglejoinmessages"
) {
    private val database = GeneralDatabase.getInstance()

    override fun execute(sender: CommandSender, args: Array<String>) {
        val player = sender as? Player ?: run {
            sender.sendMessage("This command can only be used by players.")
            return
        }

        val chatSection = Main.instance.getSectionByName("ChatControl") as? me.anarchy.core.chat.ChatSection ?: return
        val info = chatSection.getInfo(player) ?: return

        val currentValue = info.joinMessages
        val newValue = !currentValue

        info.joinMessages = newValue
        database.updateShowJoinMsg(player.name, newValue)

        val messageKey = if (newValue) "show_join_leave_messages_true" else "show_join_leave_messages_false"
        sendPrefixedLocalizedMessage(player, messageKey)
    }
}
