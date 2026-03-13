package com.nirvana.fulcrum.api;

import com.nirvana.fulcrum.SpigotLoaderPlugin;
import com.nirvana.fulcrum.api.sql.netease.login.entities.EntityNeteaseLogin;
import com.nirvana.fulcrum.entities.EntityResponseBase;
import com.nirvana.fulcrum.utils.Tools;
import com.nirvana.fulcrum.utils.X19Extensions;

import java.io.IOException;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import static com.nirvana.fulcrum.SpigotLoaderPlugin.*;

public class NApi {

    // 检查更新的模式 win | linux | mac
    public static final String modeSys = Tools.detectOperatingSystemMode();
    // arm64 | x64
    public static final String archSys = Tools.detectArchitectureMode();
    public static int fantPort;
    public static X19Extensions fantExtensions;
    private static int maxRestarts;

    public static void init() throws IOException, InterruptedException {
        Tools.checkUpdate(modeSys + "." + archSys, "fantnel");
        Tools.checkUpdate("static", "fantnel");
//        Tools.checkUpdate(modeSys + ".Fulcrum", "fulcrum");
    }

    public synchronized static void create() throws Exception {
        maxRestarts = 4;
        var localFilePath = Paths.get(SpigotLoaderPlugin.instance.getDataFolder().getPath(), "fantnel", "Fantnel.dll");
        var indexFilePath = Paths.get(SpigotLoaderPlugin.instance.getDataFolder().getPath(), "fantnel", "resources", "static", "index.html");
        while (maxRestarts > 0) {
            var port = Tools.getSuitableLanPort(23521);
            var processBuilder = getProcessBuilder(localFilePath.toAbsolutePath().toString(), port);
            language.info("info.restarting", "%server%", processBuilder.command());
            processBuilder.start();
            if (indexFilePath.toFile().exists()) {
                Thread.sleep(6000);
            } else {
                Thread.sleep(15000); // 15s 等待启动完成
            }
            var url = "http://localhost:" + port;
            logger.info(url);
            fantExtensions = new X19Extensions(url);
            connect();
            fantPort = port;
            try{
                while (fantExtensions.getToCode("/api/version") == 1) {
                    Thread.sleep(6000);
                }
            } catch (Exception e) {
                language.severe("command.exception", "%exception%", e);
            }
            maxRestarts--;
        }
        language.severe("connection.failed");
        throw new Exception("connection.failed");
    }

    private static ProcessBuilder getProcessBuilder(String localFilePath, int port) {
        List<String> command;
        if (modeSys.contains("win")) {
            command = Arrays.asList(
                    "cmd", "/c",
                    "start", "cmd", "/c",
                    "dotnet", localFilePath, "--fantnel_port", String.valueOf(port)
            );
        } else {
            command = new ArrayList<>();
            command.add("sh");
            command.add("-c");
            command.add("nohup dotnet \"" + localFilePath + "\" --fantnel_port " + port + " > /dev/null 2>&1 &");
        }
        return new ProcessBuilder(command);
    }

    private static void connect() throws InterruptedException {
        for (var i = 0; i < 5; i++) {
            try {
                language.info("info.connecting.test");
                if (fantExtensions.getToCode("/api/version") == 1) {
                    // 成功
                    initFant();
                    language.info("info.connected");
                    return;
                }
            } catch (Exception e) {
                language.severe("info.connection.test.failed", "%reason%", e);
            }
            Thread.sleep(1000);
        }
    }

    private static void initFant() throws InterruptedException {
        var account = new EntityNeteaseLogin();
        account.id = -1;
        account.type = config.getMessage("mcLogin.mode");
        account.account = config.getMessage("mcLogin.account");
        account.password = config.getMessage("mcLogin.password");
        // 登录中: [4399com]nirvana_93 : 123456
        var message = "[" + account.type + "]" + account.account + " : " + account.password;
        for (var i = 0; i < 5; i++) {
            try {
                language.info("login.in", "%account%", message);
                if (fantExtensions.postJsonToCode("/api/gameaccount/autoLogin", account) == 1) {
                    // 成功
                    language.info("login.auto.success", "%account%", account.account);
                    fantExtensions.getToJson("/api/gameserver/get?pageSize=500");
                    return;
                }
            } catch (Exception e) {
                language.severe("command.exception", "%exception%", e.getMessage());
            }
            Thread.sleep(1000);
        }
    }

    // 关闭fantnel
    public static void cloneFant() throws IOException, InterruptedException {
        maxRestarts = 0;
        if (fantExtensions != null) {
            fantExtensions.get("/api/exit");
        }
    }

    public static void autoSwitch(EntityNeteaseLogin account) throws Exception {
        var jsonObject = fantExtensions.postJsonToJson("/api/gameaccount/autoswitch", account.toJson());
        EntityResponseBase.safe(jsonObject);
    }

}
