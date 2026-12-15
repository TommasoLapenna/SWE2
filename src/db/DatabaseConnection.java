package db;

import org.sqlite.SQLiteConfig;

import java.nio.file.Path;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Objects;
import java.util.Properties;

 //Unico punto di accesso al database SQLite.
 // <p>Pattern Singleton per l'applicazione

 //<p>Ogni operazione apre una connessione nuova e la chiude alla fine: con SQLite locale
 //costa poco ed evita problemi di thread (JavaFX usa thread diversi). Le foreign key sono
 //attivate SEMPRE: in SQLite sono spente di default e vanno abilitate su ogni connessione.

 //<p>I DAO non gestiscono connessioni a mano: usano read() per le letture e
 // write() per le scritture (transazione: tutto o niente).


public final class DatabaseConnection {

    public static final String DEFAULT_FILE = "db/identifier.sqlite";

    private static DatabaseConnection instance;   //istance contiene l'istanza Singleton dell'applicazione

    private final Path file;
    private final String url;
    private final Properties properties;  //contiene le proprietà per la connessione a SQLite

    private DatabaseConnection(Path file) {
        this.file = Objects.requireNonNull(file, "file");
        this.url = "jdbc:sqlite:" + file;
        SQLiteConfig config = new SQLiteConfig();
        config.enforceForeignKeys(true);  // ATTIVAZIONE FOREIGN KEY , DI DEFAULT DISATTIVATE SU SQLITE
        this.properties = config.toProperties();
    }

    public static synchronized DatabaseConnection getInstance() {  //Controlla se esiste già un'istanza, senno la crea e la restituisce
        if (instance == null) {                                       //synchronized per i thread
            instance = new DatabaseConnection(Path.of(DEFAULT_FILE));
        }
        return instance;
    }

    public static DatabaseConnection forFile(Path file) {   //utile per usare un altro db per i test
        return new DatabaseConnection(file);
    }

    public Path file() {
        return file;
    }

    public Connection open() throws SQLException {   // Apre una connessione con le foreign key attive, chi la apre la deve chiudere

        return DriverManager.getConnection(url, properties);
    }

    public <T> T read(SqlFunction<T> work, String errorMessage) {
        try (Connection connection = open()) {
            return work.apply(connection);
        } catch (SQLException e) {
            throw new PersistenceException(errorMessage, e);
        }
    }

      //Esegue una scrittura in una transazione: se il lavoro termina bene si fa commit,
      //se lancia un'eccezione si fa rollback

    public <T> T write(SqlFunction<T> work, String errorMessage) {
        try (Connection connection = open()) {
            connection.setAutoCommit(false);
            try {
                T result = work.apply(connection);
                connection.commit();
                return result;
            } catch (SQLException | RuntimeException e) {
                try {
                    connection.rollback();
                } catch (SQLException rollbackError) {
                    e.addSuppressed(rollbackError);
                }
                throw e;
            }
        } catch (SQLException e) {
            throw new PersistenceException(errorMessage, e);
        }
    }
}
