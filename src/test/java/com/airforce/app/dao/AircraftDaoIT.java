// package com.airforce.app.dao;

// import com.airforce.app.model.Aircraft;
// import com.airforce.app.model.Fighter;

// import com.airforce.app.dao.AircraftDao;
// import com.airforce.app.dao.DataSourceProvider;

// import org.junit.jupiter.api.*;

// import javax.sql.DataSource;
// import java.sql.Connection;
// import java.sql.PreparedStatement;
// import java.util.List;

// import static org.junit.jupiter.api.Assertions.*;

// public class AircraftDaoIntegrationTest {
//     static String url = "jdbc:mysql://localhost:3306/airforce";
//     private static DataSource ds = DataSourceProvider.create(url, "root", "ST_Proj123!");;
//     private static AircraftDao dao;

//     @BeforeAll
//     public static void setUp() throws Exception {
//         mysql.start();
//         ds = DataSourceProvider.create(mysql.getJdbcUrl(), mysql.getUsername(), mysql.getPassword());
//         dao = new AircraftDao(ds);
//         dao.initSchema();
//     }

//     @AfterAll
//     public static void tearDown() {
//         mysql.stop();
//     }

//     @Test
//     public void findByBaseCode_returnsOnlyThatBaseAircraft() throws Exception {
//         try (Connection c = ds.getConnection()) {
//             try (PreparedStatement ps = c
//                     .prepareStatement("INSERT INTO bases(code, holding_capacity) VALUES (?, ?), (?, ?)")) {
//                 ps.setString(1, "B1");
//                 ps.setInt(2, 5);
//                 ps.setString(3, "B2");
//                 ps.setInt(4, 5);
//                 ps.executeUpdate();
//             }
//             try (PreparedStatement ps = c.prepareStatement(
//                     "INSERT INTO aircraft(aid,type,flight_hours,base_code) VALUES (?, ?, ?, ?), (?, ?, ?, ?)")) {
//                 ps.setString(1, "IAA1");
//                 ps.setString(2, "Fighter");
//                 ps.setLong(3, 10);
//                 ps.setString(4, "B1");
//                 ps.setString(5, "IAA2");
//                 ps.setString(6, "Transport");
//                 ps.setLong(7, 20);
//                 ps.setString(8, "B2");
//                 ps.executeUpdate();
//             }
//         }

//         List<Aircraft> list = dao.findByBaseCode("B1");
//         assertEquals(1, list.size());
//         assertEquals("IAA1", list.get(0).getAid());
//     }

//     @Test
//     public void assignToBase_updatesBaseCode() throws Exception {
//         Fighter f = new Fighter("IAZ9", 2, 1000, true);
//         dao.save(f);
//         dao.assignToBase("IAZ9", "B1");
//         Aircraft found = dao.findByAid("IAZ9");
//         assertNotNull(found);
//     }
// }

package com.airforce.app.dao;

import com.airforce.app.model.Aircraft;
import com.airforce.app.model.Fighter;

import com.airforce.app.dao.AircraftDao;
import com.airforce.app.dao.DataSourceProvider;

import org.junit.jupiter.api.*;

import javax.sql.DataSource;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

public class AircraftDaoIT {

    static String url = "jdbc:mysql://localhost:3306/airforce?createDatabaseIfNotExist=true&serverTimezone=UTC";

    private static DataSource ds;
    private static AircraftDao dao;

    @BeforeAll
    public static void setUp() throws Exception {

        // Direct real MySQL connection
        ds = DataSourceProvider.create(url, "root", "ST_Proj123!");

        dao = new AircraftDao(ds);

        // Create schema tables
        dao.initSchema();

        try (Connection c = ds.getConnection()) {
            c.prepareStatement("DELETE FROM flying_records").executeUpdate();
            c.prepareStatement("DELETE FROM aircraft").executeUpdate();
            c.prepareStatement("DELETE FROM bases").executeUpdate();
            c.prepareStatement("DELETE FROM aviators").executeUpdate();
        }

    }

    @Test
    public void findByBaseCode_returnsOnlyThatBaseAircraft() throws Exception {

        // Insert test data
        try (Connection c = ds.getConnection()) {

            // insert bases
            try (PreparedStatement ps = c
                    .prepareStatement("INSERT INTO bases(code, holding_capacity) VALUES (?, ?), (?, ?)")) {
                ps.setString(1, "B1");
                ps.setInt(2, 5);
                ps.setString(3, "B2");
                ps.setInt(4, 5);
                ps.executeUpdate();
            }

            // insert aircraft
            try (PreparedStatement ps = c.prepareStatement(
                    "INSERT INTO aircraft(aid,type,flight_hours,base_code) VALUES (?, ?, ?, ?), (?, ?, ?, ?)")) {
                ps.setString(1, "IAA1");
                ps.setString(2, "Fighter");
                ps.setLong(3, 10);
                ps.setString(4, "B1");

                ps.setString(5, "IAA2");
                ps.setString(6, "Transport");
                ps.setLong(7, 20);
                ps.setString(8, "B2");

                ps.executeUpdate();
            }
        }

        List<Aircraft> list = dao.findByBaseCode("B1");

        assertEquals(1, list.size());
        assertEquals("IAA1", list.get(0).getAid());
    }

    @Test
    public void assignToBase_updatesBaseCode() throws Exception {
        Fighter f = new Fighter("IAZ9", 2, 1000, true);
        dao.save(f);

        dao.assignToBase("IAZ9", "B1");

        Aircraft found = dao.findByAid("IAZ9");
        assertNotNull(found);
        assertEquals("B1", found.getBaseCode());
    }
}
