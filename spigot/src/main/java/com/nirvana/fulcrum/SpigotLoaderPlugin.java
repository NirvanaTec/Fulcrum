package com.nirvana.fulcrum;

import com.nirvana.fulcrum.api.NApi;
import com.nirvana.fulcrum.manager.CommandManager;
import com.nirvana.fulcrum.manager.ConfigManager;
import com.nirvana.fulcrum.manager.ListenerManager;
import com.nirvana.fulcrum.manager.MapperManager;
import org.bukkit.Bukkit;
import org.bukkit.plugin.java.JavaPlugin;

import java.io.IOException;
import java.util.logging.Logger;

public class SpigotLoaderPlugin extends JavaPlugin {

    public static Logger logger;
    public static SpigotLoaderPlugin instance;
    public static ConfigManager language;
    public static ConfigManager config;

    @Override
    @SuppressWarnings("CallToPrintStackTrace")
    public void onLoad() {
        try {
            logger = this.getLogger();
            instance = this;
            language = new ConfigManager("language.yml", this);
            config = new ConfigManager("config.yml", this);
            NApi.init();
        } catch (Exception e) {
            logger.severe(e.getMessage());
            e.printStackTrace();
            Bukkit.shutdown();
        }
    }

    @Override
    @SuppressWarnings("CallToPrintStackTrace")
    public void onEnable() {
        try {
            System.out.println("[Fulcrum] Loading plugin...");
            MapperManager.register();
            CommandManager.register(this);
            ListenerManager.register(this);
            new Thread(() -> {
                try {
                    NApi.create();
                } catch (Exception e) {
                    logger.severe(e.getMessage());
                    e.printStackTrace();
                    Bukkit.shutdown();
                }
            }).start();
        } catch (Exception e) {
            logger.severe(e.getMessage());
            e.printStackTrace();
            Bukkit.shutdown();
        }
    }

    @Override
    @SuppressWarnings("CallToPrintStackTrace")
    public void onDisable() {
        System.out.println("[Fulcrum] Unloading plugin...");
        try {
            new Thread(() -> {
                try {
                    NApi.cloneFant();
                } catch (Exception e) {
                    logger.severe(e.getMessage());
                    e.printStackTrace();
                    Bukkit.shutdown();
                }
            });
        } catch (Exception e) {
            logger.severe(e.getMessage());
            e.printStackTrace();
            Bukkit.shutdown();
        }
    }

}
