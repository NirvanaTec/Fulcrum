package com.nirvana.fulcrum.command.commands.neteaseLogin;

import com.nirvana.fulcrum.api.sql.LoginMapper;
import com.nirvana.fulcrum.api.sql.netease.login.NeteaseLogin;
import com.nirvana.fulcrum.api.sql.netease.login.entities.EntityNeteaseLogin;
import com.nirvana.fulcrum.command.CommandBase;
import com.nirvana.fulcrum.entities.EntityResponseBase;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

import static com.nirvana.fulcrum.api.NApi.fantExtensions;

public class CookieCommand extends CommandBase {

    public CookieCommand() {
        super("Login Netease Cookie/Auth", "cookie", "auth");
    }

    @Override
    public void execute(CommandSender commandSender, String[] strings) {
        if (!(commandSender instanceof Player player)) {
            sendPath("you.are.not.player", commandSender);
            return;
        }
        if (strings.length < 1) {
            this.sendPath("command.usage", commandSender, "%usage%", commands[0] + " <cookie>");
            return;
        }
        try {

            var nid = LoginMapper.getIdByPlayer(player);
            this.sendPath("login.mode.login", commandSender, "%mode%", commands[0]);

            var entityNeteaseLogin = new EntityNeteaseLogin();
            entityNeteaseLogin.nid = nid;
            entityNeteaseLogin.account = strings[0];
            entityNeteaseLogin.password = strings[0];
            entityNeteaseLogin.type = "cookie";
            entityNeteaseLogin = NeteaseLogin.login(entityNeteaseLogin);

            var jsonObject = fantExtensions.postToJson("/api/gameaccount/autoLogin", entityNeteaseLogin);
            var entityResponse = new EntityResponseBase(jsonObject);
            this.sendPath("status", commandSender, "%status%", entityResponse.message);

        } catch (Exception e) {
            this.sendMessages(commandSender, "["+ commands[0] + "]:\n", e.toString());
        }
    }

}
