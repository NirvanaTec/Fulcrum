package com.nirvana.fulcrum.api.sql.netease.login.entities;

import com.nirvana.fulcrum.command.commands.neteaseLogin.entities.EntityNeteaseLoginBase;

import java.sql.ResultSet;
import java.sql.SQLException;

public class EntityNeteaseLogin extends EntityNeteaseLoginBase {

    public int nid;

    public EntityNeteaseLogin() {

    }

    public EntityNeteaseLogin(ResultSet rs) {
        this(rs, true);
    }

    public EntityNeteaseLogin(ResultSet rs, boolean next) {
        try {
            if(!next || rs.next()) {
                id = rs.getInt("id");
                nid = rs.getInt("nid");
                account = rs.getString("account");
                password = rs.getString("password");
                type = rs.getString("type");
            }
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }


    public boolean isNull() {
        return account == null && password == null && type == null;
    }
}
