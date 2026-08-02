/*
 * AnarchyCore
 * Copyright (c) 2026 AnarchyTeam
 * 
 * Do not send issue requests or pull requests.
 * Zero warranty. Zero support.
 */

package me.anarchy.core.command.commands

import me.anarchy.core.command.BaseCommand
import org.bukkit.GameMode
import org.bukkit.command.CommandSender
import org.bukkit.entity.Player

class GmCreativeCommand : BaseCommand(
    "gmc",
    "/gmc",
    "anarchycore.command.gmc",
    "Simple way to change your gamemode to Creative"
) {

    override fun execute(sender: CommandSender, args: Array<String>) {
        getSenderAsPlayer(sender)?.let { player ->
            if (player.hasPermission("anarchycore.command.gmc") || player.isOp || player.hasPermission("*")) {
                player.gameMode = GameMode.CREATIVE
            }
        } ?: sendErrorMessage(sender, PLAYER_ONLY)
    }
}
