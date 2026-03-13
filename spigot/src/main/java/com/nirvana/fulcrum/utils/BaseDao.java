package com.nirvana.fulcrum.utils;

import com.nirvana.fulcrum.SpigotLoaderPlugin;

import java.io.File;
import java.sql.*;
import java.util.function.Function;

import static com.nirvana.fulcrum.SpigotLoaderPlugin.config;
import static com.nirvana.fulcrum.SpigotLoaderPlugin.logger;

public class BaseDao {

    private static Connection getConnection() throws SQLException {
        var url = config.getMessage("jdbc.url");
        if (url.startsWith("sqlite")) {
            var dir = SpigotLoaderPlugin.instance.getDataFolder().getPath();
            var databaseFile = new File(dir, "database.db");
            url = "jdbc:sqlite:" + databaseFile.getAbsolutePath();
        }else {
            url = "jdbc:" + url;
        }
        return DriverManager.getConnection(url, config.getMessage("jdbc.account"), config.getMessage("jdbc.password"));
    }

    /**
     * 通用更新方法
     *
     * @param sql    增删改数据
     * @param params 占位符参数
     * @return 受影响行数
     */
    @SafeVarargs
    public static <T> int executeUpdate(String sql, T... params) throws SQLException {
        Connection conn = null;
        PreparedStatement stmt = null;
        try {
            conn = getConnection();
            stmt = conn.prepareStatement(sql);
            for (int i = 0; i < params.length; i++) {
                stmt.setObject(i + 1, params[i]);
            }
            return stmt.executeUpdate();
        } finally {
            closeAll(conn, stmt, null);
        }
    }

    private static void closeAll(Connection conn, Statement stmt, ResultSet rs) {
        try {
            if (rs != null && !rs.isClosed()) {
                rs.close();
            }
        } catch (SQLException e) {
            e.fillInStackTrace();
        }
        try {
            if (stmt != null && !stmt.isClosed()) {
                stmt.close();
            }
        } catch (SQLException e) {
            e.fillInStackTrace();
        }
        try {
            if (conn != null && !conn.isClosed()) {
                conn.close();
            }
        } catch (SQLException e) {
            e.fillInStackTrace();
        }
    }

    /**
     * 通用查询方法
     *
     * @param sql              查询的sql语句
     * @param resultSetHandler 结果集处理器（将ResultSet提供给外部封装结果）
     * @param params           占位符参数
     */
    @SafeVarargs
    public static <T, R> R executeQuery(String sql, Function<ResultSet, R> resultSetHandler,
                                        T... params) throws SQLException {
        Connection conn = null;
        PreparedStatement stmt = null;
        ResultSet rs = null;
        try {
            conn = getConnection();
            stmt = conn.prepareStatement(sql);
            for (int i = 0; i < params.length; i++) {
                stmt.setObject(i + 1, params[i]);
            }
            logger.info(stmt.toString());
            rs = stmt.executeQuery();
            return resultSetHandler.apply(rs);
        } finally {
            closeAll(conn, stmt, rs);
        }
    }

    /**
     * 通用查询方法
     *
     * @param sql              查询的sql语句
     * @param resultSetHandler 结果集处理器（将ResultSet提供给外部封装结果）
     * @param params           占位符参数
     */
//    @SafeVarargs
//    public static <T> void executeQuery(String sql, Consumer<ResultSet> resultSetHandler,
//                                           T... params) throws SQLException {
//        Connection conn = null;
//        PreparedStatement stmt = null;
//        ResultSet rs = null;
//        try {
//            conn = getConnection();
//            stmt = conn.prepareStatement(sql);
//            for (int i = 0; i < params.length; i++) {
//                stmt.setObject(i + 1, params[i]);
//            }
//            rs = stmt.executeQuery();
//            resultSetHandler.accept(rs);
//        } finally {
//            closeAll(conn, stmt, rs);
//        }
//    }
    public static boolean tableExists(String tableName) {
        Connection conn = null;
        ResultSet rs = null;
        try {
            conn = getConnection();
            DatabaseMetaData metaData = conn.getMetaData();

            // 调用 getTables 方法查询表信息
            // 参数说明:
            // - catalog: 通常传 null，让驱动决定
            // - schema: 对于 SQLite，传 null。对于 MySQL，可以传数据库名 (e.g., "your_database_name")。
            // - tableName: 表名，支持 SQL 通配符 % 和 _，此处传入具体表名进行精确查找。
            // - types: 要检索的表类型数组，传 null 表示所有类型 (TABLE, VIEW 等)。
            rs = metaData.getTables(null, "nirvana", tableName, null);

            return rs.next();
        } catch (SQLException e) {
            // 在检查过程中发生错误，例如连接失败，通常认为表不存在
            System.err.println("检查表 '" + tableName + "' 是否存在时发生错误: " + e.getMessage());
            return false;
        } finally {
            // 确保连接被关闭，释放资源
            closeAll(conn, null, rs);
        }
    }

    public static String connMode() {
        if (config.getMessage("jdbc.url").equals("mysql")) {
            return "mysql";
        }
        return "sqlite";
    }

}

