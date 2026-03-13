package com.nirvana.fulcrum.utils;

import com.google.gson.JsonObject;

public class ExceptionMessage extends Exception{

    public ExceptionMessage(JsonObject jsonObject) {
        super(jsonObject.get("msg").getAsString());
    }

}
