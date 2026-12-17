package db;

import org.sqlite.SQLiteConfig;

import java.nio.file.Path;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Objects;
import java.util.Properties;

/**
 * Unico punto di accesso al database SQLite (Pattern Singleton).
 * Ogni operazione apre una nuova connessione con foreign key abilitate e la chiude al termine.
 */
public final class DatabaseConnection {

    public static final String DEFAULT_FILE = "db/identifier.sqlite";

    private static DatabaseConnection instance;

    private final Path file;
    private final String url;
    private final Properties properties;

    private DatabaseConnection(Path file) {
        this.file = Objects.requireNonNull(file, "file");
        this.url = "jdbc:sqlite:" + file;
        SQLiteConfig config = new SQLiteConfig();
        config.enforceForeignKeys(true);
        this.properties = config.toProperties();
    }

    public static synchronized DatabaseConnection getInstance() {
        if (instance == null) {
            instance = new DatabaseConnection(Path.of(DEFAULT_FILE));
        }
        return instance;
    }

    // da rimuovere se non serve un DB separato per i test JUnit
    public static DatabaseConnection forFile(Path file) {
        return new DatabaseConnection(file);
    }

    public Path file() {
        return file;
    }

    public Connection open() throws SQLException {
        return DriverManager.getConnection(url, properties);
    }
}