/*
 * AnarchyCore
 * Copyright (c) 2026 AnarchyTeam
 * 
 * Do not send issue requests or pull requests.
 * Zero warranty. Zero support.
 */

package me.anarchy.core.command.commands

import me.anarchy.core.command.BaseCommand
import me.anarchy.core.command.CommandSection
import org.bukkit.command.CommandSender
import me.anarchy.core.util.GlobalUtils.sendMessage

class DiscordCommand(private val main: CommandSection) : BaseCommand(
    "discord",
    "/discord",
    "anarchycore.command.discord",
    "Shows a discord link"
) {

    override fun execute(sender: CommandSender, args: Array<String>) {
        val configSection = main.config
        val discordUrl = if (configSection != null) configSection.getString("Discord") ?: "" else ""
        sendMessage(sender, discordUrl)
    }
}
