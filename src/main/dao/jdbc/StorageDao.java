package main.dao.jdbc;

import db.DatabaseConnection;
import main.domain.model.attribute.StorageTech;
import main.domain.model.attribute.StorageType;
import main.domain.model.component.Storage;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class StorageDao extends ComponentDao<Storage> {

    public StorageDao(DatabaseConnection db) { super(db); }

    @Override protected String componentType() { return "STORAGE"; }
    @Override protected String tableName() { return "storage"; }

    @Override
    protected void insertChild(Connection conn, int id, Storage s) throws SQLException {
        String sql = "INSERT INTO storage (id_component, storage_type, storage_tech, capacity_gb) "
                + "VALUES (?, ?, ?, ?)";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            ps.setString(2, s.storageType().name());
            ps.setString(3, s.storageTech().name());
            ps.setInt(4, s.CapacityGb());
            ps.executeUpdate();
        }
    }

    @Override
    protected Storage mapRow(ResultSet rs) throws SQLException {
        return new Storage(
                rs.getInt("id_component"), rs.getString("brand"),
                rs.getString("model"), rs.getDouble("price"),
                StorageType.valueOf(rs.getString("storage_type")),
                StorageTech.valueOf(rs.getString("storage_tech")),
                rs.getInt("capacity_gb"));
    }
}