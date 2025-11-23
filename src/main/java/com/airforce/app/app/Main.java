package com.airforce.app.app;

import com.airforce.app.dao.*;
import com.airforce.app.model.*;
import com.airforce.app.service.*;

import javax.sql.DataSource;
import java.util.List;

public class Main {
    public static void main(String[] args) throws Exception {

        System.out.println("AirforceDB complete starter - demo");

        String url = "jdbc:mysql://localhost:3306/airforce?createDatabaseIfNotExist=true";

        DataSource ds = DataSourceProvider.create(url, "root", "ST_Proj123!");

        // AircraftDao aircraftDao = new AircraftDao(ds);
        // BaseDao baseDao = new BaseDao(ds);
        // PersonnelDao personelDao = new PersonnelDao(ds);
        // FlyingRecordDao flyingRecordDao = new FlyingRecordDao(ds);

        // aircraftDao.initSchema();

        // Aircraft f = new Fighter("IA100", 2, 2000, true);
        // f.addFlightHours(500);
        // aircraftDao.save(f);

        // Base b = new Base("B1", 5);
        // baseDao.save(b);

        // List<Aircraft> list = aircraftDao.findByBaseCode("B1");
        // System.out.println("Aircraft at B1: " + list.size());

        CliApp app = new CliApp(ds);
        InitScript.run(ds.getConnection());
        app.app();

    }
}
