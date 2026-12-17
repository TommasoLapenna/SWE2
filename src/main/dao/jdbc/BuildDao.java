package main.dao.jdbc;

import db.DatabaseConnection;
import main.domain.model.PcBuilder;
import main.domain.model.attribute.ComponentType;
import main.domain.model.component.Component;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

public class BuildDao {

    private final DatabaseConnection db;
    // un DAO per ogni tipo di componente, serve per ricostruire i componenti di una build
    private final Map<ComponentType, ComponentDao<? extends Component>> componentDaos;

    public BuildDao(DatabaseConnection db,
                    Map<ComponentType, ComponentDao<? extends Component>> componentDaos) {
        this.db = db;
        this.componentDaos = componentDaos;
    }

    // ---- SAVE ----

    public int save(PcBuilder builder) throws SQLException {
        try (Connection conn = db.open()) {
            conn.setAutoCommit(false);          // inizio transazione
            try {
                int id = insertBuild(conn, builder.name());
                insertComponents(conn, id, builder);
                conn.commit();
                builder.setId(id);              // da qui la build ha il suo id
                return id;
            } catch (SQLException e) {
                conn.rollback();                // non resta una build a metà
                throw e;
            }
        }
    }

    private int insertBuild(Connection conn, String name) throws SQLException {
        String sql = "INSERT INTO build (nome) VALUES (?)";
        try (PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, name);
            ps.executeUpdate();

            try (ResultSet keys = ps.getGeneratedKeys()) {
                keys.next();
                return keys.getInt(1);
            }
        }
    }

    private void insertComponents(Connection conn, int idBuild, PcBuilder builder) throws SQLException {
        // conto quante volte compare ogni componente: id -> quantità
        Map<Integer, Integer> quantities = new HashMap<>();
        for (ComponentType type : ComponentType.values()) {
            for (Component c : builder.getComponents(type)) {
                quantities.put(c.id(), quantities.getOrDefault(c.id(), 0) + 1);
            }
        }

        String sql = "INSERT INTO build_component (id_build, id_component, quantity) VALUES (?, ?, ?)";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            for (Map.Entry<Integer, Integer> entry : quantities.entrySet()) {
                ps.setInt(1, idBuild);
                ps.setInt(2, entry.getKey());
                ps.setInt(3, entry.getValue());
                ps.executeUpdate();
            }
        }
    }

    // ---- UPDATE ----

    public boolean update(PcBuilder builder) throws SQLException {
        try (Connection conn = db.open()) {
            conn.setAutoCommit(false);
            try {
                String sql = "UPDATE build SET nome = ? WHERE id_build = ?";
                int rows;
                try (PreparedStatement ps = conn.prepareStatement(sql)) {
                    ps.setString(1, builder.name());
                    ps.setInt(2, builder.id());
                    rows = ps.executeUpdate();
                }
                if (rows == 0) {
                    return false;               // la build non esiste, niente da fare
                }

                // più semplice: cancello tutte le righe e le reinserisco
                String deleteSql = "DELETE FROM build_component WHERE id_build = ?";
                try (PreparedStatement ps = conn.prepareStatement(deleteSql)) {
                    ps.setInt(1, builder.id());
                    ps.executeUpdate();
                }
                insertComponents(conn, builder.id(), builder);

                conn.commit();
                return true;
            } catch (SQLException e) {
                conn.rollback();
                throw e;
            }
        }
    }

    // ---- SELECT ----

    public Optional<PcBuilder> findById(int id) throws SQLException {
        try (Connection conn = db.open()) {
            String name = findName(conn, id);
            if (name == null) {
                return Optional.empty();
            }

            PcBuilder builder = new PcBuilder(name);
            builder.setId(id);

            String sql = "SELECT bc.id_component, bc.quantity, c.component_type "
                    + "FROM build_component bc "
                    + "JOIN component c ON c.id_component = bc.id_component "
                    + "WHERE bc.id_build = ? "
                    + "ORDER BY bc.id_component";
            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setInt(1, id);
                try (ResultSet rs = ps.executeQuery()) {
                    while (rs.next()) {
                        ComponentType type = ComponentType.valueOf(rs.getString("component_type"));
                        int idComponent = rs.getInt("id_component");
                        int quantity = rs.getInt("quantity");

                        // il DAO del tipo giusto ricostruisce il componente
                        Component c = componentDaos.get(type).findById(idComponent).orElseThrow();
                        for (int i = 0; i < quantity; i++) {
                            builder.addComponent(c);
                        }
                    }
                }
            }
            return Optional.of(builder);
        }
    }

    private String findName(Connection conn, int id) throws SQLException {
        String sql = "SELECT nome FROM build WHERE id_build = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getString("nome");
                }
                return null;
            }
        }
    }

    public List<PcBuilder> findAll() throws SQLException {
        // prima leggo tutti gli id, poi carico ogni build
        List<Integer> ids = new ArrayList<>();
        String sql = "SELECT id_build FROM build ORDER BY id_build";
        try (Connection conn = db.open();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                ids.add(rs.getInt("id_build"));
            }
        }

        List<PcBuilder> result = new ArrayList<>();
        for (int id : ids) {
            result.add(findById(id).orElseThrow());
        }
        return result;
    }

    // ---- DELETE ----

    public boolean delete(int id) throws SQLException {
        String sql = "DELETE FROM build WHERE id_build = ?";
        try (Connection conn = db.open();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;   // build_component si svuota col CASCADE
        }
    }
}