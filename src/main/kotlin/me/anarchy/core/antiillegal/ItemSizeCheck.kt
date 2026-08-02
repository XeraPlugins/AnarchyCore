/*
 * AnarchyCore
 * Copyright (c) 2026 AnarchyTeam
 * 
 * Do not send issue requests or pull requests.
 * Zero warranty. Zero support.
 */

package me.anarchy.core.antiillegal

import me.anarchy.core.util.GlobalUtils
import org.bukkit.Material
import org.bukkit.inventory.ItemStack

final class ItemSizeCheck(maxSize: Int) : Check {
    @Volatile
    private var maxSize = maxSize

    fun updateMaxSize(maxSize: Int) {
        this.maxSize = maxSize
    }

    override fun check(item: ItemStack?): Boolean {
        item ?: return false
        return GlobalUtils.calculateItemSize(item) > maxSize
    }

    override fun shouldCheck(item: ItemStack?): Boolean {
        return item != null && item.type != Material.AIR && item.hasItemMeta()
    }

    override fun fix(item: ItemStack?) {
        item?.amount = 0
    }

}
