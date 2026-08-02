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
import me.anarchy.core.tablist.Utils
import org.bukkit.command.CommandSender

import me.anarchy.core.util.GlobalUtils.sendMessage

class UptimeCommand(private val plugin: Main) : BaseCommand(
    "uptime",
    "/uptime",
    "anarchycore.command.uptime",
    "Show the uptime of the server"
) {
    override fun execute(sender: CommandSender, args: Array<String>) {
        sendMessage(sender, "&3The server has had&r&a %s&r&3 uptime", Utils.getFormattedInterval(System.currentTimeMillis() - plugin.startTime))
    }
}
