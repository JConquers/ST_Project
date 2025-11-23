package com.airforce.app.service;

import com.airforce.app.dao.AircraftDao;
import com.airforce.app.model.Aircraft;

import java.sql.SQLException;
import java.util.List;

public class AircraftService {
    private final AircraftDao dao;

    public AircraftService(AircraftDao dao) {
        this.dao = dao;
    }

    public void registerAircraft(Aircraft a) throws SQLException {
        dao.save(a);
    }

    public List<Aircraft> listByBase(String baseCode) throws SQLException {
        return dao.findByBaseCode(baseCode);
    }

    public Aircraft findByAid(String aid) throws SQLException {
        return dao.findByAid(aid);
    }

    public List<Aircraft> listAircraftNeedingOverhaulAtBase(String baseCode) throws SQLException {
        return dao.findFullByBaseCode(baseCode)
                .stream()
                .filter(Aircraft::needsOverhaul)
                .toList();
    }

    public void performOverhaul(String aid) throws SQLException {
        Aircraft a = dao.findByAid(aid);
        if (a == null)
            throw new IllegalArgumentException("Aircraft not found: " + aid);

        if (a.isUnderMaintenance()) 
            throw new IllegalStateException("Aircraft is already under maintenance");

        a.performOverhaul(); 

        dao.save(a); 
    }

}