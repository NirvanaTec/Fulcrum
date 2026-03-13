package com.nirvana.fulcrum.command;

import com.nirvana.fulcrum.api.sql.LoginMapper;
import com.nirvana.fulcrum.api.sql.netease.login.NeteaseLogin;
import com.nirvana.fulcrum.api.sql.netease.login.entities.EntityNeteaseLogin;
import com.nirvana.fulcrum.manager.MessageManager;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import static com.nirvana.fulcrum.api.NApi.autoSwitch;

public abstract class CommandBase extends MessageManager implements CommandExecutor {

    public String[] commands; // 可以有多个触发，第一个为主
    public List<String> prefix = new ArrayList<>(Arrays.asList("fulcrum", "faith"));
    public String description;
    public boolean defaultHelp = false;

    public CommandBase(String description, String... commands) {
        this.commands = commands;
        this.description = description;
    }

    public CommandBase(String command) {
        this(null, command);
    }

    public abstract void execute(CommandSender commandSender, String[] strings) throws Exception;

    public boolean isCommand(String command) {
        for (String commandName : commands) {
            if (commandName.equalsIgnoreCase(command)) {
                return true;
            }
        }
        return false;
    }

    public boolean isPrefix(String prefix) {
        for (String commandPrefix : this.prefix) {
            if (commandPrefix.equalsIgnoreCase(prefix)) {
                return true;
            }
        }
        return false;
    }

    public void addPrefix(String... prefix) {
        this.prefix.addAll(Arrays.asList(prefix));
    }

    @Override
    public boolean onCommand(CommandSender commandSender, Command command, String s, String[] strings) {
        for (String commandName : commands) {
            if (command.getName().equalsIgnoreCase(commandName)) {
                try{
                    execute(commandSender, strings);
                }catch (Exception e) {
                    sendPath("command.exception", commandSender, "%exception%", e.getMessage());
                }
                return true;
            }
        }
        return false;
    }

    public EntityNeteaseLogin getAccountSwitch(CommandSender commandSender, String id) throws Exception {
        if (!(commandSender instanceof Player player)) {
            sendPath("you.are.not.player", commandSender);
            return null;
        }
        var nid = LoginMapper.getIdByPlayer(player);
        var account = NeteaseLogin.getByIdAndNid(id, nid);
        if (account.isNull()){
            this.sendPath("command.exception.id", commandSender, "%id%", id);
            return null;
        }
        autoSwitch(account);
        return account;
    }

}
