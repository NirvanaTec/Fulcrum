package com.nirvana.fulcrum.command.commands.net;

import com.nirvana.fulcrum.api.sql.LoginMapper;
import com.nirvana.fulcrum.api.sql.netease.login.NeteaseLogin;
import com.nirvana.fulcrum.command.CommandBase;
import com.nirvana.fulcrum.command.commands.net.entities.EntityProxies;
import com.nirvana.fulcrum.entities.EntityResponse;
import com.nirvana.fulcrum.manager.ProxiesManager;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

import static com.nirvana.fulcrum.api.NApi.fantExtensions;

public class ProxiesCommand extends CommandBase {

    public ProxiesCommand() {
        super("Start Net Proxies", "proxy" , "proxies");
    }

    @Override
    public void execute(CommandSender commandSender, String[] strings) throws Exception {
        if (strings.length < 3) {
            this.sendPath("command.usage", commandSender, "%usage%", commands[0] + " <accountId> <gameId> <name>");
            return;
        }
        var account = getAccountSwitch(commandSender, strings[0]);
        if (account == null){
            return;
        }
        var jsonObject = fantExtensions.getToJson("/api/gameserver/launch?id=" + strings[1] + "&name=" + strings[2]);
        var res = new EntityResponse<EntityProxies>(jsonObject);
        var proxies = res.safeGet();
        proxies.neteaseLogin = account;
        ProxiesManager.addProxy(proxies);

    }

}
