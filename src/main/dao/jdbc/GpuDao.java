package main.dao.jdbc;

import db.DatabaseConnection;
import main.domain.model.component.Gpu;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
public class GpuDao extends ComponentDao<Gpu> {

    public GpuDao(DatabaseConnection db) { super(db); }

    @Override protected String componentType() { return "GPU"; }
    @Override protected String tableName() { return "gpu"; }

    @Override
    protected void insertChild(Connection conn, int id, Gpu gpu) throws SQLException {
        String sql = "INSERT INTO gpu (id_component, tdp_watts, vram_gb, length_mm, slot_width, "
                + "recommended_psu_watts, power_connectors) VALUES (?, ?, ?, ?, ?, ?, ?)";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            ps.setInt(2, gpu.tdpWatts());
            ps.setInt(3, gpu.vramCapacityGb());
            ps.setInt(4, gpu.lenghtMm());
            ps.setDouble(5, gpu.slotWidth());
            ps.setInt(6, gpu.recommendedPsuWatts());
            ps.setInt(7, gpu.powerConnectors());
            ps.executeUpdate();
        }
    }

    @Override
    protected Gpu mapRow(ResultSet rs) throws SQLException {
        return new Gpu(
                rs.getInt("id_component"), rs.getString("brand"),
                rs.getString("model"), rs.getDouble("price"),
                rs.getInt("tdp_watts"), rs.getInt("vram_gb"),
                rs.getInt("length_mm"), rs.getDouble("slot_width"),
                rs.getInt("recommended_psu_watts"), rs.getInt("power_connectors"));
    }
}