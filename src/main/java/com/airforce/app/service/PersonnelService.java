package com.airforce.app.service;

import com.airforce.app.dao.PersonnelDao;
import com.airforce.app.model.Aviator;

import java.sql.SQLException;

public class PersonnelService {
    private final PersonnelDao dao;

    public PersonnelService(PersonnelDao dao) {
        this.dao = dao;
    }

    public void registerPersonel(Aviator a) throws SQLException {
        dao.saveAviator(a);
    }
}