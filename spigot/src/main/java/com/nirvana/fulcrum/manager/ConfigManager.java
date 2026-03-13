package com.nirvana.fulcrum.manager;

import com.google.common.base.Charsets;
import org.bukkit.ChatColor;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.plugin.java.JavaPlugin;

import java.io.IOException;
import java.io.InputStreamReader;

import static com.nirvana.fulcrum.SpigotLoaderPlugin.logger;

public class ConfigManager {

    private final String fileName;
    private final JavaPlugin plugin;
    private YamlConfiguration messagesConfig;

    public ConfigManager(String fileName, JavaPlugin plugin) {
        this.plugin = plugin;
        this.fileName = fileName;
        loadFromResources(); // 在构造函数中直接加载
    }

    /**
     * 从插件的 resources 目录加载 messages.yml
     */
    public void loadFromResources() {
        // 获取 resources 目录下的文件输入流
        var inputStream = plugin.getResource(fileName);
        if (inputStream == null) {
            // 如果找不到文件，抛出异常或设置一个基本配置
            logger.severe("FATAL ERROR: Could not find '" + fileName + "' in resources folder!");
            messagesConfig = new YamlConfiguration(); // 创建一个空配置以防崩溃
            return;
        }

        try (inputStream) {
            this.messagesConfig = YamlConfiguration.loadConfiguration(new InputStreamReader(inputStream, Charsets.UTF_8));
        } catch (IOException e) {
            // 处理可能出现的 IO 异常
            logger.severe("Could not load messages.yml from resources: " + e.getMessage());
            // 同样，失败时创建一个空配置
            this.messagesConfig = new YamlConfiguration();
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
                var value = getMessage(placeholders[i + 1]);
                message = message.replace(placeholders[i].toString(), value);
            }
        }

        // 翻译颜色代码
        return ChatColor.translateAlternateColorCodes('&', message);
    }

    private <T> String getMessage(T message) {
        if (message instanceof Throwable e) {
            var messages = e.getMessage();
            if (messages != null) {
                return messages;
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