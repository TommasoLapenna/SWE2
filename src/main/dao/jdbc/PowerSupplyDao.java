package main.dao.jdbc;

import db.DatabaseConnection;
import main.domain.model.attribute.EfficencyRating;
import main.domain.model.attribute.PsuFormFactor;
import main.domain.model.component.PowerSupply;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class PowerSupplyDao extends ComponentDao<PowerSupply> {

    public PowerSupplyDao(DatabaseConnection db) { super(db); }

    @Override protected String componentType() { return "POWER_SUPPLY"; }
    @Override protected String tableName() { return "power_supply"; }

    @Override
    protected void insertChild(Connection conn, int id, PowerSupply psu) throws SQLException {
        String sql = "INSERT INTO power_supply (id_component, wattage, efficiency_rating, "
                + "form_factor, pcie_connectors) VALUES (?, ?, ?, ?, ?)";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            ps.setInt(2, psu.wattage());
            ps.setString(3, psu.efficiencyRating().name());
            ps.setString(4, psu.formFactor().name());
            ps.setInt(5, psu.pcieConnectors());
            ps.executeUpdate();
        }
    }

    @Override
    protected PowerSupply mapRow(ResultSet rs) throws SQLException {
        return new PowerSupply(
                rs.getInt("id_component"), rs.getString("brand"),
                rs.getString("model"), rs.getDouble("price"),
                rs.getInt("wattage"),
                EfficencyRating.valueOf(rs.getString("efficiency_rating")),
                PsuFormFactor.valueOf(rs.getString("form_factor")),
                rs.getInt("pcie_connectors"));
    }
}