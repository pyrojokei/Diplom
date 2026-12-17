package ru.netology.sql;

import lombok.SneakyThrows;
import org.apache.commons.dbutils.QueryRunner;
import org.apache.commons.dbutils.handlers.ScalarHandler;

import java.sql.Connection;
import java.sql.DriverManager;

public class SQLHelper {
    private static final QueryRunner runner = new QueryRunner();

    private SQLHelper() {
    }

    @SneakyThrows
    private static Connection getConnection() {
        return DriverManager.getConnection(
                System.getProperty("db.url"),
                System.getProperty("db.user"),
                System.getProperty("db.password")
        );
    }

    @SneakyThrows
    public static void cleanDatabase() {
        try (var conn = getConnection()) {
            runner.execute(conn, "DELETE FROM order_entity");
            runner.execute(conn, "DELETE FROM payment_entity");
            runner.execute(conn, "DELETE FROM credit_request_entity");
        }
    }

    @SneakyThrows
    public static String getPaymentStatus() {
        var codeSQL = "SELECT status FROM payment_entity ORDER BY created DESC LIMIT 1";
        try (var conn = getConnection()) {
            return runner.query(conn, codeSQL, new ScalarHandler<>());
        }
    }

    @SneakyThrows
    public static String getCreditRequestStatus() {
        var codeSQL = "SELECT status FROM credit_request_entity ORDER BY created DESC LIMIT 1";
        try (var conn = getConnection()) {
            return runner.query(conn, codeSQL, new ScalarHandler<>());
        }
    }

    @SneakyThrows
    public static long getOrderCount() {
        var codeSQL = "SELECT COUNT(*) FROM order_entity";
        try (var conn = getConnection()) {
            Number count = runner.query(conn, codeSQL, new ScalarHandler<>());
            return count.longValue();
        }
    }

    @SneakyThrows
    public static long getPaymentCount() {
        var codeSQL = "SELECT COUNT(*) FROM payment_entity";
        try (var conn = getConnection()) {
            Number count = runner.query(conn, codeSQL, new ScalarHandler<>());
            return count.longValue();
        }
    }

    @SneakyThrows
    public static long getCreditRequestCount() {
        var codeSQL = "SELECT COUNT(*) FROM credit_request_entity";
        try (var conn = getConnection()) {
            Number count = runner.query(conn, codeSQL, new ScalarHandler<>());
            return count.longValue();
        }
    }
}
