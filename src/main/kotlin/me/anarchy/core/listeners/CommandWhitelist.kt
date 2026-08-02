/*
 * AnarchyCore
 * Copyright (c) 2026 AnarchyTeam
 * 
 * Do not send issue requests or pull requests.
 * Zero warranty. Zero support.
 */

package me.anarchy.core.listeners

import me.anarchy.core.chat.ChatSection
import me.anarchy.core.util.GlobalUtils.sendPrefixedLocalizedMessage
import org.bukkit.event.EventHandler
import org.bukkit.event.Listener
import org.bukkit.event.player.PlayerCommandPreprocessEvent

class CommandWhitelist(private val main: ChatSection) : Listener {

    @EventHandler
    fun onCommand(event: PlayerCommandPreprocessEvent) {
        if (event.player.isOp) return
        val allowedCommands = main.config?.getStringList("CommandWhitelist") ?: emptyList()
        val command = event.message.split(" ")[0].lowercase()
        val isAllowed = allowedCommands.any { it.lowercase() == command }
        if (!isAllowed) {
            event.isCancelled = true
            sendPrefixedLocalizedMessage(event.player, "cmdwhitelist_cmd_not_allowed", command)
        }
    }
}
