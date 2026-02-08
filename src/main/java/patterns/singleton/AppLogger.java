package patterns.singleton;

import java.util.logging.Logger;

/**
 * Singleton Pattern: simple shared logging service.
 */
public final class AppLogger {
    private static volatile AppLogger instance;
    private final Logger logger;

    private AppLogger() {
        this.logger = Logger.getLogger("AlibiApi");
    }

    public static AppLogger getInstance() {
        if (instance == null) {
            synchronized (AppLogger.class) {
                if (instance == null) {
                    instance = new AppLogger();
                }
            }
        }
        return instance;
    }

    public Logger getLogger() {
        return logger;
    }
}
