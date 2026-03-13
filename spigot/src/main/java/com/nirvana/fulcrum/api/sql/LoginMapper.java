package com.nirvana.fulcrum.api.sql;

import com.nirvana.fulcrum.api.sql.entities.EntityFulcrumLogin;
import com.nirvana.fulcrum.utils.Tools;
import org.bukkit.entity.Player;

import java.sql.SQLException;

import static com.nirvana.fulcrum.SpigotLoaderPlugin.language;

public class LoginMapper extends MapperBase {

    public static EntityFulcrumLogin getByPlayer(Player player) throws SQLException {
        return executeQuery("SELECT * FROM `fulcrum_login` WHERE username = ? AND uuid = ? AND ip = ?", EntityFulcrumLogin::new, player.getName(), player.getUniqueId().toString(), Tools.getHostAddress(player));
    }

    public static int getIdByPlayer(Player player) throws SQLException {
        var login = getByPlayer(player);
        if (login.isNull()) {
            throw new SQLException(language.getMessage("login.not.login"));
        }
        return login.id;
    }

    public synchronized static void login(EntityFulcrumLogin account) throws SQLException {
        var login = getByAccount(account.account);
        if (login.isNull()) {
            insert(account);
        } else {
            update(account);
        }
    }

    public static void insert(EntityFulcrumLogin account) throws SQLException {
        executeUpdate("INSERT INTO `fulcrum_login` (account, username, uuid, ip, token) VALUES (?, ?, ?, ?, ?)", account.account, account.username, account.uuid, account.ip, account.token);
    }

    public static EntityFulcrumLogin getByAccount(String account) throws SQLException {
        return executeQuery("SELECT * FROM `fulcrum_login` WHERE account = ?", EntityFulcrumLogin::new, account);
    }

    public static void update(EntityFulcrumLogin account) throws SQLException {
        executeUpdate("UPDATE `fulcrum_login` SET username = ?, uuid = ?, ip = ?, token = ? WHERE account = ?", account.username, account.uuid, account.ip, account.token, account.account);
    }

    public boolean tableExists() {
        return tableExists("fulcrum_login");
    }

    public void tableCreate() throws SQLException {
        var connMode = connMode();
        if ("mysql".equals(connMode)) {
            executeUpdate("""
                    CREATE TABLE `fulcrum_login`  (
                      `id` int NOT NULL AUTO_INCREMENT,
                      `account` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL,
                      `username` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL,
                      `uuid` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL,
                      `ip` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL,
                      `token` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL,
                      PRIMARY KEY (`id`) USING BTREE,
                      UNIQUE INDEX `account`(`account` ASC) USING BTREE
                    ) ENGINE = InnoDB CHARACTER SET = utf8 COLLATE = utf8_general_ci ROW_FORMAT = Dynamic;""");
        } else if ("sqlite".equals(connMode)) {
            executeUpdate("""
                    CREATE TABLE `fulcrum_login`  (
                      `id` INTEGER PRIMARY KEY AUTOINCREMENT,
                      `account` TEXT NOT NULL,
                      `username` TEXT NOT NULL,
                      `uuid` TEXT NOT NULL,
                      `ip` TEXT NOT NULL,
                      `token` TEXT NOT NULL,
                      UNIQUE (`account`)
                    );""");
        }
    }

}
