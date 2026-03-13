package com.nirvana.fulcrum;

import com.nirvana.fulcrum.manager.ConfigManager;
import com.nirvana.fulcrum.manager.ListenerManager;
import net.md_5.bungee.api.plugin.Plugin;

import java.util.logging.Logger;

public class BungeeLoaderPlugin extends Plugin {

    public static Logger logger;
    public static BungeeLoaderPlugin instance;
    public static ConfigManager language;
    public static ConfigManager config;

    @Override
    public void onLoad() {
        logger = this.getLogger();
        instance = this;
        language = new ConfigManager("language.yml", this);
        config = new ConfigManager("config.yml", this);
    }

    @Override
    public void onEnable() {
        System.out.println("[Fulcrum] Loading plugin...");
        ListenerManager.register(this);
    }

    @Override
    public void onDisable() {
        System.out.println("[Fulcrum] Unloading plugin...");
    }

}
