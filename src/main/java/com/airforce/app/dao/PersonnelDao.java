package com.airforce.app.dao;

import com.airforce.app.model.Aviator;

import javax.sql.DataSource;
import java.sql.*;

public class PersonnelDao {
    private final DataSource ds;

    public PersonnelDao(DataSource ds) {
        this.ds = ds;
    }

    public void saveAviator(Aviator a) throws SQLException {
        try (Connection c = ds.getConnection();
                PreparedStatement ps = c.prepareStatement("INSERT INTO aviators(service_number,name) VALUES (?, ?)",
                        Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, a.getServiceNumber());
            ps.setString(2, a.getName());
            ps.executeUpdate();
        }
    }
}