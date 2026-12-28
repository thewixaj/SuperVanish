/*
 * Copyright © 2015, Leon Mangler and the SuperVanish contributors
 *
 * This Source Code Form is subject to the terms of the Mozilla Public
 * License, v. 2.0. If a copy of the MPL was not distributed with this
 * file, You can obtain one at http://mozilla.org/MPL/2.0/.
 */

package de.myzelyam.supervanish.utils;

import org.bukkit.Bukkit;
import org.bukkit.entity.Entity;
import org.bukkit.plugin.Plugin;

import java.util.concurrent.TimeUnit;

/**
 * Schedules tasks with the BukkitScheduler on regular servers and with the region schedulers on Folia and its
 * forks (e.g. Canvas), where the BukkitScheduler throws an UnsupportedOperationException
 */
public class SchedulerUtil {

    private static final boolean FOLIA = isClassPresent("io.papermc.paper.threadedregions.RegionizedServer");

    private SchedulerUtil() {
    }

    /**
     * @return TRUE if the server uses regionized multithreading (Folia, Canvas, ...), FALSE otherwise
     */
    public static boolean isFolia() {
        return FOLIA;
    }

    /**
     * @return TRUE if the current thread may access the entity, always TRUE on servers with a single main thread
     */
    public static boolean isOwnedByCurrentThread(Entity entity) {
        return !FOLIA || Bukkit.isOwnedByCurrentRegion(entity);
    }

    /**
     * Runs the task immediately if the current thread may access the entity, otherwise on the entity's next tick
     */
    public static void run(Plugin plugin, Entity entity, Runnable task) {
        if (isOwnedByCurrentThread(entity)) task.run();
        else runLater(plugin, entity, task, 1);
    }

    /**
     * Runs the task on the thread which owns the entity, it's dropped if the entity is removed before that on Folia
     */
    public static void runLater(Plugin plugin, Entity entity, Runnable task, long delay) {
        if (FOLIA) entity.getScheduler().execute(plugin, task, null, delay);
        else plugin.getServer().getScheduler().runTaskLater(plugin, task, delay);
    }

    /**
     * Runs the task on the main thread or on Folia's global region, which doesn't own any entities
     */
    public static void runLater(Plugin plugin, Runnable task, long delay) {
        if (FOLIA) Bukkit.getGlobalRegionScheduler().runDelayed(plugin, t -> task.run(), delay);
        else plugin.getServer().getScheduler().runTaskLater(plugin, task, delay);
    }

    /**
     * Repeats the task on the main thread or on Folia's global region, which doesn't own any entities
     *
     * @return cancels the task when run
     */
    public static Runnable runTimer(Plugin plugin, Runnable task, long delay, long period) {
        if (FOLIA) return Bukkit.getGlobalRegionScheduler()
                .runAtFixedRate(plugin, t -> task.run(), Math.max(1, delay), period)::cancel;
        return plugin.getServer().getScheduler().runTaskTimer(plugin, task, delay, period)::cancel;
    }

    public static void runTimerAsync(Plugin plugin, Runnable task, long delay, long period) {
        if (FOLIA) Bukkit.getAsyncScheduler()
                .runAtFixedRate(plugin, t -> task.run(), delay * 50, period * 50, TimeUnit.MILLISECONDS);
        else plugin.getServer().getScheduler().runTaskTimerAsynchronously(plugin, task, delay, period);
    }

    /**
     * Cancels all tasks except for the ones which wait for an entity on Folia, those can't be cancelled collectively
     */
    public static void cancelTasks(Plugin plugin) {
        if (FOLIA) {
            Bukkit.getGlobalRegionScheduler().cancelTasks(plugin);
            Bukkit.getAsyncScheduler().cancelTasks(plugin);
        } else plugin.getServer().getScheduler().cancelTasks(plugin);
    }

    private static boolean isClassPresent(String name) {
        try {
            Class.forName(name);
            return true;
        } catch (ClassNotFoundException e) {
            return false;
        }
    }
}
