package com.nirvana.fulcrum.manager;

import net.md_5.bungee.api.ChatColor;
import net.md_5.bungee.api.plugin.Plugin;
import net.md_5.bungee.config.Configuration;
import net.md_5.bungee.config.ConfigurationProvider;
import net.md_5.bungee.config.YamlConfiguration;

import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;

import static com.nirvana.fulcrum.BungeeLoaderPlugin.logger; // 假设你的 Bungee 主类叫 BungeeLoaderPlugin

public class ConfigManager {

    private final String fileName;
    private final Plugin plugin;
    private Configuration messagesConfig;

    public ConfigManager(String fileName, Plugin plugin) {
        this.plugin = plugin;
        this.fileName = fileName;
        loadFromResources(); // 在构造函数中直接加载
    }

    /**
     * 从插件的 resources 目录加载配置文件
     */
    public void loadFromResources() {
        // 获取 resources 目录下的文件输入流
        InputStream inputStream = plugin.getResourceAsStream(fileName);
        if (inputStream == null) {
            // 如果找不到文件，抛出异常或设置一个基本配置
            logger.severe("FATAL ERROR: Could not find '" + fileName + "' in resources folder!");
            messagesConfig = new Configuration(); // 创建一个空配置以防崩溃
            return;
        }

        try (InputStreamReader reader = new InputStreamReader(inputStream)) {
            this.messagesConfig = ConfigurationProvider.getProvider(YamlConfiguration.class).load(reader);
        } catch (IOException e) {
            // 处理可能出现的 IO 异常
            logger.severe("Could not load " + fileName + " from resources: " + e.getMessage());
            // 同样，失败时创建一个空配置
            this.messagesConfig = new Configuration();
        }
    }

    /**
     * 从加载的配置中获取一条消息，并处理颜色代码和前缀占位符。
     *
     * @param path         消息在 YAML 文件中的路径
     * @param placeholders 需要替换的占位符，格式为 {key1, value1, key2, value2...}
     * @return 处理后的彩色字符串
     */
    @SafeVarargs
    public final <T> String getMessage(String path, T... placeholders) {
        // 从配置文件获取原始消息，如果找不到则返回错误信息
        String message = messagesConfig.getString(path, "Missing language message for: " + path);

        // 先处理全局占位符，例如 {prefix}
        String prefix = messagesConfig.getString("prefix", "&c[Nirvana] ");
        message = message.replace("{prefix}", ChatColor.translateAlternateColorCodes('&', prefix));

        // 循环处理用户传入的占位符
        for (int i = 0; i < placeholders.length; i += 2) {
            if (i + 1 < placeholders.length) {
                if (placeholders[i] == null || placeholders[i + 1] == null) {
                    continue;
                }
                Object value = getMessage(placeholders[i + 1]);
                message = message.replace(placeholders[i].toString(), value.toString());
            }
        }

        // 翻译颜色代码
        return ChatColor.translateAlternateColorCodes('&', message);
    }

    private <T> String getMessage(T message) {
        if (message instanceof Throwable e) {
            String msg = e.getMessage();
            if (msg != null) {
                return msg;
            }
        }
        return message.toString();
    }

    @SafeVarargs
    public final <T> void severe(String path, T... placeholders) {
        logger.severe(getMessage(path, placeholders));
    }

    @SafeVarargs
    public final <T> void warning(String path, T... placeholders) {
        logger.warning(getMessage(path, placeholders));
    }

    @SafeVarargs
    public final <T> void info(String path, T... placeholders) {
        logger.info(getMessage(path, placeholders));
    }
}