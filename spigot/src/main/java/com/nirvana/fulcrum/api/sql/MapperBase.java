package com.nirvana.fulcrum.api.sql;

import com.nirvana.fulcrum.utils.BaseDao;

import java.sql.SQLException;

public abstract class MapperBase extends BaseDao {

    public abstract boolean tableExists();

    public abstract void tableCreate() throws SQLException;

    public void init() throws SQLException {
        if (tableExists()) {
            return;
        }
        tableCreate();
    }

}