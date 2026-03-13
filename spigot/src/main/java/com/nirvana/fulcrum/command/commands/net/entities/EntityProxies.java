package com.nirvana.fulcrum.command.commands.net.entities;

import com.google.gson.JsonObject;
import com.nirvana.fulcrum.api.sql.netease.login.entities.EntityNeteaseLogin;
import com.nirvana.fulcrum.entities.EntityResponseData;

public class EntityProxies extends EntityResponseData {

    public int id;

    public EntityNeteaseLogin neteaseLogin; // 手动

    @Override
    public void init(JsonObject jsonObject) {
        this.id = jsonObject.get("id").getAsInt();
    }

}
