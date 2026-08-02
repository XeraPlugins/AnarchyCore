/*
 * AnarchyCore
 * Copyright (c) 2026 AnarchyTeam
 * 
 * Do not send issue requests or pull requests.
 * Zero warranty. Zero support.
 */

package me.anarchy.core

import me.anarchy.core.achievements.AchievementsListener
import me.anarchy.core.antiillegal.AntiIllegalMain
import me.anarchy.core.chat.ChatSection
import me.anarchy.core.listeners.KickListener
import me.anarchy.core.listeners.OpWhiteListListener
import me.anarchy.core.chat.AnnouncementTask
import me.anarchy.core.command.CommandSection
import me.anarchy.core.listeners.PlayerSettingsListener
import me.anarchy.core.database.GeneralDatabase
import me.anarchy.core.deathmessages.DeathMessageListener
import me.anarchy.core.dupe.DupeSection
import me.anarchy.core.home.HomeManager
import me.anarchy.core.patch.PatchSection
import me.anarchy.core.patch.EndExitPortalBuilder
import me.anarchy.core.patch.EndPortalBuilder
import me.anarchy.core.patch.EndPortalGateways
import me.anarchy.core.tablist.TabSection
import me.anarchy.core.tpa.TPASection
import me.anarchy.core.util.FoliaCompat
import me.anarchy.core.util.GlobalUtils

import me.anarchy.core.vote.VoteSection
import net.kyori.adventure.text.Component
import org.bukkit.Bukkit
import org.bukkit.Location
import org.bukkit.command.CommandSender
import org.bukkit.configuration.ConfigurationSection
import org.bukkit.configuration.file.YamlConfiguration
import org.bukkit.entity.Player
import org.bukkit.event.EventHandler
import org.bukkit.event.Listener
import org.bukkit.event.player.PlayerQuitEvent
import org.bukkit.plugin.java.JavaPlugin
import java.io.File
import java.util.concurrent.ConcurrentHashMap
import java.util.concurrent.CompletableFuture
import java.util.concurrent.Executors
import java.util.concurrent.ScheduledExecutorService
import java.util.concurrent.TimeUnit
import java.util.Collections
import java.util.IdentityHashMap
import java.util.logging.Level
import java.util.UUID

class Main : JavaPlugin(), Listener {

    companion object {
        @get:JvmName("retrieveMainInstance")
        lateinit var instance: Main
            private set
        @Volatile
        var prefix: String = ""
            private set
        lateinit var executorService: ScheduledExecutorService
            private set
    }

    internal val sections = mutableListOf<Section>()
    private val reloadables = mutableListOf<Reloadable>()
    private val configReloadLock = Any()
    @Volatile
    private var activeConfigReload: CompletableFuture<Void>? = null
    internal val violationManagers = mutableListOf<ViolationManager>()

    var startTime: Long = 0L
        private set

    val lastLocations = ConcurrentHashMap<UUID, Location>()
    val vanishedPlayers = ConcurrentHashMap.newKeySet<UUID>()
    private lateinit var vanishedFile: File
    private lateinit var vanishedStorage: YamlConfiguration

    fun canSeePlayer(viewer: Player, target: Player): Boolean {
        return viewer.uniqueId == target.uniqueId ||
            !vanishedPlayers.contains(target.uniqueId) ||
            viewer.isOp ||
            viewer.hasPermission("anarchycore.command.vanish") ||
            viewer.hasPermission("anarchycore.vanish.see")
    }

    fun visibleOnlinePlayers(sender: CommandSender): Collection<Player> {
        val viewer = sender as? Player ?: return Bukkit.getOnlinePlayers()
        return Bukkit.getOnlinePlayers().filter { canSeePlayer(viewer, it) }
    }

    fun setVanished(uuid: UUID, vanished: Boolean) {
        if (vanished) {
            vanishedPlayers.add(uuid)
        } else {
            vanishedPlayers.remove(uuid)
        }
        saveVanishedPlayers()
    }

