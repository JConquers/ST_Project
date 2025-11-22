package com.airforce.app.service;

import com.airforce.app.dao.AircraftDao;
import com.airforce.app.dao.FlyingRecordDao;
import com.airforce.app.model.FlyingRecord;

import java.sql.SQLException;

public class DeploymentService {
    private final AircraftDao aircraftDao;
    private final FlyingRecordDao flyingRecordDao;

    public DeploymentService(AircraftDao aircraftDao, FlyingRecordDao flyingRecordDao) {
        this.aircraftDao = aircraftDao;
        this.flyingRecordDao = flyingRecordDao;
    }

    public void recordSortie(String aviatorSn, String aid, long hours) throws SQLException {
        if (hours <= 0)
            throw new IllegalArgumentException("hours must be positive");
        // update aircraft hours in DB via DAO
        try {
            var a = aircraftDao.findByAid(aid);
            if (a == null)
                throw new IllegalStateException("Aircraft not found");
            a.addFlightHours(hours);
            aircraftDao.save(a);
            // save flying record
            FlyingRecord r = new FlyingRecord(aviatorSn, aid, hours);
            flyingRecordDao.save(r);
        } catch (SQLException ex) {
            throw ex;
        }
    }
}