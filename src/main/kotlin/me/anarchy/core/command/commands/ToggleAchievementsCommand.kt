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
import me.anarchy.core.util.FoliaCompat
import org.bukkit.command.CommandSender
import org.bukkit.entity.Player
import me.anarchy.core.util.GlobalUtils.sendMessage

class ToggleAchievementsCommand : BaseCommand(
    "achievements", 
    "/achievements", 
    "anarchycore.command.badges"
) {
    private val database = GeneralDatabase.getInstance()

    override fun execute(sender: CommandSender, args: Array<String>) {
        val player = sender as? Player ?: run {
            sender.sendMessage("This command can only be used by players.")
            return
        }

        database.getPlayerHideBadgesAsync(player.name).thenAcceptAsync { current ->
            val newValue = !current
            database.updateHideBadges(player.name, newValue)

            FoliaCompat.schedule(player, Main.instance) {
                sendMessage(player, if (newValue) "&aYou will no longer see other players achievements." else "&aYou will now see other players achievements.")
            }
        }
    }
}
