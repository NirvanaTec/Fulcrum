package com.nirvana.fulcrum.utils;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.nirvana.fulcrum.SpigotLoaderPlugin;
import org.bukkit.entity.Player;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.net.ServerSocket;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.Duration;
import java.util.Locale;

import static com.nirvana.fulcrum.SpigotLoaderPlugin.language;
import static com.nirvana.fulcrum.SpigotLoaderPlugin.logger;

public class Tools {

    /**
     * 检测当前操作系统并返回对应的模式
     *
     * @return win | linux | mac
     */
    public static String detectOperatingSystemMode() {
        String osName = System.getProperty("os.name").toLowerCase(Locale.ENGLISH);

        if (osName.contains("win")) {
            return "win";
        } else if (osName.contains("mac")) {
            return "mac";
        } else { // 默认为 Linux 或其他类 Unix 系统
            return "linux";
        }
    }

    /**
     * 检测当前架构并返回对应的模式
     *
     * @return arm64 | x64
     */
    public static String detectArchitectureMode() {
        String arch = System.getProperty("os.arch").toLowerCase(Locale.ENGLISH);

        // 常见的 ARM 架构字符串包括 "aarch64", "arm", "armv7l" 等
        if ("aarch64".equals(arch) || arch.startsWith("arm")) {
            return "arm64";
        } else { // 其他情况，如 "amd64", "x86_64", "x86" 等，统一归为 x64
            return "x64";
        }
    }

    public static void checkUpdate(String mode, String name) throws IOException, InterruptedException {
        var jsonObj = X19Extensions.Nirvana.getToJson("/api/fantnel/update/get?mode=" + mode);
        if (jsonObj == null) {
            logger.severe(name + ": " + mode);
            language.severe("info.check.update.failed");
            return;
        }

        var data = jsonObj.get("data");
        if (data == null) {
            logger.severe(name + ": " + mode);
            language.severe("info.check.update.failed");
            return;
        }

        var array = data.getAsJsonArray();
        Tools.threadUpdateTools(array, name);
    }

    public static void threadUpdateTools(JsonArray jsonArray, String name) throws InterruptedException {

        var downloadIndex = 0;
        for (var item1 : jsonArray) {
            // 下载进度
            downloadIndex++;

            if (item1 == null) {
                continue;
            }

            var item = item1.getAsJsonObject();

            var url1 = item.get("url");
            var pathValue1 = item.get("path");
            if (url1 == null || pathValue1 == null) {
                continue;
            }

            var url = url1.getAsString();
            var pathValue = pathValue1.getAsString().replace('\\', File.separatorChar);
            Path localFilePath = Paths.get(SpigotLoaderPlugin.instance.getDataFolder().getPath(), name, pathValue);

            // 硬盘访问速限制 1 秒 / 32次 ≈ 0.015
            Thread.sleep(15);

            // 检查是否需要更新
            if (!needsUpdate(item, localFilePath)) {
                continue;
            }

            // 请求速限制 1 秒 / 12次 ≈ 0.083
            // 83 - 15 = 68ms
            Thread.sleep(68);
            downloadWithRetry(url, localFilePath, downloadIndex, name, jsonArray.size());
        }
    }

    private static void downloadWithRetry(String url, Path localFilePath, int index, String name, int size) {
        // 构建本地文件的完整路径
        String logPrefix = String.format("[%s] (%d/%d)", name, index, size);

        // 创建目标目录（如果不存在）
        try {
            Files.createDirectories(localFilePath.getParent());
        } catch (IOException e) {
            logger.severe(logPrefix + " Failed to create directory for: " + localFilePath);
            return; // 如果无法创建目录，则放弃下载
        }

        // 设置连接超时

        try (HttpClient client = HttpClient.newBuilder()
                .connectTimeout(Duration.ofSeconds(10)) // 设置连接超时
                .build()) {

            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create(url))
                    .timeout(Duration.ofMinutes(5)) // 设置请求总超时
                    .GET()
                    .build();


            logger.info(logPrefix + " Downloading " + localFilePath.getFileName() + " -> " + localFilePath);

            HttpResponse<InputStream> response = client.send(request, HttpResponse.BodyHandlers.ofInputStream());

            if (response.statusCode() != 200) {
                throw new IOException("HTTP Error " + response.statusCode() + " for " + url);
            }

            try (InputStream inputStream = response.body();
                 FileOutputStream fileOutputStream = new FileOutputStream(localFilePath.toFile())) {

                byte[] buffer = new byte[8192];
                int bytesRead;

                while ((bytesRead = inputStream.read(buffer)) != -1) {
                    fileOutputStream.write(buffer, 0, bytesRead);
                }
            }

            logger.info(logPrefix + " Successfully downloaded " + localFilePath.getFileName());

        } catch (Exception e) { // 捕获所有可能的异常
            logger.severe(logPrefix + " Failed to download " + localFilePath.getFileName() + " after 1 attempt.");
        }
    }


    private static boolean needsUpdate(JsonObject item, Path filePath) {
        File file = filePath.toFile();

        // 1. 文件是否存在
        if (!file.exists()) {
            return true;
        }

        // 2. 检查文件大小
        JsonElement sizeElement = item.get("size");
        if (sizeElement != null && !sizeElement.isJsonNull()) {
            long expectedSize = sizeElement.getAsLong(); // Gson会自动处理数字类型
            long actualSize = file.length();
            if (actualSize != expectedSize) {
                return true;
            }
        }

        // 3. 检查SHA256
        JsonElement sha256Element = item.get("sha256");
        if (sha256Element == null || sha256Element.isJsonNull()) {
            // 如果元数据中没有提供哈希值，则假定不需要更新（仅基于大小检查）
            return false;
        }

        String expectedHash = sha256Element.getAsString().toLowerCase(); // 转换为小写以便比较
        try {
            String actualHash = toolsComputeSha256(filePath); // 调用您自己的工具方法
            return !actualHash.equalsIgnoreCase(expectedHash); // 忽略大小写进行比较
        } catch (Exception e) {
            // 如果计算哈希时发生错误（例如文件被锁定、权限不足等），可以记录日志并认为需要更新
            System.err.println("Error computing hash for " + filePath + ", assuming update is needed. Error: " + e.getMessage());
            return true;
        }
    }

    public static String toolsComputeSha256(Path filePath) throws Exception {
        // 使用标准Java库计算文件的SHA-256哈希
        byte[] fileBytes = Files.readAllBytes(filePath);
        java.security.MessageDigest md = java.security.MessageDigest.getInstance("SHA-256");
        byte[] digest = md.digest(fileBytes);

        StringBuilder sb = new StringBuilder();
        for (byte b : digest) {
            sb.append(String.format("%02x", b));
        }
        return sb.toString();
    }

    public static int getSuitableLanPort(int indexPort) {
        // HttpUtil.getSuitableLanPort()
        for (int port = indexPort; port <= 65535; port++) {
            try (ServerSocket socket = new ServerSocket(port)) {
                return socket.getLocalPort();
            } catch (Throwable ignored) {

            }
        }
        return 25564;
    }

    public static String getHostAddress(Player player) {
        var address = player.getAddress();
        if (address == null) {
            return "";
        }
        return address.getAddress().getHostAddress();
    }

}
