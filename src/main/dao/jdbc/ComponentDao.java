package main.dao.jdbc;

import java.util.List;
import java.util.ArrayList;
import db.DatabaseConnection;
import db.PersistenceException;
import main.domain.model.component.Component;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.Objects;
import java.util.Optional;

public abstract class ComponentDao<T extends Component> {

    protected final DatabaseConnection db;

    protected ComponentDao(DatabaseConnection db) {
        this.db = Objects.requireNonNull(db, "db");
    }

    // ---- Cosa deve fornire ogni sottoclasse (CpuDao, PeripheralsDao, ...) ----

    /**
     * Il valore della colonna component_type, es. "PERIPHERAL".
     */
    protected abstract String componentType();

    /**
     * Il nome della tabella figlia, es. "peripheral".
     */
    protected abstract String tableName();

    /**
     * Inserisce la riga nella tabella figlia, usando la connessione ricevuta.
     */
    protected abstract void insertChild(Connection conn, int id, T entity) throws SQLException;

    /**
     * Costruisce l'oggetto Java dalla riga corrente del ResultSet.
     */
    protected abstract T mapRow(ResultSet rs) throws SQLException;

    // ---- INSERT ----

    public int insert(T entity) throws SQLException {
        try (Connection conn = db.open()) {
            conn.setAutoCommit(false);          // inizio transazione
            try {
                int id = insertParent(conn, entity);  //inserimento di dati comuni in component
                insertChild(conn, id, entity);  // stessa connessione!
                conn.commit();                  // entrambe le INSERT riuscite
                return id;
            } catch (SQLException e) {
                conn.rollback();                // annulla anche la prima INSERT
                throw e;
            }
        }
    }

    private int insertParent(Connection conn, T entity) throws SQLException {
        String sql = "INSERT INTO component (component_type, brand, model, price) "
                + "VALUES (?, ?, ?, ?)";
        try (PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, componentType());
            ps.setString(2, entity.brand());
            ps.setString(3, entity.model());
            ps.setDouble(4, entity.price());
            ps.executeUpdate();

            try (ResultSet keys = ps.getGeneratedKeys()) {
                keys.next();
                return keys.getInt(1);
            }
        }
    }

    // ---- SELECT ----

    protected String baseSelect() {
        return "SELECT c.id_component, c.brand, c.model, c.price, t.* "
                + "FROM component c "
                + "JOIN " + tableName() + " t ON t.id_component = c.id_component ";
    }

    public Optional<T> findById(int id) throws SQLException {
        String sql = baseSelect() + "WHERE c.id_component = ?";
        try (Connection conn = db.open();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(mapRow(rs));
                }
                return Optional.empty();
            }
        }
    }

    public List<T> findAll() throws SQLException {
        String sql = baseSelect() + "ORDER BY c.id_component";
        List<T> result = new ArrayList<>();
        try (Connection conn = db.open();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                result.add(mapRow(rs));
            }
        }
        return result;
    }

    public boolean delete(int id) throws SQLException {
        String sql = "DELETE FROM component WHERE id_component = ? AND component_type = ?";
        try (Connection conn = db.open();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            ps.setString(2, componentType());
            return ps.executeUpdate() > 0;
        }
    }
}