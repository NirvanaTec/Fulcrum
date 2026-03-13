package com.nirvana.fulcrum.manager;

import com.nirvana.fulcrum.listener.listeners.LoginEvent;
import org.bukkit.event.Listener;
import org.bukkit.plugin.Plugin;

import java.util.ArrayList;
import java.util.List;

public class ListenerManager {

    private static final List<Listener> listeners = new ArrayList<>();

    static {
        listeners.add(new LoginEvent());
    }

    public static void register(Plugin plugin) {
        for (Listener listener : listeners) {
            plugin.getServer().getPluginManager().registerEvents(listener, plugin);
        }
    }

}
