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
import org.bukkit.Bukkit
import org.bukkit.command.CommandSender
import org.bukkit.entity.Player

import me.anarchy.core.util.GlobalUtils.sendMessage
import me.anarchy.core.util.GlobalUtils.sendPrefixedLocalizedMessage

class VanishCommand(private val main: Main) : BaseCommand(
    "vanish",
    "/vanish",
    "anarchycore.command.vanish",
    "Toggle vanish mode"
) {
    
    override fun execute(sender: CommandSender, args: Array<String>) {
        if (sender !is Player) {
            sendMessage(sender, "&cYou must be a player to use this command.")
            return
        }

        if (!sender.hasPermission("anarchycore.command.vanish") && !sender.isOp()) {
            sendMessage(sender, "&cYou do not have permissions to use this command.")
            return
        }

        val isVanished = main.vanishedPlayers.contains(sender.uniqueId)

        if (isVanished) {
            for (onlinePlayer in Bukkit.getOnlinePlayers()) {
                onlinePlayer.showPlayer(main, sender)
            }
            main.setVanished(sender.uniqueId, false)
            sendPrefixedLocalizedMessage(sender, "vanish_false")
        } else {
            main.setVanished(sender.uniqueId, true)
            for (onlinePlayer in Bukkit.getOnlinePlayers()) {
                if (!main.canSeePlayer(onlinePlayer, sender)) {
                    onlinePlayer.hidePlayer(main, sender)
                }
            }
            sendPrefixedLocalizedMessage(sender, "vanish_true")
        }
    }
}
