package com.nirvana.fulcrum.manager;

import net.md_5.bungee.api.ChatColor;
import net.md_5.bungee.api.CommandSender;
import net.md_5.bungee.api.chat.BaseComponent;
import net.md_5.bungee.api.chat.TextComponent;
import net.md_5.bungee.api.connection.ProxiedPlayer;

import java.util.function.Consumer;

import static com.nirvana.fulcrum.BungeeLoaderPlugin.language;


public class MessageManager {

    @SafeVarargs
    public final <T> void sendMessages(Consumer<TextComponent> textComponentConsumer, CommandSender commandSender, T... var1) {
        var builder = new StringBuilder();
        for (T var2 : var1) {
            builder.append(var2);
        }
        TextComponent textComponent = new TextComponent();
        textComponent.setText(builder.toString());
        textComponentConsumer.accept(textComponent);
        sendMessages(textComponent, commandSender);
    }

    public void sendMessages(BaseComponent baseComponentConsumer, CommandSender commandSender) {
        commandSender.sendMessage(baseComponentConsumer);
    }

    public void sendMessages(String var1, ChatColor chatColor, CommandSender commandSender) {
        sendMessages(textComponent -> textComponent.setColor(chatColor), commandSender, var1);
    }

    public void sendMessages(String var1, CommandSender commandSender) {
        sendMessages(var1, ChatColor.RED, commandSender);
    }

    @SafeVarargs
    public final <T> void sendPath(String path, CommandSender commandSender, T... placeholders) {
        var message = language.getMessage(path, placeholders);
        if (commandSender instanceof ProxiedPlayer) {
            message = language.getMessage("prefix") + message;
        }
        sendMessages(message, commandSender);
    }

    @SafeVarargs
    public final <T> void kickPath(String path, ProxiedPlayer player, T... placeholders) {
        player.disconnect(new TextComponent(language.getMessage(path, placeholders)));
    }

    @SafeVarargs
    public final <T> void sendMessages(CommandSender commandSender, T... var1) {
        var builder = new StringBuilder();
        for (T var2 : var1) {
            builder.append(var2);
        }
        sendMessages(builder.toString(), commandSender);
    }

}
