package com.nirvana.fulcrum.command.commands.neteaseLogin;

import com.nirvana.fulcrum.api.sql.LoginMapper;
import com.nirvana.fulcrum.api.sql.netease.login.NeteaseLogin;
import com.nirvana.fulcrum.command.CommandBase;
import net.md_5.bungee.api.ChatColor;
import net.md_5.bungee.api.chat.HoverEvent;
import net.md_5.bungee.api.chat.TextComponent;
import net.md_5.bungee.api.chat.hover.content.Text;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

public class GetCommand extends CommandBase {

    public GetCommand() {
        super("Get Netease Account", "account");
    }

    @Override
    public void execute(CommandSender commandSender, String[] strings) throws Exception {
        if (!(commandSender instanceof Player player)) {
            sendPath("you.are.not.player", commandSender);
            return;
        }
        var nid = LoginMapper.getIdByPlayer(player);
        var accounts = NeteaseLogin.getByNid(nid);
        sendMessages("---- Netease Account ----", commandSender);
        if (accounts.isEmpty()) {
            sendMessages("No Netease Account Found", commandSender);
        }else{
            for (var account : accounts) {
                TextComponent textComponent = new TextComponent();
                textComponent.setText(account.type + ": " + account.account);
                textComponent.setColor(ChatColor.YELLOW);
                textComponent.setHoverEvent(new HoverEvent(
                        HoverEvent.Action.SHOW_TEXT,
                        new Text(String.valueOf(account.id))
                ));
                sendMessages(textComponent, commandSender);
            }
        }
    }

}