    override fun onEnable() {
        Bukkit.getConsoleSender().sendMessage("\u00A73   ___    _        \u00A73___    _      \u00A77____                       ")
        Bukkit.getConsoleSender().sendMessage("\u00A73  ( _ )  | |__    \u00A73( _ )  | |_   \u00A77/ ___|   ___    _ __    ___ ")
        Bukkit.getConsoleSender().sendMessage("\u00A73  / _ \\  | '_ \\   \u00A73/ _ \\  | __| \u00A77| |      / _ \\  | '__|  / _ \\")
        Bukkit.getConsoleSender().sendMessage("\u00A73 | (_) | | |_) | \u00A73| (_) | | |_  \u00A77| |___  | (_) | | |    |  __/")
        Bukkit.getConsoleSender().sendMessage("\u00A73  \\___/  |_.__/   \u00A73\\___/   \\__|  \u00A77\\____|  \\___/  |_|     \\___|")
        Bukkit.getConsoleSender().sendMessage("")
        Bukkit.getConsoleSender().sendMessage("\u00A78+============================================================+")
        Bukkit.getConsoleSender().sendMessage("\u00A73  AnarchyCore \u00A75Kotlin Edition \u00A77| Folia Core Plugin                  ")
        Bukkit.getConsoleSender().sendMessage("\u00A78+============================================================+")
        Bukkit.getConsoleSender().sendMessage("\u00A72 v${pluginMeta.version}                              \u00A73by AnarchyTeam")
        Bukkit.getConsoleSender().sendMessage("")

        instance = this
        executorService = Executors.newScheduledThreadPool(4)
        startTime = System.currentTimeMillis()
        saveDefaultConfig()
        loadVanishedPlayers()
        prefix = config.getString("prefix", "&8[&9Anarchy&8]") ?: "&8[&9Anarchy&8]"
        logger.addHandler(LoggerHandler())
        Localization.loadLocalizations(dataFolder)

        GeneralDatabase.initialize(dataFolder.absolutePath)
        GlobalUtils.log(Level.INFO, "GeneralDatabase initialized successfully")

        Bukkit.getAsyncScheduler().runAtFixedRate(this, { violationManagers.forEach { it.decrementAll() } }, 0L, 1L, TimeUnit.SECONDS)
        Bukkit.getAsyncScheduler().runAtFixedRate(this, { AnnouncementTask().run() }, 10L, config.getInt("AnnouncementInterval").toLong(), TimeUnit.SECONDS)
        Bukkit.getGlobalRegionScheduler().runAtFixedRate(this, {
            Bukkit.getOnlinePlayers()
                .filter { it.uniqueId in vanishedPlayers }
                .forEach { player ->
                    FoliaCompat.schedule(player, this) {
                        if (player.isOnline && player.uniqueId in vanishedPlayers) {
                            player.sendActionBar(Component.text("You are currently in vanish"))
                        }
                    }
                }
        }, 20L, 40L)

        Bukkit.getGlobalRegionScheduler().runDelayed(this, {
            EndPortalBuilder(this).run()
        }, 200L)
        Bukkit.getGlobalRegionScheduler().runDelayed(this, {
            EndExitPortalBuilder(this).run()
        }, 200L)
        Bukkit.getGlobalRegionScheduler().runDelayed(this, {
            EndPortalGateways.EndExitGatewayBuilder(this).run()
        }, 200L)

        val toggles = config.getConfigurationSection("FeatureToggles")

        if (toggles?.getBoolean("Tablist", true) != false) register(TabSection(this))
        if (toggles?.getBoolean("Chat", true) != false) register(ChatSection(this))
        if (toggles?.getBoolean("TPA", true) != false) register(TPASection(this))
        if (toggles?.getBoolean("Home", true) != false) register(HomeManager(this))
        register(CommandSection(this))
        register(PatchSection(this) as Section)
        if (toggles?.getBoolean("Dupe", true) != false) register(DupeSection(this))
        if (toggles?.getBoolean("DeathMessages", true) != false) register(DeathMessageListener() as org.bukkit.event.Listener)
        if (toggles?.getBoolean("Achievements", true) != false) register(AchievementsListener())
        register(PlayerSettingsListener(this))
        register(OpWhiteListListener(this))
        register(KickListener(this))

        if (config.getBoolean("AntiIllegal.Enabled", true)) register(AntiIllegalMain(this))
        if (toggles?.getBoolean("Vote", true) != false) register(VoteSection(this))
        register(GeneralDatabase.getInstance())

        for (section in sections.toList()) {
            try {
                section.enable()
            } catch (e: Exception) {
                GlobalUtils.log(Level.SEVERE, "Failed to enable section %s. Please see stacktrace below for more info", section.name)
                e.printStackTrace()
            }
        }
        register(this)
    }

