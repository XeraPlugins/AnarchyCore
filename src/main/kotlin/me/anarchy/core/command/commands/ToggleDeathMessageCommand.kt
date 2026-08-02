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

import me.anarchy.core.util.GlobalUtils.sendMessage

class ToggleDeathMessageCommand(private val plugin: Main) : BaseCommand(
    "deathmessage",
    "/deathmessage",
    "anarchycore.command.deathmessage"
) {
    private val database: GeneralDatabase = GeneralDatabase.getInstance()

    override fun execute(sender: CommandSender, args: Array<String>) {
        val player = sender as? Player ?: run {
            sender.sendMessage("This command can only be used by players.")
            return
        }

        database.getPlayerHideDeathMessagesAsync(player.name).thenAccept { current ->
            val newValue = !current
            database.updateHideDeathMessages(player.name, newValue)

            if (newValue) {
                sendMessage(player, "&aYou will no longer see death messages.")
            } else {
                sendMessage(player, "&aYou will now see death messages.")
            }
        }
    }
}
