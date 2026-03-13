package com.nirvana.fulcrum.command.commands.net.entities;

import com.google.gson.JsonObject;

public class EntityGameUser {

    public String name;

    public EntityGameUser(JsonObject gameJsonObject) {
        name = gameJsonObject.get("name").getAsString();
    }

}
