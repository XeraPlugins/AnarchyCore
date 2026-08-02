/*
 * AnarchyCore
 * Copyright (c) 2026 AnarchyTeam
 * 
 * Do not send issue requests or pull requests.
 * Zero warranty. Zero support.
 */

package me.anarchy.core.antiillegal

import me.anarchy.core.antiillegal.Check
import org.bukkit.inventory.ItemStack

class OverStackCheck : Check {

    override fun check(item: ItemStack?): Boolean {
        item ?: return false
        val vanillaMaxStack = item.type.maxStackSize
        return item.amount > vanillaMaxStack
    }

    override fun shouldCheck(item: ItemStack?): Boolean = true

    override fun fix(item: ItemStack?) {
        item ?: return
        val vanillaMaxStack = item.type.maxStackSize
        item.amount = vanillaMaxStack
    }
}
