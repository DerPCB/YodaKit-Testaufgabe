package de.paulgg.yodakit.data;

import com.zaxxer.hikari.HikariConfig;
import com.zaxxer.hikari.HikariDataSource;
import de.paulgg.yodakit.YodaKitPlugin;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.CompletionException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.ThreadFactory;
import java.util.logging.Level;

public final class DatabaseManager {

    private final YodaKitPlugin plugin;
    private final ExecutorService executor;
    private HikariDataSource dataSource;

    public DatabaseManager(YodaKitPlugin plugin) {
        this.plugin = plugin;
        this.executor = Executors.newFixedThreadPool(2, new ThreadFactory() {
            private int counter = 0;

            @Override
            public Thread newThread(Runnable runnable) {
                Thread thread = new Thread(runnable, "YodaKit-DB-" + (++counter));
                thread.setDaemon(true);
                return thread;
            }
        });
    }

    public void initialize() {
        HikariConfig hikari = new HikariConfig();
        hikari.setJdbcUrl(buildJdbcUrl());
        hikari.setUsername(plugin.getConfig().getString("mysql.username", "root"));
        hikari.setPassword(plugin.getConfig().getString("mysql.password", ""));
        hikari.setDriverClassName("com.mysql.cj.jdbc.Driver");
        hikari.setPoolName("YodaKitPool");
        hikari.setMaximumPoolSize(Math.max(2, plugin.getConfig().getInt("mysql.pool.maximum-pool-size", 10)));
        hikari.setMinimumIdle(1);
        hikari.setConnectionTimeout(10000);
        hikari.setInitializationFailTimeout(-1);

        this.dataSource = new HikariDataSource(hikari);

        CompletableFuture.runAsync(this::createTable, executor).exceptionally(ex -> {
            plugin.getLogger().log(Level.SEVERE, "Konnte Datenbank-Tabelle nicht erstellen.", ex);
            return null;
        });
    }

    public CompletableFuture<Void> incrementUsage(UUID uuid, String playerName, long lastUsed) {
        return CompletableFuture.runAsync(() -> {
            String sql = """
                    INSERT INTO yoda_stats (uuid, last_name, usage_count, last_used)
                    VALUES (?, ?, 1, ?)
                    ON DUPLICATE KEY UPDATE
                        last_name = VALUES(last_name),
                        usage_count = usage_count + 1,
                        last_used = VALUES(last_used)
                    """;

            try (Connection connection = dataSource.getConnection();
                 PreparedStatement statement = connection.prepareStatement(sql)) {

                statement.setString(1, uuid.toString());
                statement.setString(2, trimPlayerName(playerName));
                statement.setLong(3, lastUsed);
                statement.executeUpdate();

            } catch (SQLException ex) {
                throw new CompletionException(ex);
            }
        }, executor);
    }

    public CompletableFuture<Optional<PlayerStats>> getStatsByName(String playerName) {
        return CompletableFuture.supplyAsync(() -> {
            String sql = """
                    SELECT uuid, last_name, usage_count, last_used
                    FROM yoda_stats
                    WHERE LOWER(last_name) = LOWER(?)
                    LIMIT 1
                    """;

            try (Connection connection = dataSource.getConnection();
                 PreparedStatement statement = connection.prepareStatement(sql)) {

                statement.setString(1, trimPlayerName(playerName));

                try (ResultSet resultSet = statement.executeQuery()) {
                    if (!resultSet.next()) {
                        return Optional.empty();
                    }

                    PlayerStats stats = new PlayerStats(
                            UUID.fromString(resultSet.getString("uuid")),
                            resultSet.getString("last_name"),
                            resultSet.getInt("usage_count"),
                            resultSet.getLong("last_used")
                    );
                    return Optional.of(stats);
                }

            } catch (SQLException ex) {
                throw new CompletionException(ex);
            }
        }, executor);
    }

    public void shutdown() {
        executor.shutdownNow();

        if (dataSource != null && !dataSource.isClosed()) {
            dataSource.close();
        }
    }

    private void createTable() {
        String sql = """
                CREATE TABLE IF NOT EXISTS yoda_stats (
                    uuid CHAR(36) NOT NULL PRIMARY KEY,
                    last_name VARCHAR(16) NOT NULL,
                    usage_count INT NOT NULL DEFAULT 0,
                    last_used BIGINT NOT NULL DEFAULT 0
                )
                """;

        try (Connection connection = dataSource.getConnection();
             Statement statement = connection.createStatement()) {
            statement.executeUpdate(sql);
        } catch (SQLException ex) {
            throw new CompletionException(ex);
        }
    }

    private String buildJdbcUrl() {
        String host = plugin.getConfig().getString("mysql.host", "localhost");
        int port = plugin.getConfig().getInt("mysql.port", 3306);
        String database = plugin.getConfig().getString("mysql.database", "minecraft");

        return "jdbc:mysql://" + host + ":" + port + "/" + database
                + "?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC";
    }

    private String trimPlayerName(String name) {
        if (name == null || name.isBlank()) {
            return "unknown";
        }
        return name.length() > 16 ? name.substring(0, 16) : name;
    }
}