package com.nirvana.fulcrum.entities;

import com.google.gson.JsonObject;

public class EntityResponseBase {

    public Integer code;
    public String message;

    public EntityResponseBase(JsonObject jsonObject) {
        if (jsonObject.has("code")) {
            this.code = jsonObject.get("code").getAsInt();
        }
        if (jsonObject.has("msg")) {
            this.message = jsonObject.get("msg").getAsString();
        }
    }

    public void safe() throws Exception {
        if (this.code != 1) {
            throw new Exception(this.message);
        }
    }

    public static void safe(JsonObject jsonObject) throws Exception {
        var entityResponse = new EntityResponseBase(jsonObject);
        entityResponse.safe();
    }

}
