package com.nirvana.fulcrum.command.commands;

import com.nirvana.fulcrum.command.CommandBase;
import com.nirvana.fulcrum.manager.CommandManager;
import net.md_5.bungee.api.ChatColor;
import net.md_5.bungee.api.chat.ClickEvent;
import net.md_5.bungee.api.chat.HoverEvent;
import net.md_5.bungee.api.chat.hover.content.Text;
import org.bukkit.command.CommandSender;

import java.util.ArrayList;
import java.util.List;

public class HelpCommand extends CommandBase {

    public HelpCommand() {
        super("help");
    }

    @Override
    public void execute(CommandSender commandSender, String[] strings) {
        sendHelp(this, commandSender, CommandManager.commands, "/" + prefix.getFirst() + " ");
    }

    public static void sendHelp(CommandBase commandBase, CommandSender commandSender, List<CommandBase> commands, String prefix) {
        commandBase.sendMessages("---- Fulcrum Commands ----", commandSender);
        for (int i = 0; i < commands.size(); i++) {
            CommandBase command = commands.get(i);
            if (command.description == null) {
                continue;
            }
            commandBase.sendMessages(style -> {
                var commandW = prefix + command.commands[0];
                style.setColor(ChatColor.GREEN);
                style.setHoverEvent(new HoverEvent(
                        HoverEvent.Action.SHOW_TEXT,
                        new Text(commandW)
                ));
                style.setClickEvent(new ClickEvent(ClickEvent.Action.SUGGEST_COMMAND, commandW));
            }, commandSender, i, ".", command.description);
        }
    }

}
