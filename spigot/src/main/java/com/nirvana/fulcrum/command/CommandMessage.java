package com.nirvana.fulcrum.command;

import com.nirvana.fulcrum.command.commands.HelpCommand;
import com.nirvana.fulcrum.manager.CommandManager;
import org.bukkit.command.CommandSender;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import static com.nirvana.fulcrum.SpigotLoaderPlugin.logger;

public class CommandMessage extends CommandBase {

    private final boolean isHelp;

    public CommandMessage(String... name) {
        this(false, name);
    }

    public CommandMessage(boolean isHelp, String... name) {
        super(null, name);
        this.isHelp = isHelp;
    }

    @Override
    public synchronized void execute(CommandSender commandSender, String[] strings) throws Exception {
        if (strings.length == 0) {
            executeHelp(commandSender, strings);
            return;
        }
        for (CommandBase commandBase : getCommandsByPrefix()) {
            if (commandBase.isCommand(strings[0])) {
                String[] newStrings = new String[strings.length - 1];
                System.arraycopy(strings, 1, newStrings, 0, strings.length - 1);
                commandBase.execute(commandSender, newStrings);
                break;
            }
        }
    }

    private void executeHelp(CommandSender commandSender, String[] strings) throws Exception {
        if (isHelp) {
            CommandManager.findCommand(HelpCommand.class).execute(commandSender, strings);
        } else {
            var command = getDefaultHelp();
            if (command != null) {
                command.execute(commandSender, strings);
            }
        }
    }

    public List<CommandBase> getCommandsByPrefix() {
        List<CommandBase> commands = new ArrayList<>();
        for (CommandBase commandBase : CommandManager.commands) {
            for (String command : commandBase.prefix) {
                if (command.equalsIgnoreCase(this.prefix.getFirst())) {
                    commands.add(commandBase);
                }
            }
        }
        return commands;
    }


    public CommandBase getDefaultHelp() {
        for (CommandBase commandBase : getCommandsByPrefix()) {
            if (commandBase.defaultHelp) {
                return commandBase;
            }
        }
        return null;
    }

}
