package com.nirvana.fulcrum.utils;

import java.net.URLDecoder;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Map;

public class QueryBuilder {


    private final Map<String, String> parameters = new HashMap<>();

    public QueryBuilder() {

    }

    public QueryBuilder(String urlOrQuery) {
        parseUrl(urlOrQuery);
    }

    private static boolean isQueryStringOnly(String input) {
        if (input.startsWith("?")) {
            return true;
        }
        return input.contains("=") && !input.contains("://");
    }

    public static QueryBuilder fromParameters(String url) {
        var queryBuilder = new QueryBuilder();
        var queryStart = url.indexOf('?');
        if (queryStart == -1) {
            return queryBuilder;
        }

        var queryString = url.substring(queryStart + 1);
        var parameters = queryString.split("&");

        for (var param : parameters) {
            var parts = param.split("=");
            if (parts.length == 2) {
                queryBuilder.Add(parts[0], URLDecoder.decode(parts[1], StandardCharsets.UTF_8));
            }
        }

        return queryBuilder;
    }

    private void parseUrl(String url) {
        if (url.contains("?")) {
            var strArray = url.split("\\?", 2);
            parseQueryString(strArray[1]);
        }
    }

    private void parseQueryString(String queryString) {
        if (queryString == null || queryString.isEmpty()) {
            return;
        }
        for (var str : queryString.split("&")) {
            if (str == null || str.isEmpty()) {
                continue;
            }
            var strArray = str.split("=", 2);
            if (strArray.length == 2) {
                parameters.put(URLDecoder.decode(strArray[0], StandardCharsets.UTF_8), URLDecoder.decode(strArray[1], StandardCharsets.UTF_8));
            }
        }
    }

    public <T> void Add(String name, T value) {
        parameters.put(name, value.toString());
    }

    @Override
    public String toString() {
        StringBuilder builder = new StringBuilder();
        for (var entry : parameters.entrySet()) {
            builder.append(URLEncoder.encode(entry.getKey(), StandardCharsets.UTF_8))
                    .append("=")
                    .append(URLEncoder.encode(entry.getValue(), StandardCharsets.UTF_8))
                    .append("&");
        }
        return builder.toString();
    }

    public String toString(String prefix) {
        return prefix.endsWith("?") ? prefix + "&" + this : prefix + "?" + this;
    }

    public String get(String name) {
        return parameters.get(name);
    }

}
