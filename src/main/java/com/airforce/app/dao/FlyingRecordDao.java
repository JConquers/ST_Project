package com.airforce.app.dao;

import com.airforce.app.model.FlyingRecord;

import javax.sql.DataSource;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;

public class FlyingRecordDao {
    private final DataSource ds;

    public FlyingRecordDao(DataSource ds) {
        this.ds = ds;
    }

    public void save(FlyingRecord r) throws SQLException {
        try (Connection c = ds.getConnection();
                PreparedStatement ps = c
                        .prepareStatement("INSERT INTO flying_records(aviator_sn, aid, hours) VALUES (?, ?, ?)")) {
            ps.setString(1, r.getAviatorSn());
            ps.setString(2, r.getAid());
            ps.setLong(3, r.getHours());
            ps.executeUpdate();
        }
    }
}