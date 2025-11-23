package com.airforce.app.dao;

import com.airforce.app.model.Base;

import javax.sql.DataSource;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class BaseDao {
    private final DataSource ds;

    public BaseDao(DataSource ds) {
        this.ds = ds;
    }

    public void save(Base b) throws SQLException {
        try (Connection c = ds.getConnection();
                PreparedStatement ps = c
                        .prepareStatement("INSERT INTO bases(code, holding_capacity, commander_sn) VALUES (?, ?, ?)")) {
            ps.setString(1, b.getCode());
            ps.setInt(2, b.getHoldingCapacity());
            ps.setString(3, b.getCommanderServiceNumber());
            ps.executeUpdate();
        }
    }

    public Base findByCode(String code) throws SQLException {
        try (Connection c = ds.getConnection();
                PreparedStatement ps = c
                        .prepareStatement("SELECT code, holding_capacity, commander_sn FROM bases  WHERE code = ?")) {
            ps.setString(1, code);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next())
                    return null;
                Base b = new Base(rs.getString(1), rs.getInt(2));
                b.setCommander(rs.getString(3));

                // Getting list of aircrafts deployed at this base
                PreparedStatement ps2 = c.prepareStatement(
                        "SELECT aid FROM aircraft WHERE base_code = ?");

                ps2.setString(1, code);

                ResultSet rs2 = ps2.executeQuery();

                List<String> aircraftAids = new ArrayList<>();

                while (rs2.next()) {
                    aircraftAids.add(rs2.getString(1));
                }
                b.setHoldings(aircraftAids);

                return b;
            }
        }
    }

    public void deleteByCode(String code) throws SQLException {
        try (Connection c = ds.getConnection();
                PreparedStatement ps = c.prepareStatement("DELETE FROM bases WHERE code = ?")) {
            ps.setString(1, code);
            ps.executeUpdate();
        }
    }
}