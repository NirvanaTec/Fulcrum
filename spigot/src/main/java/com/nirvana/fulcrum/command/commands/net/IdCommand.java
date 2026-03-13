package com.nirvana.fulcrum.command.commands.net;

import com.nirvana.fulcrum.api.NApi;
import com.nirvana.fulcrum.api.sql.LoginMapper;
import com.nirvana.fulcrum.api.sql.netease.login.NeteaseLogin;
import com.nirvana.fulcrum.command.CommandBase;
import com.nirvana.fulcrum.command.commands.net.entities.EntityGame;
import com.nirvana.fulcrum.command.commands.net.entities.EntityGameUser;
import com.nirvana.fulcrum.entities.EntityResponse;
import com.nirvana.fulcrum.entities.EntityResponseBase;
import net.md_5.bungee.api.ChatColor;
import net.md_5.bungee.api.chat.ClickEvent;
import net.md_5.bungee.api.chat.HoverEvent;
import net.md_5.bungee.api.chat.hover.content.Text;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

import java.util.List;

import static com.nirvana.fulcrum.api.NApi.fantExtensions;

public class IdCommand extends CommandBase {

    public IdCommand() {
        super("Join Net Server", "id");
    }

    @Override
    public void execute(CommandSender commandSender, String[] strings) throws Exception {
        if (strings.length < 2) {
            this.sendPath("command.usage", commandSender, "%usage%", commands[0] + " <accountId> <gameId>");
            return;
        }
        if (getAccountSwitch(commandSender, strings[0]) == null){
            return;
        }
        var jsonObject = fantExtensions.getToJson("/api/gameserver/getlaunch?id=", strings[1]);
        var entity = new EntityResponse<EntityGame>(jsonObject);
        List<EntityGameUser> gameUsers = entity.data.gameUsers;
        for (int i = 0, gameUsersSize = gameUsers.size(); i < gameUsersSize; i++) {
            var gameUser = gameUsers.get(i);
            sendMessages(style -> {
                style.setColor(ChatColor.GREEN);
                style.setHoverEvent(new HoverEvent(
                        HoverEvent.Action.SHOW_TEXT,
                        new Text(gameUser.name)
                ));
            }, commandSender, i + ":" + gameUser.name);
        }
    }

}
