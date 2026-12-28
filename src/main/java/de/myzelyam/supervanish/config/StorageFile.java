/*
 * Copyright © 2015, Leon Mangler and the SuperVanish contributors
 *
 * This Source Code Form is subject to the terms of the Mozilla Public
 * License, v. 2.0. If a copy of the MPL was not distributed with this
 * file, You can obtain one at http://mozilla.org/MPL/2.0/.
 */

package de.myzelyam.supervanish.config;

import de.myzelyam.supervanish.SuperVanish;

import org.bukkit.configuration.InvalidConfigurationException;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.configuration.file.YamlConfiguration;

import java.io.File;
import java.io.IOException;
import java.util.logging.Level;

public class StorageFile implements PluginFile<FileConfiguration> {

    private final SuperVanish plugin;
    private String name;
    private File file;
    private FileConfiguration config;

    public StorageFile(String name, SuperVanish plugin) {
        this.name = name;
        this.plugin = plugin;
        setup();
    }

    @Override
    public String getName() {
        return name;
    }

    private void setup() {
        file = new File(plugin.getDataFolder().getPath() + File.separator
                + name + ".yml");
        config = new SynchronizedYamlConfiguration();
        try {
            if (file.exists()) config.load(file);
        } catch (IOException | InvalidConfigurationException e) {
            plugin.log(Level.SEVERE, "Cannot load " + file, e);
        }
        save();
    }

    @Override
    public void reload() {
        setup();
    }

    @Override
    public FileConfiguration getConfig() {
        return config;
    }

    @Override
    public synchronized void save() {
        try {
            config.save(file);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    /**
     * Folia's regions access the data from multiple threads at the same time. All other getters use the methods below.
     */
    private static class SynchronizedYamlConfiguration extends YamlConfiguration {

        @Override
        public synchronized Object get(String path, Object def) {
            return super.get(path, def);
        }

        @Override
        public synchronized void set(String path, Object value) {
            super.set(path, value);
        }

        @Override
        public synchronized String saveToString() {
            return super.saveToString();
        }
    }
}
