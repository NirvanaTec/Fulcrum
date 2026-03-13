package com.nirvana.fulcrum.manager;

import com.nirvana.fulcrum.command.commands.net.entities.EntityProxies;

import java.util.ArrayList;
import java.util.List;

public class ProxiesManager {

    public static List<EntityProxies> proxies = new ArrayList<>();

    public static void addProxy(EntityProxies proxy) {
        proxies.add(proxy);
    }

    public static void removeProxy(EntityProxies proxy) {
        proxies.remove(proxy);
    }

}
