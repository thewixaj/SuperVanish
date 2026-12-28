/*
 * Copyright © 2015, Leon Mangler and the SuperVanish contributors
 *
 * This Source Code Form is subject to the terms of the Mozilla Public
 * License, v. 2.0. If a copy of the MPL was not distributed with this
 * file, You can obtain one at http://mozilla.org/MPL/2.0/.
 */

package de.myzelyam.supervanish.listeners;

import com.destroystokyo.paper.event.entity.EntityAddToWorldEvent;
import de.myzelyam.supervanish.SuperVanish;
import de.myzelyam.supervanish.features.NightVision;
import de.myzelyam.supervanish.utils.SchedulerUtil;
import org.bukkit.Bukkit;
import org.bukkit.World;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerChangedWorldEvent;
import org.bukkit.event.player.PlayerQuitEvent;

import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Folia doesn't call the PlayerChangedWorldEvent, so this tells the affected parts of SuperVanish about world changes
 */
public class FoliaWorldChangeListener implements Listener {

    private final SuperVanish plugin;
    private final WorldChangeListener worldChangeListener;
    private final Map<UUID, World> lastWorlds = new ConcurrentHashMap<>();

    public FoliaWorldChangeListener(SuperVanish plugin, WorldChangeListener worldChangeListener) {
        this.plugin = plugin;
        this.worldChangeListener = worldChangeListener;
        for (Player p : Bukkit.getOnlinePlayers())
            lastWorlds.put(p.getUniqueId(), p.getWorld());
    }

    @EventHandler(priority = EventPriority.MONITOR)
    public void onWorldAdd(EntityAddToWorldEvent e) {
        if (!(e.getEntity() instanceof Player)) return;
        Player p = (Player) e.getEntity();
        World from = lastWorlds.put(p.getUniqueId(), p.getWorld());
        if (from == null || from.equals(p.getWorld())) return;
        // the teleport is still in progress at this point
        SchedulerUtil.runLater(plugin, p, () -> {
            PlayerChangedWorldEvent event = new PlayerChangedWorldEvent(p, from);
            worldChangeListener.onWorldChange(event);
            NightVision nightVision = plugin.getFeatureMgr().getFeature(NightVision.class);
            if (nightVision != null) nightVision.onWorldChange(event);
        }, 1);
    }

    @EventHandler(priority = EventPriority.MONITOR)
    public void onQuit(PlayerQuitEvent e) {
        lastWorlds.remove(e.getPlayer().getUniqueId());
    }
}
