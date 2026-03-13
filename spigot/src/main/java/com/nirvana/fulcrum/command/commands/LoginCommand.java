package com.nirvana.fulcrum.command.commands;

import com.nirvana.fulcrum.api.sql.LoginMapper;
import com.nirvana.fulcrum.api.sql.entities.EntityFulcrumLogin;
import com.nirvana.fulcrum.command.CommandBase;
import com.nirvana.fulcrum.entities.EntityResponseBase;
import com.nirvana.fulcrum.listener.listeners.LoginEvent;
import com.nirvana.fulcrum.utils.Tools;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

import static com.nirvana.fulcrum.utils.X19Extensions.Nirvana;

public class LoginCommand extends CommandBase {

    public LoginCommand() {
        super("Login Nirvana Account", "login", "l");
        this.addPrefix("login", "l");
        this.defaultHelp = true;
    }

    @Override
    public void execute(CommandSender commandSender, String[] strings) {
        if (!(commandSender instanceof Player player)) {
            sendPath("you.are.not.player", commandSender);
            return;
        }
        var address = player.getAddress();
        if (address == null) {
            sendPath("cannot.get.ip", commandSender);
            return;
        }
        if (strings.length < 2) {
            sendPath("command.usage", commandSender, "%usage%", "/login <account> <token>");
            return;
        }
        sendPath("login.in", commandSender, "%account%", strings[0]);
        try {
            var jsonObject = Nirvana.getToJson("/api/login?mode=fulcrum&account=", strings[0], "&online=", strings[1]);
            EntityResponseBase.safe(jsonObject);

            var login = new EntityFulcrumLogin();
            login.account = strings[0];
            login.username = player.getName();
            login.uuid = player.getUniqueId().toString();
            login.ip = Tools.getHostAddress(player);
            login.token = strings[1];
            LoginMapper.login(login);
            LoginEvent.loginPlayers.add(login);
            sendPath("login.success", commandSender);

        } catch (Exception e) {
            sendPath("login.failed", commandSender, "%reason%", e.getMessage());
        }

    }

}
