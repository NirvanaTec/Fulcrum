package com.nirvana.fulcrum.command.commands.net.entities;

import com.google.gson.JsonObject;
import com.nirvana.fulcrum.entities.EntityResponseData;

import java.util.ArrayList;
import java.util.List;

public class EntityGame extends EntityResponseData {

    public List<EntityGameUser> gameUsers = new ArrayList<>();

    @Override
    public void init(JsonObject jsonObject) {
        var games = jsonObject.get("games").getAsJsonArray();
        for (var game : games) {
            var gameJsonObject = game.getAsJsonObject();
            gameUsers.add(new EntityGameUser(gameJsonObject));
        }
    }

}
