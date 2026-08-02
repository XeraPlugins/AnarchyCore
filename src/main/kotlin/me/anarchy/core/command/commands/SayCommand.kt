/*
 * AnarchyCore
 * Copyright (c) 2026 AnarchyTeam
 * 
 * Do not send issue requests or pull requests.
 * Zero warranty. Zero support.
 */

package me.anarchy.core.command.commands

import me.anarchy.core.command.BaseCommand
import me.anarchy.core.util.GlobalUtils
import org.bukkit.Bukkit
import org.bukkit.command.CommandSender

class SayCommand : BaseCommand(
    "say",
    "/say <message>",
    "anarchycore.command.say",
    "Configurable say command"
) {

    override fun execute(sender: CommandSender, args: Array<String>) {
        if (args.isNotEmpty()) {
            val msg = GlobalUtils.translateChars(args.joinToString(" "))
            Bukkit.getOnlinePlayers().forEach { GlobalUtils.sendPrefixedComponent(it, msg) }
            GlobalUtils.sendPrefixedComponent(Bukkit.getServer().consoleSender, msg)
        } else sendErrorMessage(sender, "Message cannot be blank")
    }
}
