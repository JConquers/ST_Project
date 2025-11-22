package com.airforce.app.service;

import com.airforce.app.dao.AircraftDao;
import com.airforce.app.dao.BaseDao;
import com.airforce.app.model.Base;

import javax.sql.DataSource;
import java.sql.Connection;
import java.sql.SQLException;

public class BaseService {
    private final BaseDao baseDao;
    private final AircraftDao aircraftDao;
    private final DataSource ds;

    public BaseService(DataSource ds, BaseDao baseDao, AircraftDao aircraftDao) {
        this.baseDao = baseDao;
        this.aircraftDao = aircraftDao;
        this.ds = ds;
    }

    public void deployAircraftToBase(String aid, String baseCode) throws SQLException {
        try (Connection c = ds.getConnection()) {
            boolean auto = c.getAutoCommit();
            c.setAutoCommit(false);
            try {
                aircraftDao.assignToBase(aid, baseCode);
                Base b = baseDao.findByCode(baseCode);
                if (b == null)
                    throw new IllegalStateException("Base not found");
                if (!b.canAccept())
                    throw new IllegalStateException("Base is full");
                // Note: intentionally not persisting base holdings to db; the primary
                // persistence is aircraft.base_code
                c.commit();
            } catch (Exception ex) {
                c.rollback();
                throw ex;
            } finally {
                c.setAutoCommit(auto);
            }
        }
    }
}