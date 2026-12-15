package db;

import java.sql.Connection;
import java.sql.SQLException;

//Un blocco di lavoro su una connessione: puo' lanciare SQLException e restituire un risultato.
//le interfacce standard di Java (come Function) non possono lanciare SQLException, che è un'eccezione controllata.
@FunctionalInterface
public interface SqlFunction<T> {
    T apply(Connection connection) throws SQLException;
}
