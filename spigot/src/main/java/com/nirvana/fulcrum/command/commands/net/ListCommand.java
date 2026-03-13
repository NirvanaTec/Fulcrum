package com.nirvana.fulcrum.command.commands.net;

import com.nirvana.fulcrum.SpigotLoaderPlugin;
import com.nirvana.fulcrum.command.CommandBase;
import com.nirvana.fulcrum.command.commands.net.entities.EntityServerInfo;
import com.nirvana.fulcrum.utils.ExceptionMessage;
import net.md_5.bungee.api.ChatColor;
import net.md_5.bungee.api.chat.ClickEvent;
import net.md_5.bungee.api.chat.HoverEvent;
import net.md_5.bungee.api.chat.hover.content.Text;
import org.bukkit.Bukkit;
import org.bukkit.command.CommandSender;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

import static com.nirvana.fulcrum.SpigotLoaderPlugin.logger;
import static com.nirvana.fulcrum.api.NApi.fantExtensions;

public class ListCommand extends CommandBase {

    private final String prefixBase;

    public ListCommand(String prefixBase) {
        super("List Net Servers", "list");
        this.prefixBase = prefixBase;
    }

    @Override
    public void execute(CommandSender commandSender, String[] strings) throws Exception {
        var offset = 0;
        var pageSize = 6;
        if (strings.length == 1) {
            // 0 * 6 | 1 * 6
            offset = Integer.parseInt(strings[0]) * pageSize;
        }else if (strings.length == 2) {
            offset = Integer.parseInt(strings[0]);
            pageSize = Integer.parseInt(strings[1]);
        }
        if (pageSize > 15){
            pageSize = 15;
        }
        var list = getServerList(offset, pageSize);
        sendMessages("---- Fulcrum Commands ----", commandSender);
        for (int i = 0; i < list.size(); i++) {
            var serverInfo = list.get(i);
            // "/fulcrum net" + " id " + "123"
            // "/fulcrum net id 123"
            sendMessages(style -> {
                var commandW = prefixBase + " id " + serverInfo.entityId;
                style.setColor(ChatColor.GREEN);
                style.setHoverEvent(new HoverEvent(
                        HoverEvent.Action.SHOW_TEXT,
                        new Text(commandW)
                ));
                style.setClickEvent(new ClickEvent(ClickEvent.Action.SUGGEST_COMMAND, commandW));
            }, commandSender, i, ".", serverInfo.name);
        }
    }

    public static List<EntityServerInfo> getServerList(int offset, int pageSize) throws IOException, InterruptedException, ExceptionMessage {
        var version = Bukkit.getBukkitVersion();
        logger.info("version: " + version);
        if (version.startsWith("1.20")){
            version = "1.20";
        }else if (version.startsWith("1.18")){
            version = "1.18";
        }else if (version.startsWith("1.12.2")) {
            version = "1.12.2";
        }else if (version.startsWith("1.8.9")) {
            version = "1.8.9";
        }
        var jsonObject = fantExtensions.getToJson("/api/gameserver/get?offset=" , offset , "&pageSize=" , pageSize , "&version=" , version);
        var data = jsonObject.get("data");
        if (data == null){
            throw new ExceptionMessage(jsonObject);
        }
        var serverList = new ArrayList<EntityServerInfo>();
        for (var item : data.getAsJsonArray()){
            serverList.add(new EntityServerInfo(item.getAsJsonObject()));
        }
        return serverList;
    }

}
