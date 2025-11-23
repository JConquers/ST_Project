package com.airforce.app.service;

import com.airforce.app.TestDataSourceProvider;
import com.airforce.app.dao.*;
import com.airforce.app.model.*;
import org.junit.jupiter.api.*;

import javax.sql.DataSource;
import java.sql.Connection;

import static org.assertj.core.api.Assertions.*;

@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
public class BaseServiceIT {

    private static DataSource ds;
    private static AircraftDao aircraftDao;
    private static BaseDao baseDao;
    private static PersonnelDao personnelDao;
    private static BaseService baseService;

    @BeforeAll
    static void setUp() throws Exception {
        ds = TestDataSourceProvider.createFreshH2();
        aircraftDao = new AircraftDao(ds);
        baseDao = new BaseDao(ds);
        personnelDao = new PersonnelDao(ds);
        baseService = new BaseService(ds, baseDao, aircraftDao);

        // create DB schema
        try (Connection c = ds.getConnection()) {
            InitScript.run(c);
            // clean tables
            c.prepareStatement("DELETE FROM fighter_details").executeUpdate();
            c.prepareStatement("DELETE FROM transport_details").executeUpdate();
            c.prepareStatement("DELETE FROM chopper_details").executeUpdate();
            c.prepareStatement("DELETE FROM reconnaissance_details").executeUpdate();
            c.prepareStatement("DELETE FROM flying_records").executeUpdate();
            c.prepareStatement("DELETE FROM aircraft").executeUpdate();
            c.prepareStatement("DELETE FROM bases").executeUpdate();
            c.prepareStatement("DELETE FROM aviators").executeUpdate();
        }

        // insert commander aviator so FK commander_sn works
        personnelDao.saveAviator(new Aviator("C123", "Commander Test"));
        personnelDao.saveAviator(new Aviator("CMD001", "Commander One"));
    }

    // ----------------------------------------------------------------------
    @Test @Order(1)
    void testRegisterBase() throws Exception {
        Base b = new Base("B1", 2);
        b.setCommander("C123");

        baseDao.save(b);

        Base loaded = baseDao.findByCode("B1");

        assertThat(loaded).isNotNull();
        assertThat(loaded.getCode()).isEqualTo("B1");
        assertThat(loaded.getHoldingCapacity()).isEqualTo(2);
        assertThat(loaded.getCommanderServiceNumber()).isEqualTo("C123");
    }

    // ----------------------------------------------------------------------
    @Test @Order(2)
    void testDeployAircraft_successfulTransaction() throws Exception {

        // create base (must exist first)
        Base b = new Base("BX", 3);
        b.setCommander("CMD001");
        baseDao.save(b);

        // create plane
        Fighter f = new Fighter("AX10", 2, 500, true);
        aircraftDao.save(f);

        // run transaction logic
        baseService.deployAircraftToBase("AX10", "BX");

        Base baseLoaded = baseDao.findByCode("BX");
        Aircraft aircraftLoaded = aircraftDao.findByAid("AX10");

        assertThat(baseLoaded.getHoldings()).contains("AX10");
        assertThat(aircraftLoaded.getBaseCode()).isEqualTo("BX");
    }

    // ----------------------------------------------------------------------
    @Test @Order(3)
    void testDeployAircraft_baseDoesNotExist_rollback() throws Exception {
        // create aircraft
        Fighter f = new Fighter("AX20", 2, 400, true);
        aircraftDao.save(f);

        // deploying to NON-EXISTING base → should fail
        assertThatThrownBy(() -> baseService.deployAircraftToBase("AX20", "NO_BASE"))
                .isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("Base not found");

        // Ensure rollback → aircraft baseCode unchanged (still null)
        Aircraft loaded = aircraftDao.findByAid("AX20");
        assertThat(loaded.getBaseCode()).isNull();
    }

    // ----------------------------------------------------------------------
    @Test @Order(4)
    void testDeployAircraft_baseFull_rollback() throws Exception {
        // Base with capacity 1
        Base b = new Base("BFull", 1);
        b.setCommander("CMD001");
        baseDao.save(b);

        // two fighters
        Fighter f1 = new Fighter("F1", 2, 200, true);
        Fighter f2 = new Fighter("F2", 2, 200, true);
        aircraftDao.save(f1);
        aircraftDao.save(f2);

        // first assign is OK
        baseService.deployAircraftToBase("F1", "BFull");

        // second must FAIL (capacity = 1)
        assertThatThrownBy(() -> baseService.deployAircraftToBase("F2", "BFull"))
                .isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("Base is full");

        // rollback check: F2 not assigned
        assertThat(aircraftDao.findByAid("F2").getBaseCode()).isNull();

        // base has ONLY F1
        assertThat(baseDao.findByCode("BFull").getHoldings()).containsExactly("F1");
    }

    // ----------------------------------------------------------------------
    @Test @Order(5)
    void testRegisterBase_commanderField() throws Exception {
        Base b = new Base("COM1", 5);
        b.setCommander("C123");  // must exist in aviators
        baseDao.save(b);

        Base loaded = baseDao.findByCode("COM1");

        assertThat(loaded.getCommanderServiceNumber()).isEqualTo("C123");
    }

    // ----------------------------------------------------------------------
    @Test @Order(6)
    void testFindByCode_loadsHoldingsList() throws Exception {
        // create base
        Base b = new Base("B777", 3);
        b.setCommander("CMD001");
        baseDao.save(b);

        // create one aircraft
        Fighter f = new Fighter("GG1", 2, 500, true);
        aircraftDao.save(f);

        // deploy
        baseService.deployAircraftToBase("GG1", "B777");

        Base loaded = baseDao.findByCode("B777");

        assertThat(loaded.getHoldings()).contains("GG1");
    }
}
