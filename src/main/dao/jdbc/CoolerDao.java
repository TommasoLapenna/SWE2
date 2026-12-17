package main.dao.jdbc;

import db.DatabaseConnection;
import main.domain.model.attribute.CoolerType;
import main.domain.model.attribute.Socket;
import main.domain.model.component.Cooler;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Types;

public class CoolerDao extends ComponentDao<Cooler> {

    public CoolerDao(DatabaseConnection db) { super(db); }

    @Override protected String componentType() { return "COOLING"; }
    @Override protected String tableName() { return "cooler"; }

    @Override
    protected void insertChild(Connection conn, int id, Cooler c) throws SQLException {
        String sql = "INSERT INTO cooler (id_component, cooler_type, socket, max_tdp_watts, "
                + "height_mm, radiator_size_mm) VALUES (?, ?, ?, ?, ?, ?)";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            ps.setString(2, c.coolingType().name());
            ps.setString(3, c.supportedSocktes().name());
            ps.setInt(4, c.maxTdp());
            if (c.coolingType() == CoolerType.AIR) {
                ps.setInt(5, c.heightMm());
                ps.setNull(6, Types.INTEGER);
            } else {
                ps.setNull(5, Types.INTEGER);
                ps.setInt(6, c.radiatorSizeMm());
            }
            ps.executeUpdate();
        }
    }

    @Override
    protected Cooler mapRow(ResultSet rs) throws SQLException {
        return new Cooler(
                rs.getInt("id_component"),
                rs.getString("brand"),
                rs.getString("model"),
                rs.getDouble("price"),
                5,
                CoolerType.valueOf(rs.getString("cooler_type")),
                Socket.valueOf(rs.getString("socket")),
                rs.getInt("max_tdp_watts"),
                rs.getInt("height_mm"),            // NULL -> 0
                rs.getInt("radiator_size_mm"));    // NULL -> 0
    }
}
