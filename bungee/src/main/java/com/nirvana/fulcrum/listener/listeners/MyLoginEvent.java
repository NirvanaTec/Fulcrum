package com.nirvana.fulcrum.listener.listeners;

import com.nirvana.fulcrum.listener.ListenerBase;
import net.md_5.bungee.api.chat.TextComponent;
import net.md_5.bungee.api.connection.PendingConnection;
import net.md_5.bungee.api.event.LoginEvent;
import net.md_5.bungee.api.event.PostLoginEvent;
import net.md_5.bungee.api.event.PreLoginEvent;
import net.md_5.bungee.event.EventHandler;

import static com.nirvana.fulcrum.BungeeLoaderPlugin.logger;

public class MyLoginEvent extends ListenerBase {

    @EventHandler
    public void onLogin(PreLoginEvent event) {
        var connection = event.getConnection();
        logger.info(
                "UUID: " + event.toString()
        );
    }

}