    @EventHandler
    fun onQuit(event: PlayerQuitEvent) {
        val uuid = event.player.uniqueId
        lastLocations.remove(uuid)
    }

    override fun onDisable() {
        violationManagers.clear()
        sections.forEach { it.disable() }
        sections.clear()
        reloadables.clear()
        saveVanishedPlayers()

        runCatching {
            GeneralDatabase.getInstance().close()
            GlobalUtils.log(Level.INFO, "GeneralDatabase closed successfully")
        }.onFailure { e ->
            if (e !is IllegalStateException) throw e
        }

        executorService.takeIf { !it.isShutdown }?.let { service ->
            service.shutdown()
            try {
                if (!service.awaitTermination(5, TimeUnit.SECONDS)) {
                    service.shutdownNow()
                }
            } catch (e: InterruptedException) {
                service.shutdownNow()
                Thread.currentThread().interrupt()
            }
        }
    }

    private fun loadVanishedPlayers() {
        vanishedFile = File(dataFolder, "vanished.yml")
        vanishedStorage = YamlConfiguration.loadConfiguration(vanishedFile)
        vanishedPlayers.clear()
        vanishedStorage.getStringList("players")
            .mapNotNull { runCatching { UUID.fromString(it) }.getOrNull() }
            .forEach(vanishedPlayers::add)
    }

    private fun saveVanishedPlayers() {
        if (!::vanishedStorage.isInitialized) return
        runCatching {
            vanishedStorage.set("players", vanishedPlayers.map(UUID::toString).sorted())
            vanishedStorage.save(vanishedFile)
        }.onFailure {
            logger.warning("Failed to save vanished players: ${it.message}")
        }
    }

    @Synchronized
    override fun reloadConfig() {
        super.reloadConfig()
        prefix = config.getString("prefix", "&8[&9Anarchy&8]") ?: "&8[&9Anarchy&8]"
        Localization.loadLocalizations(dataFolder)
        val reloaded = Collections.newSetFromMap(IdentityHashMap<Reloadable, Boolean>())
        sections.forEach { section ->
            val sectionConfig = config.getConfigurationSection(section.name)
            if (sectionConfig != null && reloaded.add(section)) section.reloadConfig()
        }
        reloadables.forEach { reloadable ->
            if (reloaded.add(reloadable)) reloadable.reloadConfig()
        }
    }

    fun reloadConfigOnGlobalScheduler(): CompletableFuture<Void> {
        synchronized(configReloadLock) {
            activeConfigReload?.takeUnless { it.isDone }?.let { return it }

            val future = CompletableFuture<Void>()
            activeConfigReload = future
            Bukkit.getGlobalRegionScheduler().run(this) {
                try {
                    reloadConfig()
                    future.complete(null)
                } catch (error: Throwable) {
                    future.completeExceptionally(error)
                } finally {
                    synchronized(configReloadLock) {
                        if (activeConfigReload === future) activeConfigReload = null
                    }
                }
            }
            return future
        }
    }

    fun register(vararg listeners: Listener) {
        listeners.forEach { listener ->
            server.pluginManager.registerEvents(listener, this)
            if (listener is Reloadable) reloadables.add(listener)
        }
    }

    fun register(section: Section) {
        check(getSectionByName(section.name) == null) { "Section has already been registered ${section.name}" }
        sections.add(section)
    }

    fun register(manager: ViolationManager) {
        if (violationManagers.contains(manager)) return
        violationManagers.add(manager)
        if (manager is Listener) register(manager as Listener)
    }

    fun registerReloadable(reloadable: Reloadable): Reloadable {
        reloadables.add(reloadable)
        return reloadable
    }

    fun getSectionConfig(section: Section): ConfigurationSection? {
        return config.getConfigurationSection(section.name)
    }

    fun getSectionDataFolder(section: Section): File {
        val dataFolder = File(getDataFolder(), section.name)
        if (!dataFolder.exists()) dataFolder.mkdirs()
        return dataFolder
    }

    fun getSectionByName(name: String): Section? {
        return sections.find { it.name == name }
    }

    fun getLastLocation(player: Player): Location? {
        return lastLocations[player.uniqueId]
    }
}
