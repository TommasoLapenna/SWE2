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

    public T insert(T entity) {
        Objects.requireNonNull(entity, "entity");
        int id = db.write(connection -> {
            int componentId = insertParent(connection, entity);
            insertChild(connection, componentId, entity);
            return componentId;
        }, "Inserimento del componente " + entity.name() + " fallito");
        return findById(id).orElseThrow(() -> new PersistenceException(
                "Componente appena inserito non trovato: " + id));
    }

    public boolean update(T entity) {
        Objects.requireNonNull(entity, "entity");
        return db.write(connection -> {
            String sql = "UPDATE component SET brand = ?, model = ?, price = ? "
                    + "WHERE id_component = ? AND component_type = ?";
            try (PreparedStatement ps = connection.prepareStatement(sql)) {
                ps.setString(1, entity.brand());
                ps.setString(2, entity.model());
                ps.setDouble(3, entity.price());
                ps.setInt(4, entity.id());
                ps.setString(5, componentType());
                if (ps.executeUpdate() == 0) {
                    return false;
                }
            }
            try (PreparedStatement ps = connection.prepareStatement(
                    "DELETE FROM " + tableName() + " WHERE id_component = ?")) {
                ps.setInt(1, entity.id());
                ps.executeUpdate();
            }
            insertChild(connection, entity.id(), entity);
            return true;
        }, "Aggiornamento del componente " + entity.id() + " fallito");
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

    public Optional<T> findById(int id) {
        return db.read(connection -> {
            String sql = baseSelect() + "WHERE c.id_component = ?";
            try (PreparedStatement ps = connection.prepareStatement(sql)) {
                ps.setInt(1, id);
                try (ResultSet rs = ps.executeQuery()) {
                    if (rs.next()) {
                        return Optional.of(mapRow(rs));
                    }
                    return Optional.empty();
                }
            }
        }, "Lettura del componente " + id + " fallita");
    }

    public List<T> findAll() {
        return db.read(connection -> {
            String sql = baseSelect() + "ORDER BY c.id_component";
            List<T> result = new ArrayList<>();
            try (PreparedStatement ps = connection.prepareStatement(sql);
                 ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    result.add(mapRow(rs));
                }
            }
            return List.copyOf(result);
        }, "Lettura dei componenti " + componentType() + " fallita");
    }

    public boolean delete(int id) {
        return db.write(connection -> {
            String sql = "DELETE FROM component WHERE id_component = ? AND component_type = ?";
            try (PreparedStatement ps = connection.prepareStatement(sql)) {
                ps.setInt(1, id);
                ps.setString(2, componentType());
                return ps.executeUpdate() > 0;
            }
        }, "Cancellazione del componente " + id + " fallita");
    }
}