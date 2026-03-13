package com.nirvana.fulcrum.command.commands.net;

import com.nirvana.fulcrum.command.CommandBase;
import com.nirvana.fulcrum.command.commands.net.ListCommand;
import org.bukkit.command.CommandSender;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import static com.nirvana.fulcrum.SpigotLoaderPlugin.logger;
import static com.nirvana.fulcrum.command.commands.HelpCommand.sendHelp;

public class NetCommand extends CommandBase {

    public static List<CommandBase> commands1 = new ArrayList<>();

    public NetCommand() {
        super("Net Server Command", "net");
        var prefix1 = "/" + prefix.getFirst() + " " + commands[0];
        commands1.add(new IdCommand());
        commands1.add(new ProxiesCommand());
        commands1.add(new ListCommand(prefix1));
    }

    @Override
    public void execute(CommandSender commandSender, String[] strings) throws Exception {
        if (strings.length == 0 || strings[0].equalsIgnoreCase("help")) {
            sendHelp(this, commandSender, commands1, "/" + prefix.getFirst() + " " + commands[0] + " ");
            return;
        }
        for (CommandBase commandBase : commands1) {
            if (commandBase.isCommand(strings[0])) {
                String[] newStrings = new String[strings.length - 1];
                System.arraycopy(strings, 1, newStrings, 0, strings.length - 1);
                commandBase.execute(commandSender, newStrings);
                break;
            }
        }
    }

}
