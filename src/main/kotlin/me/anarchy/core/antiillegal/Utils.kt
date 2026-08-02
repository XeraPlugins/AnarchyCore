/*
 * AnarchyCore
 * Copyright (c) 2026 AnarchyTeam
 * 
 * Do not send issue requests or pull requests.
 * Zero warranty. Zero support.
 */

package me.anarchy.core.antiillegal

import me.anarchy.core.antiillegal.AntiIllegalMain
import org.bukkit.entity.ArmorStand
import org.bukkit.inventory.EntityEquipment
import org.bukkit.inventory.ItemStack

object Utils {
    @JvmStatic
    fun checkStand(stand: ArmorStand, main: AntiIllegalMain) {
        val eq: EntityEquipment = stand.equipment
        main.checkFixItem(eq.itemInMainHand, null)
        main.checkFixItem(eq.itemInOffHand, null)
        for (item in eq.armorContents) main.checkFixItem(item, null)
    }
}
