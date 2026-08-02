/*
 * AnarchyCore
 * Copyright (c) 2026 AnarchyTeam
 * 
 * Do not send issue requests or pull requests.
 * Zero warranty. Zero support.
 */

package me.anarchy.core.home

import org.bukkit.Location

data class Home(
    val name: String,
    val worldName: String,
    val location: Location
)
