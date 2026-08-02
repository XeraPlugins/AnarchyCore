/*
 * AnarchyCore
 * Copyright (c) 2026 AnarchyTeam
 * 
 * Do not send issue requests or pull requests.
 * Zero warranty. Zero support.
 */

package me.anarchy.core.command

import me.anarchy.core.Main
import me.anarchy.core.Section
import org.bukkit.configuration.ConfigurationSection

class CommandSection(override val plugin: Main) : Section {
    var commandHandler: CommandHandler? = null
    var config: ConfigurationSection? = null

    override fun enable() {
        commandHandler = CommandHandler(this)
        config = plugin.getSectionConfig(this)
        commandHandler?.registerCommands()
    }

    override fun disable() {}

    override val name: String = "Commands"

    override fun reloadConfig() {
        config = plugin.getSectionConfig(this)
    }
}
