package com.nirvana.fulcrum.command.commands;

import com.nirvana.fulcrum.command.CommandBase;
import org.bukkit.command.CommandSender;

import static com.nirvana.fulcrum.SpigotLoaderPlugin.config;
import static com.nirvana.fulcrum.SpigotLoaderPlugin.language;

public class ReloadCommand extends CommandBase {

    public ReloadCommand() {
        super("Reload the plugin config", "reload");
    }

    @Override
    public void execute(CommandSender commandSender, String[] strings) {
        language.loadFromResources();
        config.loadFromResources();
        this.sendMessages(commandSender, "reload success");
    }

}
