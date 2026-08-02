/*
 * AnarchyCore
 * Copyright (c) 2026 AnarchyTeam
 * 
 * Do not send issue requests or pull requests.
 * Zero warranty. Zero support.
 */

package me.anarchy.core.command.commands

import me.anarchy.core.command.BaseCommand
import org.bukkit.command.CommandSender
import me.anarchy.core.util.GlobalUtils.sendMessage

class SpeedCommand : BaseCommand(
    "speed",
    "/speed <number>",
    "anarchycore.command.speed",
    "Turn up your fly speed"
) {

    override fun execute(sender: CommandSender, args: Array<String>) {
        getSenderAsPlayer(sender)?.let { player ->
            try {
                if (args.isNotEmpty()) {
                    val speed = args[0].toFloat()
                    if (speed <= 1) {
                        player.flySpeed = speed
                        sendMessage(player, "&3Fly speed set to&r&a %f", speed)
                    } else sendMessage(player, "Flying speed must not be above 1")
                } else {
                    sendMessage(sender, "&3Please note that the default flight speed is&r&a 0.1")
                    sendErrorMessage(sender, usage)
                }
            } catch (e: NumberFormatException) {
                sendErrorMessage(player, usage)
            }
        } ?: sendErrorMessage(sender, PLAYER_ONLY)
    }
}
