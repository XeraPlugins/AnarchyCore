/*
 * AnarchyCore
 * Copyright (c) 2026 AnarchyTeam
 * 
 * Do not send issue requests or pull requests.
 * Zero warranty. Zero support.
 */

package me.anarchy.core.listeners

import me.anarchy.core.Main

import me.anarchy.core.util.FoliaCompat
import me.anarchy.core.util.GlobalUtils
import org.bukkit.entity.Entity
import org.bukkit.entity.EntityType
import org.bukkit.event.EventHandler
import org.bukkit.event.Listener
import org.bukkit.event.entity.EntityPortalEnterEvent
import java.util.Arrays

class EntitySwitchWorldListener(private val main: Main) : Listener {
    private val blacklist = EntityType.entries.filter { 
        it.name.contains("BOAT") || it.name.contains("MINECART") 
    }.toMutableSet().apply {
        add(EntityType.ITEM)
    }

    @EventHandler
    fun onEntitySwitchWorld(event: EntityPortalEnterEvent) {
        val entity = event.entity
        if (blacklist.contains(entity.type)) {
            FoliaCompat.schedule(entity, main) { entity.remove() }
        }
    }
}
