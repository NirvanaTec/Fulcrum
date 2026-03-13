package com.nirvana.fulcrum.listener.listeners;

import com.nirvana.fulcrum.api.sql.LoginMapper;
import com.nirvana.fulcrum.api.sql.entities.EntityFulcrumLogin;
import com.nirvana.fulcrum.command.commands.LoginCommand;
import com.nirvana.fulcrum.listener.ListenerBase;
import com.nirvana.fulcrum.manager.CommandManager;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.block.BlockBreakEvent;
import org.bukkit.event.block.BlockPlaceEvent;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.player.AsyncPlayerChatEvent;
import org.bukkit.event.player.PlayerCommandPreprocessEvent;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.event.player.PlayerJoinEvent;

import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

import static com.nirvana.fulcrum.SpigotLoaderPlugin.language;

public class LoginEvent extends ListenerBase {

    public static final List<EntityFulcrumLogin> loginPlayers = new ArrayList<>();

    @EventHandler
    public void onPlayerJoin(PlayerJoinEvent event) {
        try {
            var player = event.getPlayer();
            var address = player.getAddress();
            if (address == null) {
                kickPath("cannot.get.ip", player);
                return;
            }
            var login = LoginMapper.getByPlayer(player);
            if (login.noNull()) {
                loginPlayers.add(login);
                sendPath("login.auto.success", player, "%account%", login.account);
                sendPath("login.days", player, "%days%", login.getDays());
            } else {
                sendPath("login.not.login", player);
            }
        } catch (Exception e) {
            language.severe("login.failed", "%reason%", e);
        }
    }

    public boolean isLogged(Player player) {
        for (EntityFulcrumLogin login : loginPlayers) {
            if (login.equals(player)) {
                return false;
            }
        }
        return true;
    }

    @EventHandler
    public void onPlayerCommandPreprocess(PlayerCommandPreprocessEvent event) {
        Player player = event.getPlayer();
        if (isLogged(player)) {
            var loginCommand = CommandManager.findCommand(LoginCommand.class);
            for (var prefix: loginCommand.prefix){
                for (var command: loginCommand.commands){
                    if (event.getMessage().startsWith("/" + prefix + " " + command)){
                        return;
                    }
                }
            }
            event.setCancelled(true); // 取消聊天事件
            sendPath("login.chat", player);
        }
    }

    @EventHandler
    public void onPlayerChat(AsyncPlayerChatEvent event) {
        var player = event.getPlayer();
        if (isLogged(player)) {
            event.setCancelled(true); // 取消聊天事件
            sendPath("login.chat", player);
        }
    }

    @EventHandler
    public void onPlayerInteract(PlayerInteractEvent event) {
        var player = event.getPlayer();
        if (isLogged(player)) {
            event.setCancelled(true); // 取消玩家交互
        }
    }

    @EventHandler
    public void onBlockBreak(BlockBreakEvent event) {
        var player = event.getPlayer();
        if (isLogged(player)) {
            event.setCancelled(true); // 取消玩家破坏方块
        }
    }

    @EventHandler
    public void onBlockPlace(BlockPlaceEvent event) {
        var player = event.getPlayer();
        if (isLogged(player)) {
            event.setCancelled(true); // 取消玩家放置方块
        }
    }

    @EventHandler
    public void onInventoryClick(InventoryClickEvent event) {
        if (event.getWhoClicked() instanceof Player player) {
            if (isLogged(player)) {
                event.setCancelled(true); // 取消玩家操作背包/箱子
            }
        }
    }

    @EventHandler
    public void onPlayerDamageByEntity(EntityDamageByEntityEvent event) {
        if (event.getDamager() instanceof Player player) {
            if (isLogged(player)) {
                event.setCancelled(true); // 取消玩家对实体的伤害
            }
        }
    }

}
