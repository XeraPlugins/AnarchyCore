/*
 * AnarchyCore
 * Copyright (c) 2026 AnarchyTeam
 * 
 * Do not send issue requests or pull requests.
 * Zero warranty. Zero support.
 */

package me.anarchy.core.command.commands

import me.anarchy.core.Localization
import me.anarchy.core.command.BaseCommand
import org.bukkit.command.CommandSender
import org.bukkit.entity.Player
import me.anarchy.core.util.GlobalUtils.sendMessage
import me.anarchy.core.util.GlobalUtils.translateChars

class HelpCommand : BaseCommand(
    "help",
    "/help",
    "anarchycore.command.help",
    "Displays a custom help menu"
) {

    override fun execute(sender: CommandSender, args: Array<String>) {
        val player = sender as? Player ?: run {
            sendMessage(sender, "&cYou must be a player")
            return
        }
        val loc = Localization.getLocalization("en")
        val helpMsg = translateChars(loc.getStringList("HelpMessage").joinToString("\n"))
        player.sendMessage(helpMsg)
    }
}
