package com.airforce.app.dao;

import com.airforce.app.model.Aircraft;
import com.airforce.app.model.Fighter;
import com.airforce.app.model.Transport;

import javax.sql.DataSource;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class AircraftDao {
    private final DataSource ds;

    public AircraftDao(DataSource ds) {
        this.ds = ds;
    }

    public void initSchema() throws SQLException {
        try (Connection c = ds.getConnection(); Statement s = c.createStatement()) {
            for (String stmt : InitScript.SQL.split(";")) {
                if (stmt.trim().isEmpty())
                    continue;
                s.execute(stmt);
            }
        }
    }

    public void save(Aircraft a) throws SQLException {
        try (Connection c = ds.getConnection()) {
            String upsert = "INSERT INTO aircraft(aid,type,flight_hours,base_code) VALUES (?, ?, ?, NULL) ON DUPLICATE KEY UPDATE flight_hours = ?";
            try (PreparedStatement ps = c.prepareStatement(upsert)) {
                ps.setString(1, a.getAid());
                ps.setString(2, a.getType());
                ps.setLong(3, a.getFlightHours());
                ps.setLong(4, a.getFlightHours());
                ps.executeUpdate();
            }
        }
    }

    public List<Aircraft> findByBaseCode(String baseCode) throws SQLException {
        List<Aircraft> out = new ArrayList<>();
        try (Connection c = ds.getConnection()) {
            String sql = "SELECT aid, type, flight_hours FROM aircraft WHERE base_code = ?";
            try (PreparedStatement ps = c.prepareStatement(sql)) {
                ps.setString(1, baseCode);
                try (ResultSet rs = ps.executeQuery()) {
                    while (rs.next()) {
                        String aid = rs.getString(1);
                        String type = rs.getString(2);
                        long fh = rs.getLong(3);
                        Aircraft a;
                        if ("Fighter".equals(type))
                            a = new Fighter(aid, 2, 1000, true);
                        else if ("Transport".equals(type))
                            a = new Transport(aid, 2, 1000, 2000);
                        else
                            a = new Fighter(aid, 2, 1000, true);
                        if (fh > 0)
                            a.addFlightHours(fh);
                        out.add(a);
                    }
                }
            }
        }
        return out;
    }

    public void assignToBase(String aid, String baseCode) throws SQLException {
        try (Connection c = ds.getConnection();
                PreparedStatement ps = c.prepareStatement("UPDATE aircraft SET base_code = ? WHERE aid = ?")) {
            ps.setString(1, baseCode);
            ps.setString(2, aid);
            ps.executeUpdate();
        }
    }

    public Aircraft findByAid(String aid) throws SQLException {
        try (Connection c = ds.getConnection();
                PreparedStatement ps = c
                        .prepareStatement("SELECT aid, type, flight_hours , base_code FROM aircraft WHERE aid = ?")) {
            ps.setString(1, aid);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next())
                    return null;
                String type = rs.getString(2);
                long fh = rs.getLong(3);

                String baseCode = rs.getString("base_code");
                
                Aircraft a = "Fighter".equals(type) ? new Fighter(aid, 2, 1000, true)
                : new Transport(aid, 2, 1000, 2000);
                if (fh > 0)
                    a.addFlightHours(fh);
                a.setBaseCode(baseCode);
                return a;
            }
        }
    }
}