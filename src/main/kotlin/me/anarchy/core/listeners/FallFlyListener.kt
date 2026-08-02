/*
 * AnarchyCore
 * Copyright (c) 2026 AnarchyTeam
 * 
 * Do not send issue requests or pull requests.
 * Zero warranty. Zero support.
 */

package me.anarchy.core.listeners

import me.anarchy.core.Main
import me.anarchy.core.ViolationManager
import me.anarchy.core.util.GlobalUtils
import org.bukkit.entity.Player
import org.bukkit.event.EventHandler
import org.bukkit.event.Listener
import org.bukkit.event.entity.EntityToggleGlideEvent

class FallFlyListener(main: Main) : ViolationManager(addAmount = 1, plugin = main), Listener {

    @EventHandler
    fun onGlide(event: EntityToggleGlideEvent) {
        val player = event.entity as? Player ?: return
        if (!event.isGliding) return

        val vls = getVLS(player.uniqueId)
        increment(player.uniqueId)
        if (vls > 10) {
            GlobalUtils.removeElytra(player)
            remove(player.uniqueId)
        }
    }
}
