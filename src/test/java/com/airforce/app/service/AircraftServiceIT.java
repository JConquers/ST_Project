package com.airforce.app.service;

import com.airforce.app.TestDataSourceProvider;
import com.airforce.app.dao.AircraftDao;
import com.airforce.app.dao.BaseDao;
import com.airforce.app.dao.InitScript;
import com.airforce.app.model.*;
import org.junit.jupiter.api.*;

import javax.sql.DataSource;
import java.sql.Connection;

import static org.assertj.core.api.Assertions.*;

@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
public class AircraftServiceIT {

    private static DataSource ds;
    private static AircraftDao aircraftDao;
    private static BaseDao baseDao;
    private static AircraftService service;

    @BeforeAll
    static void setup() throws Exception {
        ds = TestDataSourceProvider.createFreshH2();
        aircraftDao = new AircraftDao(ds);
        baseDao = new BaseDao(ds);
        service = new AircraftService(aircraftDao);

        try (Connection c = ds.getConnection()) {
            InitScript.run(c);
        }
    }

    @Test
    @Order(1)
    void testRegisterAircraft_persistsAndLoads() throws Exception {
        Fighter f = new Fighter("X100", 2, 500, true);

        service.registerAircraft(f);

        Aircraft loaded = aircraftDao.findByAid("X100");

        assertThat(loaded).isNotNull();
        assertThat(loaded.getAid()).isEqualTo("X100");
        assertThat(((Fighter) loaded).hasAfterburner()).isTrue();
    }

    @Test
    @Order(2)
    void testListByBase_returnsCorrectList() throws Exception {
        // create base
        Base b = new Base("AB1", 5);
        baseDao.save(b);

        // aircrafts
        Fighter f1 = new Fighter("AX1", 2, 500, true);
        Transport t1 = new Transport("TX1", 4, 900, 3000);

        aircraftDao.save(f1);
        aircraftDao.save(t1);

        // assign only one to base
        aircraftDao.assignToBase("AX1", "AB1");

        var list = service.listByBase("AB1");

        assertThat(list).hasSize(1);
        assertThat(list.get(0).getAid()).isEqualTo("AX1");
    }

    @Test
    @Order(3)
    void testAircraftNeedingOverhaul_listFilteringLogic() throws Exception {
        Fighter f = new Fighter("OH1", 2, 5, true);

        f.addFlightHours(10); // exceeds maxTimeBetweenOverhaulHours (5)

        f.setBaseCode("OB1");

        // base must exist
        Base b = new Base("OB1", 3);
        baseDao.save(b);

        aircraftDao.save(f);

        var needing = service.listAircraftNeedingOverhaulAtBase("OB1");

        assertThat(needing).extracting(Aircraft::getAid).contains("OH1");
    }

    @Test
    @Order(4)
    void testPerformOverhaul_updatesFieldsCorrectly() throws Exception {
        Transport t = new Transport("OV1", 2, 20, 2000);

        t.addFlightHours(30);
        aircraftDao.save(t);

        long before = t.getNumberOfOverhaulsDone();

        service.performOverhaul("OV1");

        Aircraft loaded = aircraftDao.findByAid("OV1");

        assertThat(loaded.getFlightHours()).isZero();
        assertThat(loaded.getNumberOfOverhaulsDone()).isEqualTo(before + 1);
    }

    @Test
    @Order(5)
    void testPerformOverhaul_resetsHoursAndIncrementsCount() throws Exception {
        Transport t = new Transport("OV2", 2, 50, 3000);
        t.addFlightHours(60); // above threshold -> overhaul needed

        aircraftDao.save(t);

        // Before overhaul
        Aircraft before = aircraftDao.findByAid("OV2");
        assertThat(before.needsOverhaul()).isTrue();

        int prevCount = before.getNumberOfOverhaulsDone();

        // perform overhaul through service
        service.performOverhaul("OV2");

        Aircraft after = aircraftDao.findByAid("OV2");

        // flight hours must reset
        assertThat(after.getFlightHours()).isEqualTo(0);

        // overhaul count must increase
        assertThat(after.getNumberOfOverhaulsDone())
                .isEqualTo(prevCount + 1);

        // no longer needs overhaul immediately after reset
        assertThat(after.needsOverhaul()).isFalse();
    }

    @Test
    @Order(6)
    void testFindByAid_notFound_returnsNull() throws Exception {
        Aircraft a = service.findByAid("DOES_NOT_EXIST_XXX");
        assertThat(a).isNull();
    }
}
