/*
 * AnarchyCore
 * Copyright (c) 2026 AnarchyTeam
 * 
 * Do not send issue requests or pull requests.
 * Zero warranty. Zero support.
 */

package me.anarchy.core

interface IStorage<T, F> {
    fun save(data: T, id: F)
    fun load(id: F): T
    fun delete(id: F)
}
