package com.nirvana.fulcrum.api.sql.netease.login;

import com.nirvana.fulcrum.api.sql.MapperBase;
import com.nirvana.fulcrum.api.sql.netease.login.entities.EntityNeteaseLogin;

import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class NeteaseLogin extends MapperBase {

    public synchronized static EntityNeteaseLogin login(EntityNeteaseLogin account) throws SQLException {
        var login = getByAccount(account);
        if (login.isNull()) {
            insert(account);
        } else {
            update(account);
        }
        return getByAccount(account);
    }

//    public static EntityNeteaseLogin getById(int id) throws SQLException {
//        return executeQuery("SELECT * FROM `fulcrum_netease_login` WHERE `id` = ? LIMIT 1;", EntityNeteaseLogin::new ,id);
//    }

    public static EntityNeteaseLogin getByAccount(EntityNeteaseLogin account) throws SQLException {
        return executeQuery("SELECT * FROM `fulcrum_netease_login` WHERE `nid` = ? AND LOWER(account) = LOWER(?);", EntityNeteaseLogin::new ,account.nid, account.account);
    }

    public static List<EntityNeteaseLogin> getByNid(int nid) throws SQLException {
        return executeQuery("SELECT * FROM `fulcrum_netease_login` WHERE `nid` = ?", (rs -> {
            try {
                var list = new ArrayList<EntityNeteaseLogin>();
                while (rs.next()) {
                    list.add(new EntityNeteaseLogin(rs, false));
                }
                return list;
            } catch (SQLException e) {
                throw new RuntimeException(e);
            }
        }) ,nid);
    }

    public static EntityNeteaseLogin getByIdAndNid(String id, int nid) throws SQLException {
         return executeQuery("SELECT * FROM `fulcrum_netease_login` WHERE `id` = ? AND `nid` = ? LIMIT 1;", EntityNeteaseLogin::new ,Integer.parseInt(id), nid);
    }

    public static void insert(EntityNeteaseLogin account) throws SQLException {
        executeUpdate("""
                INSERT INTO `fulcrum_netease_login` (`nid`, `account`, `password`, `type`)
                VALUES (?, ?, ?, ?);""", account.nid, account.account, account.password, account.type);
    }

        public static void update(EntityNeteaseLogin account) throws SQLException {
        executeUpdate("""
                UPDATE `fulcrum_netease_login`
                SET `account` = ?, `password` = ?, `type` = ?
                WHERE `id` = ?;""", account.account, account.password, account.type, account.id);
    }

    @Override
    public boolean tableExists() {
        return tableExists("fulcrum_netease_login");
    }

    @Override
    public void tableCreate() throws SQLException {
        var connMode = connMode();
        if ("mysql".equals(connMode)) {
            executeUpdate("""
                    CREATE TABLE `fulcrum_netease_login`  (
                      `id` int NOT NULL AUTO_INCREMENT,
                      `nid` int NOT NULL,
                      `account` varchar(255) CHARACTER SET utf8 COLLATE utf8_general_ci NOT NULL,
                      `password` varchar(255) CHARACTER SET utf8 COLLATE utf8_general_ci NOT NULL,
                      `type` varchar(255) CHARACTER SET utf8 COLLATE utf8_general_ci NOT NULL,
                      PRIMARY KEY (`id`) USING BTREE
                    ) ENGINE = InnoDB CHARACTER SET = utf8 COLLATE = utf8_general_ci ROW_FORMAT = Dynamic;""");
        } else if ("sqlite".equals(connMode)) {
            executeUpdate("""
                    CREATE TABLE `fulcrum_netease_login` (
                      `id` INTEGER NOT NULL PRIMARY KEY AUTOINCREMENT,
                      `nid` INTEGER NOT NULL,
                      `account` TEXT NOT NULL,
                      `password` TEXT NOT NULL,
                      `type` TEXT NOT NULL
                    );""");
        }
    }

}
