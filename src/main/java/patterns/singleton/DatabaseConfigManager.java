package patterns.singleton;

/**
 * Singleton Pattern: central place for DB configuration.
 * In this project we still use Spring's DataSource, but this class demonstrates the pattern explicitly.
 */
public final class DatabaseConfigManager {
    private static volatile DatabaseConfigManager instance;

    private final String jdbcUrl;

    private DatabaseConfigManager() {
        // Allows overriding via -Dapp.db.url=...
        this.jdbcUrl = System.getProperty("app.db.url", "jdbc:sqlite:./alibi.db");
    }

    public static DatabaseConfigManager getInstance() {
        if (instance == null) {
            synchronized (DatabaseConfigManager.class) {
                if (instance == null) {
                    instance = new DatabaseConfigManager();
                }
            }
        }
        return instance;
    }

    public String getJdbcUrl() {
        return jdbcUrl;
    }
}
