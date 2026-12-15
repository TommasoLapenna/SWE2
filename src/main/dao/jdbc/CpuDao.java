package main.dao.jdbc;

import db.DatabaseConnection;
import main.domain.model.attribute.MemoryGen;
import main.domain.model.attribute.Socket;
import main.domain.model.component.Cpu;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class CpuDao extends ComponentDao<Cpu> {

    public CpuDao(DatabaseConnection db) { super(db); }

    @Override protected String componentType() { return "CPU"; }
    @Override protected String tableName() { return "cpu"; }

    @Override
    protected void insertChild(Connection conn, int id, Cpu cpu) throws SQLException {
        String sql = "INSERT INTO cpu (id_component, socket, cores, threads, base_clock_ghz, "
                + "tdp_watts, memory_gen, integrated_gpu, cooler_included) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            ps.setString(2, cpu.socket().name());
            ps.setInt(3, cpu.cores());
            ps.setInt(4, cpu.threads());
            ps.setDouble(5, cpu.baseClockGhz());
            ps.setInt(6, cpu.tdpWatts());
            ps.setString(7, cpu.memoryGen().name());
            ps.setInt(8, cpu.integratedGpu() ? 1 : 0);
            ps.setInt(9, cpu.coolerIncluded() ? 1 : 0);
            ps.executeUpdate();
        }
    }

    @Override
    protected Cpu mapRow(ResultSet rs) throws SQLException {
        return new Cpu(
                rs.getInt("id_component"),
                rs.getString("brand"),
                rs.getString("model"),
                rs.getDouble("price"),
                rs.getInt("tdp_watts"),
                Socket.valueOf(rs.getString("socket")),
                rs.getInt("cores"),
                rs.getInt("threads"),
                rs.getDouble("base_clock_ghz"),
                MemoryGen.valueOf(rs.getString("memory_gen")),
                rs.getInt("integrated_gpu") == 1,
                rs.getInt("cooler_included") == 1
        );
    }
}