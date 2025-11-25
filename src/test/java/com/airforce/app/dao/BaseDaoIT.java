package com.airforce.app.dao;

import com.airforce.app.TestDataSourceProvider;
import com.airforce.app.model.*;
import org.junit.jupiter.api.*;

import javax.sql.DataSource;
import java.sql.Connection;

import static org.assertj.core.api.Assertions.*;

@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
public class BaseDaoIT {

    private static DataSource ds;
    private static BaseDao baseDao;
    private static AircraftDao aircraftDao;

    @BeforeAll
    static void setUp() throws Exception {
        ds = TestDataSourceProvider.createFreshH2();
        baseDao = new BaseDao(ds);
        aircraftDao = new AircraftDao(ds);

        try (Connection c = ds.getConnection()) {
            InitScript.run(c);

            // Clean tables
            c.prepareStatement("DELETE FROM fighter_details").executeUpdate();
            c.prepareStatement("DELETE FROM transport_details").executeUpdate();
            c.prepareStatement("DELETE FROM chopper_details").executeUpdate();
            c.prepareStatement("DELETE FROM reconnaissance_details").executeUpdate();
            c.prepareStatement("DELETE FROM aircraft").executeUpdate();
            c.prepareStatement("DELETE FROM bases").executeUpdate();
            c.prepareStatement("DELETE FROM aviators").executeUpdate();
        }

        // Insert one aviator to allow commander field
        try (Connection c = ds.getConnection()) {
            c.prepareStatement(
                "INSERT INTO aviators(service_number, name) VALUES('C001','Commander One')"
            ).executeUpdate();
        }
    }

    @Test @Order(1)
    void testSaveAndFind() throws Exception {
        Base b = new Base("B1", 5);
        b.setCommander("C001");

        baseDao.save(b);

        Base loaded = baseDao.findByCode("B1");

        assertThat(loaded).isNotNull();
        assertThat(loaded.getCode()).isEqualTo("B1");
        assertThat(loaded.getHoldingCapacity()).isEqualTo(5);
        assertThat(loaded.getCommanderServiceNumber()).isEqualTo("C001");
    }

    @Test @Order(2)
    void testFindByCode_returnsHoldingsList() throws Exception {
        // Create base
        Base b = new Base("B2", 3);
        baseDao.save(b);

        // Create aircraft assigned to B2
        Fighter f = new Fighter("AX1", 2, 200, true);
        f.setBaseCode("B2");
        aircraftDao.save(f);

        Base loaded = baseDao.findByCode("B2");

        assertThat(loaded.getHoldings()).containsExactly("AX1");
    }

    @Test @Order(3)
    void testFindByCode_baseNotFound_returnsNull() throws Exception {
        Base loaded = baseDao.findByCode("NOT_EXIST");
        assertThat(loaded).isNull();
    }

    @Test @Order(4)
    void testDeleteByCode() throws Exception {
        Base b = new Base("DEL1", 2);
        baseDao.save(b);

        assertThat(baseDao.findByCode("DEL1")).isNotNull();

        baseDao.deleteByCode("DEL1");

        assertThat(baseDao.findByCode("DEL1")).isNull();
    }

    @Test @Order(5)
    void testDeleteBase_doesNotBreakAircraft_fkWhenNoAircraft() throws Exception {
        Base b = new Base("EMPTY1", 2);
        baseDao.save(b);

        // deleting base with no aircraft should succeed
        baseDao.deleteByCode("EMPTY1");

        assertThat(baseDao.findByCode("EMPTY1")).isNull();
    }

    @Test @Order(6)
    void testDeleteBase_setsAircraftBaseNull_dueToOnDeleteSetNull() throws Exception {
        Base b = new Base("BX55", 10);
        baseDao.save(b);

        Fighter f = new Fighter("FX55", 2, 100, true);
        f.setBaseCode("BX55");
        aircraftDao.save(f);

        // delete base
        baseDao.deleteByCode("BX55");

        Aircraft loaded = aircraftDao.findByAid("FX55");
        assertThat(loaded.getBaseCode()).isNull();
    }
}
