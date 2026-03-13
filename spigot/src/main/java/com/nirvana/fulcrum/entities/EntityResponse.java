package com.nirvana.fulcrum.entities;

import com.google.gson.JsonObject;

public class EntityResponse<T extends EntityResponseData> extends EntityResponseBase {

    public T data;

    public EntityResponse(JsonObject jsonObject) {
        super(jsonObject);
        if (this.code == 1 && jsonObject.has("data")){
            this.data.init(jsonObject.get("data").getAsJsonObject());
        }
    }

    public T safeGet() throws Exception {
        this.safe();
        return data;
    }


}
