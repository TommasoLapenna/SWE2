package main.dao.jdbc;

import db.DatabaseConnection;
import main.domain.model.attribute.MemoryGen;
import main.domain.model.component.Memory;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class MemoryDao extends ComponentDao<Memory> {

    public MemoryDao(DatabaseConnection db) { super(db); }

    @Override protected String componentType() { return "MEMORY"; }
    @Override protected String tableName() { return "memory"; }

    @Override
    protected void insertChild(Connection conn, int id, Memory m) throws SQLException {
        String sql = "INSERT INTO memory (id_component, memory_gen, sticks_qty, "
                + "stick_capacity_gb, frequency_mhz) VALUES (?, ?, ?, ?, ?)";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            ps.setString(2, m.memoryGen().name());
            ps.setInt(3, m.sticksQty());
            ps.setInt(4, m.stickCapacityGb());
            ps.setInt(5, m.frequencyMhz());
            ps.executeUpdate();
        }
    }

    @Override
    protected Memory mapRow(ResultSet rs) throws SQLException {
        return new Memory(
                rs.getInt("id_component"), rs.getString("brand"),
                rs.getString("model"), rs.getDouble("price"),
                MemoryGen.valueOf(rs.getString("memory_gen")),
                rs.getInt("sticks_qty"), rs.getInt("stick_capacity_gb"),
                rs.getInt("frequency_mhz"));
    }
}