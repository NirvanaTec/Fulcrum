package com.nirvana.fulcrum.command.commands.neteaseLogin.entities;

import com.google.gson.JsonObject;

public class EntityNeteaseLoginBase {

    public int id;
    public String type;
    public String account;
    public String password;

    public JsonObject toJson() {
        var jsonObject = new JsonObject();
        jsonObject.addProperty("id", id);
        jsonObject.addProperty("type", type);
        jsonObject.addProperty("account", account);
        jsonObject.addProperty("password", password);
        return jsonObject;
    }

    @Override
    public String toString() {
        return toJson().toString();
    }

}
