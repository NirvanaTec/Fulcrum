package com.nirvana.fulcrum.manager;

import com.nirvana.fulcrum.api.sql.LoginMapper;
import com.nirvana.fulcrum.api.sql.MapperBase;
import com.nirvana.fulcrum.api.sql.netease.login.NeteaseLogin;

import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class MapperManager {

    public static List<MapperBase> mappers = new ArrayList<>();

    static {
        mappers.add(new LoginMapper());
        mappers.add(new NeteaseLogin());
    }

    public static void register() throws SQLException {
        for (MapperBase mapper : mappers) {
            mapper.init();
        }
    }

}
