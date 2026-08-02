/*
 * AnarchyCore
 * Copyright (c) 2026 AnarchyTeam
 * 
 * Do not send issue requests or pull requests.
 * Zero warranty. Zero support.
 */

package me.anarchy.core.achievements

import me.anarchy.core.Main
import me.anarchy.core.database.GeneralDatabase
import me.anarchy.core.util.FoliaCompat
import net.kyori.adventure.text.Component
import org.bukkit.Bukkit
import org.bukkit.entity.Player
import org.bukkit.event.EventHandler
import org.bukkit.event.Listener
import org.bukkit.event.player.PlayerAdvancementDoneEvent

class AchievementsListener : Listener {
    private val database = GeneralDatabase.getInstance()

    @EventHandler
    fun onAdvancement(event: PlayerAdvancementDoneEvent) {
        val msg = event.message() ?: return
        event.message(null)

        Bukkit.getGlobalRegionScheduler().runDelayed(Main.instance, {
            for (p in Bukkit.getOnlinePlayers()) {
                database.getPlayerHideBadgesAsync(p.name).thenAccept { hideBadges ->
                    if (hideBadges || !p.isOnline) return@thenAccept
                    FoliaCompat.schedule(p, Main.instance) {
                        if (p.isOnline) p.sendMessage(msg)
                    }
                }
            }
        }, 1L)
    }
}
