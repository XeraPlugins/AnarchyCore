/*
 * AnarchyCore
 * Copyright (c) 2026 AnarchyTeam
 * 
 * Do not send issue requests or pull requests.
 * Zero warranty. Zero support.
 */

package me.anarchy.core.listeners

import me.anarchy.core.tablist.TabSection
import me.anarchy.core.util.FoliaCompat
import org.bukkit.event.EventHandler
import org.bukkit.event.Listener
import org.bukkit.event.player.PlayerJoinEvent

class TablistPlayerJoinListener(private val tabSection: TabSection) : Listener {
    @EventHandler
    fun onJoin(event: PlayerJoinEvent) {
        val player = event.player
        val plugin = tabSection.main
        FoliaCompat.scheduleDelayed(player, plugin, Runnable {
            if (player.isOnline) tabSection.setTab(player)
        }, 5L)
    }
}
