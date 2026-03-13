package com.nirvana.fulcrum.manager;

import com.nirvana.fulcrum.command.CommandBase;
import com.nirvana.fulcrum.command.CommandMessage;
import com.nirvana.fulcrum.command.commands.HelpCommand;
import com.nirvana.fulcrum.command.commands.LoginCommand;
import com.nirvana.fulcrum.command.commands.neteaseLogin.*;
import com.nirvana.fulcrum.command.commands.net.NetCommand;
import com.nirvana.fulcrum.command.commands.ReloadCommand;
import org.bukkit.command.PluginCommand;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.ArrayList;
import java.util.List;

public class CommandManager {

    public static List<CommandMessage> commandMessages = new ArrayList<>();
    public static List<CommandBase> commands = new ArrayList<>();

    static {
        commandMessages.add(new CommandMessage(true, "fulcrum", "faith"));
        commandMessages.add(new CommandMessage("login", "l"));

        // Login Netease
        commands.add(new GetCommand());
        commands.add(new Pc4399Command());
        commands.add(new Pe4399Command());
        commands.add(new CookieCommand());
        commands.add(new Email163Command());

        commands.add(new HelpCommand());
        commands.add(new ReloadCommand());

        // Login Nirvana
        commands.add(new LoginCommand());

        // Net
        commands.add(new NetCommand());
    }

    public static void register(JavaPlugin plugin) {
        for (CommandMessage commandMessage : commandMessages) {
            for (String prefix : commandMessage.commands) {
                PluginCommand pluginCommand = plugin.getCommand(prefix);
                if (pluginCommand != null) {
                    pluginCommand.setExecutor(commandMessage);
                }
            }
        }
    }

    public static <T extends CommandBase> T findCommand(Class<T> commandClass) {
        if (commandClass == null) {
            return null;
        }
        for (CommandBase command : commands) {
            if (commandClass.isInstance(command)) {
                return commandClass.cast(command);
            }
        }
        return null;
    }

}
