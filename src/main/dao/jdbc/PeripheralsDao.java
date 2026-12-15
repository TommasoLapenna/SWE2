package main.dao.jdbc;

import db.DatabaseConnection;
import main.domain.model.component.Peripherals;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class PeripheralsDao extends ComponentDao<Peripherals> {

    public PeripheralsDao(DatabaseConnection db) { super(db); }

    @Override protected String componentType() { return "PERIPHERAL"; }
    @Override protected String tableName() { return "peripheral"; }

    @Override
    protected void insertChild(Connection conn, int id, Peripherals p) throws SQLException {
        String sql = "INSERT INTO peripheral (id_component, power_draw_watts) VALUES (?, ?)";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            ps.setInt(2, p.powerDrawWatts());
            ps.executeUpdate();
        }
    }

    @Override
    protected Peripherals mapRow(ResultSet rs) throws SQLException {
        return new Peripherals(
                rs.getInt("id_component"), rs.getString("brand"),
                rs.getString("model"), rs.getDouble("price"),
                rs.getInt("power_draw_watts"));
    }
}
