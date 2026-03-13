package com.nirvana.fulcrum.manager;

import com.nirvana.fulcrum.listener.listeners.MyLoginEvent;
import net.md_5.bungee.api.plugin.Listener;
import net.md_5.bungee.api.plugin.Plugin;

import java.util.ArrayList;
import java.util.List;

public class ListenerManager {

    private static final List<Listener> listeners = new ArrayList<>();

    static {
        listeners.add(new MyLoginEvent());
    }

    public static void register(Plugin plugin) {
        for (Listener listener : listeners) {
            plugin.getProxy().getPluginManager().registerListener(plugin, listener);
        }
    }

}
