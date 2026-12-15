package main.dao.jdbc;

import db.DatabaseConnection;
import main.domain.model.attribute.Chipset;
import main.domain.model.attribute.FormFactor;
import main.domain.model.attribute.MemoryGen;
import main.domain.model.attribute.Socket;
import main.domain.model.component.Motherboard;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class MotherboardDao extends ComponentDao<Motherboard> {

    public MotherboardDao(DatabaseConnection db) { super(db); }

    @Override protected String componentType() { return "MOTHERBOARD"; }
    @Override protected String tableName() { return "motherboard"; }

    @Override
    protected void insertChild(Connection conn, int id, Motherboard mb) throws SQLException {
        String sql = "INSERT INTO motherboard (id_component, socket, chipset, form_factor, "
                + "memory_gen, ram_slots, max_memory_gb, max_memory_speed_mhz, "
                + "pcie_x16_slots, m2_slots, sata_ports) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            ps.setString(2, mb.socket().name());
            ps.setString(3, mb.supportedChipset().name());
            ps.setString(4, mb.formFactor().name());
            ps.setString(5, mb.supportedMemoryGen().name());
            ps.setInt(6, mb.ramSlots());
            ps.setInt(7, mb.maxMemoryGb());
            ps.setInt(8, mb.maxMemorySpeedMhz());
            ps.setInt(9, mb.pcieX16Slots());
            ps.setInt(10, mb.m2Slots());
            ps.setInt(11, mb.sataPorts());
            ps.executeUpdate();
        }
    }

    @Override
    protected Motherboard mapRow(ResultSet rs) throws SQLException {
        return new Motherboard(
                rs.getInt("id_component"), rs.getString("brand"),
                rs.getString("model"), rs.getDouble("price"),
                Socket.valueOf(rs.getString("socket")),
                Chipset.valueOf(rs.getString("chipset")),
                FormFactor.valueOf(rs.getString("form_factor")),
                MemoryGen.valueOf(rs.getString("memory_gen")),
                rs.getInt("ram_slots"), rs.getInt("max_memory_gb"),
                rs.getInt("max_memory_speed_mhz"), rs.getInt("pcie_x16_slots"),
                rs.getInt("m2_slots"), rs.getInt("sata_ports"));
    }
}