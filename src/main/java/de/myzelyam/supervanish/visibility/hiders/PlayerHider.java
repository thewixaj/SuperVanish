/*
 * Copyright © 2015, Leon Mangler and the SuperVanish contributors
 *
 * This Source Code Form is subject to the terms of the Mozilla Public
 * License, v. 2.0. If a copy of the MPL was not distributed with this
 * file, You can obtain one at http://mozilla.org/MPL/2.0/.
 */

package de.myzelyam.supervanish.visibility.hiders;

import de.myzelyam.supervanish.SuperVanish;
import de.myzelyam.supervanish.utils.SchedulerUtil;

import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerQuitEvent;

import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

public abstract class PlayerHider implements Listener {

    protected final SuperVanish plugin;
    protected final Map<Player, Set<Player>> playerHiddenFromPlayersMap = new ConcurrentHashMap<>();

    public PlayerHider(SuperVanish plugin) {
        this.plugin = plugin;
        registerQuitListener();
    }

    public abstract String getName();

    public boolean isHidden(Player player, Player viewer) {
        if (player.getUniqueId().equals(viewer.getUniqueId())) return false;
        Set<Player> hiddenFromPlayers = playerHiddenFromPlayersMap.get(player);
        return hiddenFromPlayers != null && hiddenFromPlayers.contains(viewer);
    }

    public boolean isHidden(UUID playerUUID, Player viewer) {
        if (playerUUID.equals(viewer.getUniqueId())) return false;
        for (Map.Entry<Player, Set<Player>> entry : playerHiddenFromPlayersMap.entrySet()) {
            if (entry.getKey().getUniqueId().equals(playerUUID)) {
                return entry.getValue().contains(viewer);
            }
        }
        return false;
    }

    public boolean isHidden(String playerName, Player viewer) {
        if (playerName.equalsIgnoreCase(viewer.getName())) return false;
        for (Map.Entry<Player, Set<Player>> entry : playerHiddenFromPlayersMap.entrySet()) {
            if (entry.getKey().getName().equalsIgnoreCase(playerName)) {
                return entry.getValue().contains(viewer);
            }
        }
        return false;
    }

    /**
     * @return TRUE if the operation changed the state, FALSE if it did not
     */
    public boolean setHidden(Player player, Player viewer, boolean hidden) {
        Set<Player> hiddenFromPlayers = playerHiddenFromPlayersMap.computeIfAbsent(player,
                p -> ConcurrentHashMap.newKeySet());
        if (viewer == player) return false;
        return hidden ? hiddenFromPlayers.add(viewer) : hiddenFromPlayers.remove(viewer);
    }

    public Set<Player> getHiddenPlayerKeys() {
        return playerHiddenFromPlayersMap.keySet();
    }

    private void registerQuitListener() {
        plugin.getServer().getPluginManager().registerEvents(new Listener() {

            @EventHandler(priority = EventPriority.MONITOR)
            public void onQuit(final PlayerQuitEvent e) {
                SchedulerUtil.runLater(plugin, () -> {
                    playerHiddenFromPlayersMap.remove(e.getPlayer());
                    for (Set<Player> hiddenFromPlayers : playerHiddenFromPlayersMap.values()) {
                        hiddenFromPlayers.remove(e.getPlayer());
                    }
                }, 1);
            }
        }, plugin);
    }
}
