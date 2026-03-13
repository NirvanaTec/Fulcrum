package com.nirvana.fulcrum.command.commands.neteaseLogin;

import com.nirvana.fulcrum.api.sql.LoginMapper;
import com.nirvana.fulcrum.api.sql.netease.login.NeteaseLogin;
import com.nirvana.fulcrum.api.sql.netease.login.entities.EntityNeteaseLogin;
import com.nirvana.fulcrum.command.CommandBase;
import com.nirvana.fulcrum.entities.EntityResponseBase;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

import static com.nirvana.fulcrum.api.NApi.fantExtensions;

public class LoginBase extends CommandBase {

    public final String type;
    public final String usage;

    public LoginBase(String type, String usage, String description, String... commands) {
        super(description, commands);
        this.type = type;
        this.usage = usage;
    }

    @Override
    public void execute(CommandSender commandSender, String[] strings) {
        if (!(commandSender instanceof Player player)) {
            sendPath("you.are.not.player", commandSender);
            return;
        }
        if (strings.length < 2) {
            this.sendPath("command.usage", commandSender, "%usage%", commands[0] + " " + usage);
            return;
        }
        try {
            var nid = LoginMapper.getIdByPlayer(player);
            this.sendPath("login.mode.login", commandSender, "%mode%", commands[0]);

            var entityNeteaseLogin = new EntityNeteaseLogin();
            entityNeteaseLogin.nid = nid;
            entityNeteaseLogin.account = strings[0];
            entityNeteaseLogin.password = strings[1];
            entityNeteaseLogin.type = type;
            entityNeteaseLogin = NeteaseLogin.login(entityNeteaseLogin);

            var jsonObject = fantExtensions.postJsonToJson("/api/gameaccount/autoLogin", entityNeteaseLogin);
            var entityResponse = new EntityResponseBase(jsonObject);
            this.sendPath("login.status", commandSender, "%status%", entityResponse.message);

        } catch (Exception e) {
            this.sendMessages(commandSender, "["+ commands[0] + "]:\n", e.toString());
        }
    }

}
