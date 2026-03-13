package com.nirvana.fulcrum.command.commands.net.entities;

import com.google.gson.JsonObject;
import com.nirvana.fulcrum.entities.EntityResponseData;

public class EntityServerInfo extends EntityResponseData {

    public String name;
    public String entityId;

    public EntityServerInfo(JsonObject jsonObject) {
        init(jsonObject);
    }

    @Override
    public void init(JsonObject jsonObject) {
        name = jsonObject.get("name").getAsString();
        entityId = jsonObject.get("entity_id").getAsString();
    }

}
