package com.nirvana.fulcrum.api.sql.entities;

import com.google.gson.JsonObject;
import com.nirvana.fulcrum.utils.Tools;
import org.bukkit.entity.Player;

import java.sql.ResultSet;
import java.sql.SQLException;

import static com.nirvana.fulcrum.utils.X19Extensions.Nirvana;

public class EntityFulcrumLogin {

    public int id;
    public String account; // nirvana
    public String username; // game
    public String uuid; // game
    public String ip; // game
    public String token; // nirvana

    public EntityFulcrumLogin() {

    }

    public EntityFulcrumLogin(ResultSet rs) {
        try {
            if (rs.next()) {
                id = rs.getInt("id");
                account = rs.getString("account");
                username = rs.getString("username");
                uuid = rs.getString("uuid");
                ip = rs.getString("ip");
                token = rs.getString("token");
            }
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    public boolean equals(Player player) {
        return uuid.equals(player.getUniqueId().toString()) && username.equals(player.getName()) && ip.equals(Tools.getHostAddress(player));
    }

    public boolean isNull() {
        return account == null || username == null || uuid == null || ip == null || token == null;
    }

    public boolean noNull() {
        return !isNull();
    }

    public int getDays() {
        try {
            var jsonObject = Nirvana.getToJson("/api/info?mode=fulcrum&account=", account, "&online=", token);
            if (jsonObject.has("days")) {
                return jsonObject.get("days").getAsInt();
            }
        } catch (Exception e) {
            return -1;
        }
        return -1;
    }

}
