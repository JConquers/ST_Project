// package com.airforce.app.service;

// import com.airforce.app.dao.AircraftDao;
// import com.airforce.app.dao.BaseDao;
// import com.airforce.app.dao.DataSourceProvider;
// import com.airforce.app.model.Fighter;

// import com.airforce.app.service.BaseService;

// import org.junit.jupiter.api.*;

// import javax.sql.DataSource;
// import java.sql.Connection;
// import java.sql.PreparedStatement;

// import static org.junit.jupiter.api.Assertions.*;

// public class BaseServiceIntegrationTest {

//     static String url = "jdbc:mysql://localhost:3306/airforce";

//     private static DataSource ds = DataSourceProvider.create(url, "root", "ST_Proj123!");;
//     private static AircraftDao aircraftDao;
//     private static BaseDao baseDao;
//     private static BaseService baseService;

//     @BeforeAll
//     public static void setUp() throws Exception {
//         mysql.start();
//         ds = DataSourceProvider.create(mysql.getJdbcUrl(), mysql.getUsername(), mysql.getPassword());
//         aircraftDao = new AircraftDao(ds);
//         baseDao = new BaseDao(ds);
//         aircraftDao.initSchema();
//         baseService = new BaseService(ds, baseDao, aircraftDao);

//         try (Connection c = ds.getConnection()) {
//             try (PreparedStatement ps = c
//                     .prepareStatement("INSERT INTO bases(code, holding_capacity) VALUES (?, ?), (?, ?)")) {
//                 ps.setString(1, "B1");
//                 ps.setInt(2, 1);
//                 ps.setString(3, "B2");
//                 ps.setInt(4, 5);
//                 ps.executeUpdate();
//             }
//         }

//         Fighter f = new Fighter("IADEP1", 2, 1000, true);
//         aircraftDao.save(f);
//     }

//     @AfterAll
//     public static void tearDown() {
//         mysql.stop();
//     }

//     @Test
//     public void deployAircraft_transactionally_assignsAndCommits() throws Exception {
//         baseService.deployAircraftToBase("IADEP1", "B1");
//         var found = aircraftDao.findByAid("IADEP1");
//         assertNotNull(found);
//     }
// }
package com.airforce.app.service;

import com.airforce.app.dao.AircraftDao;
import com.airforce.app.dao.BaseDao;
import com.airforce.app.dao.DataSourceProvider;
import com.airforce.app.model.Fighter;

import com.airforce.app.service.BaseService;

import org.junit.jupiter.api.*;

import javax.sql.DataSource;
import java.sql.Connection;
import java.sql.PreparedStatement;

import static org.junit.jupiter.api.Assertions.*;

public class BaseServiceIT {

    static String url = "jdbc:mysql://localhost:3306/airforce?createDatabaseIfNotExist=true&serverTimezone=UTC";
    private static DataSource ds;
    private static AircraftDao aircraftDao;
    private static BaseDao baseDao;
    private static BaseService baseService;

    @BeforeAll
    public static void setUp() throws Exception {

        // use REAL MySQL (NO DOCKER)
        ds = DataSourceProvider.create(url, "root", "ST_Proj123!");

        // DAOs
        aircraftDao = new AircraftDao(ds);
        baseDao = new BaseDao(ds);

        // Create tables
        aircraftDao.initSchema();
        // baseDao.initSchema();
        try (Connection c = ds.getConnection()) {
            c.prepareStatement("DELETE FROM flying_records").executeUpdate();
            c.prepareStatement("DELETE FROM aircraft").executeUpdate();
            c.prepareStatement("DELETE FROM bases").executeUpdate();
            c.prepareStatement("DELETE FROM aviators").executeUpdate();
        }

        // Service
        baseService = new BaseService(ds, baseDao, aircraftDao);

        // Insert base test data
        try (Connection c = ds.getConnection()) {
            try (PreparedStatement ps = c
                    .prepareStatement("INSERT INTO bases(code, holding_capacity) VALUES (?, ?), (?, ?)")) {
                ps.setString(1, "B1");
                ps.setInt(2, 1);
                ps.setString(3, "B2");
                ps.setInt(4, 5);
                ps.executeUpdate();
            }
        }

        Fighter f = new Fighter("IADEP1", 2, 1000, true);
        aircraftDao.save(f);
    }

    @Test
    public void deployAircraft_transactionally_assignsAndCommits() throws Exception {
        baseService.deployAircraftToBase("IADEP1", "B1");
        var found = aircraftDao.findByAid("IADEP1");
        assertNotNull(found);
        assertEquals("B1", found.getBaseCode());
    }
}
