/*
 * AnarchyCore
 * Copyright (c) 2026 AnarchyTeam
 * 
 * Do not send issue requests or pull requests.
 * Zero warranty. Zero support.
 */

package me.anarchy.core

interface Section : Reloadable {
    fun enable()
    fun disable()
    val name: String
    val plugin: Main
}
