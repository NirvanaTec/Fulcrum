package com.nirvana.fulcrum.utils;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.function.Consumer;


public class X19Extensions {

    public static final X19Extensions Nirvana = new X19Extensions("http://110.42.70.32:13423");

    public final String baseUrl;
    private final HttpClient client;

    public X19Extensions() {
        this("");
    }

    public X19Extensions(String baseUrl) {
        this.baseUrl = baseUrl;
        this.client = HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(10)).build();
    }

    @SafeVarargs
    public final <T> HttpResponse<String> get(T... url) throws IOException, InterruptedException {
        return send(getUrl(url), HttpRequest.Builder::GET);
    }

    @SafeVarargs
    public final <T> String getBody(T... url) throws IOException, InterruptedException {
        return get(url).body();
    }

    @SafeVarargs
    public final <T> JsonObject getToJson(T... url) throws IOException, InterruptedException {
        return JsonParser.parseString(getBody(url)).getAsJsonObject();
    }

    public Integer getToCode(String url) throws IOException, InterruptedException {
        return toCode(getToJson(url));
    }

    public HttpResponse<String> get(String url, QueryBuilder queryBuilder) throws IOException, InterruptedException {
        return send(url + queryBuilder.toString(), HttpRequest.Builder::GET);
    }

    public Integer toCode(JsonObject jsonObject) {
        if (jsonObject == null) {
            return null;
        }
        if (jsonObject.has("code")) {
            var code = jsonObject.get("code");
            if (code != null) {
                return code.getAsInt();
            }
        }
        return null;
    }

    @SafeVarargs
    public final <T> String getUrl(T... url) {
        StringBuilder url1 = new StringBuilder();
        for (T s : url) {
            url1.append(s);
        }
        return url1.toString();
    }

    public <T> HttpResponse<String> post(String url, T body) throws IOException, InterruptedException {
        return send(url, (request) -> request.POST(HttpRequest.BodyPublishers.ofString(body.toString())));
    }

    public <T> HttpResponse<String> postSendJson(String url, T body) throws IOException, InterruptedException {
        return send(url, (request) -> {
            request.header("Content-Type", "application/json");
            request.POST(HttpRequest.BodyPublishers.ofString(body.toString()));
        });
    }

    public <T> String postBody(String url, T body) throws IOException, InterruptedException {
        return post(url, body).body();
    }

    public <T> String postJsonBody(String url, T body) throws IOException, InterruptedException {
        return postSendJson(url, body).body();
    }

    public <T> JsonObject postToJson(String url, T body) throws IOException, InterruptedException {
        return JsonParser.parseString(postBody(url, body)).getAsJsonObject();
    }

    public <T> JsonObject postJsonToJson(String url, T body) throws IOException, InterruptedException {
        return JsonParser.parseString(postJsonBody(url, body)).getAsJsonObject();
    }

    public <T> Integer postToCode(String url, T body) throws IOException, InterruptedException {
        return toCode(postToJson(url, body));
    }

    public <T> Integer postJsonToCode(String url, T body) throws IOException, InterruptedException {
        return toCode(postJsonToJson(url, body));
    }

    private HttpResponse<String> send(String url, Consumer<HttpRequest.Builder> requestModifier) throws IOException, InterruptedException {
        var request = getRequest(url);
        requestModifier.accept(request);
        return client.send(request.build(), HttpResponse.BodyHandlers.ofString());
    }

    private HttpRequest.Builder getRequest(String url) {
        return HttpRequest.newBuilder()
                .uri(URI.create(baseUrl + url)) // 设置请求地址
                .timeout(Duration.ofSeconds(10)); // 设置请求超时
    }


}
