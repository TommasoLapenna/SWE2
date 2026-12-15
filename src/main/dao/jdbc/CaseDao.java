package main.dao.jdbc;

import db.DatabaseConnection;
import main.domain.model.attribute.FormFactor;
import main.domain.model.attribute.PsuFormFactor;
import main.domain.model.component.Case;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Types;

public class CaseDao extends ComponentDao<Case> {

    public CaseDao(DatabaseConnection db) { super(db); }

    @Override protected String componentType() { return "PC_CASE"; }
    @Override protected String tableName() { return "pc_case"; }

    @Override
    protected void insertChild(Connection conn, int id, Case c) throws SQLException {
        String sql = "INSERT INTO pc_case (id_component, power_draw_watts, max_form_factor, "
                + "max_psu_form_factor, max_gpu_length_mm, max_cooler_height_mm, "
                + "expansion_slots, drive_bays, max_radiator_mm) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            ps.setInt(2, c.powerDrawWatts());
            ps.setString(3, c.maxFormFactor().name());
            ps.setString(4, c.maxSupportedPsuForms().name());
            ps.setInt(5, c.maxGpuLengthMm());
            ps.setInt(6, c.maxCoolerHeightMm());
            ps.setInt(7, c.expansionSlots());
            ps.setInt(8, c.driveBays());
            if (c.maxSupportedRadiatorsMm() == null) {
                ps.setNull(9, Types.INTEGER);
            } else {
                ps.setInt(9, c.maxSupportedRadiatorsMm());
            }
            ps.executeUpdate();
        }
    }

    @Override
    protected Case mapRow(ResultSet rs) throws SQLException {
        int rawRad = rs.getInt("max_radiator_mm");
        Integer maxRadiator = rs.wasNull() ? null : rawRad;

        return new Case(
                rs.getInt("id_component"),
                rs.getString("brand"),
                rs.getString("model"),
                rs.getDouble("price"),
                rs.getInt("power_draw_watts"),
                FormFactor.valueOf(rs.getString("max_form_factor")),
                PsuFormFactor.valueOf(rs.getString("max_psu_form_factor")),
                rs.getInt("max_gpu_length_mm"),
                rs.getInt("max_cooler_height_mm"),
                rs.getInt("expansion_slots"),
                rs.getInt("drive_bays"),
                maxRadiator
        );
    }
}