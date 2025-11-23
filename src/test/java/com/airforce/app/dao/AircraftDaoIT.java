package com.airforce.app.dao;

import com.airforce.app.TestDataSourceProvider;
import com.airforce.app.model.*;
import org.junit.jupiter.api.*;

import javax.sql.DataSource;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
public class AircraftDaoIT {

    private static DataSource ds;
    private static AircraftDao dao;
    private static BaseDao baseDao;
    private static PersonnelDao personnelDao;

    @BeforeAll
    static void setup() throws Exception {
        ds = TestDataSourceProvider.createFreshH2();
        dao = new AircraftDao(ds);
        baseDao = new BaseDao(ds);
        personnelDao = new PersonnelDao(ds);

        try (Connection c = ds.getConnection()) {
            InitScript.run(c);

            // clean old data
            c.prepareStatement("DELETE FROM fighter_details").executeUpdate();
            c.prepareStatement("DELETE FROM transport_details").executeUpdate();
            c.prepareStatement("DELETE FROM chopper_details").executeUpdate();
            c.prepareStatement("DELETE FROM reconnaissance_details").executeUpdate();
            c.prepareStatement("DELETE FROM flying_records").executeUpdate();
            c.prepareStatement("DELETE FROM aircraft").executeUpdate();
            c.prepareStatement("DELETE FROM bases").executeUpdate();
            c.prepareStatement("DELETE FROM aviators").executeUpdate();
        }

        // Insert default commander to satisfy FK for bases
        personnelDao.saveAviator(new Aviator("CMD001", "Commander One"));
    }

    // -------------------------------------------------------------
    // 1. FIGHTER SAVE + LOAD
    // -------------------------------------------------------------
    @Test @Order(1)
    void testSaveAndFind_Fighter() throws Exception {
        // Base required -> aircraft base is null so no FK violation
        Fighter f = new Fighter("F100", 2, 500, true);
        dao.save(f);

        Aircraft loaded = dao.findByAid("F100");

        assertThat(loaded).isInstanceOf(Fighter.class);
        Fighter ff = (Fighter) loaded;

        assertThat(ff.getAid()).isEqualTo("F100");
        assertThat(ff.hasAfterburner()).isTrue();
    }

    // -------------------------------------------------------------
    // 2. TRANSPORT SAVE + LOAD
    // -------------------------------------------------------------
    @Test @Order(2)
    void testSaveAndFind_Transport() throws Exception {
        Transport t = new Transport("T200", 4, 900, 3000);
        dao.save(t);

        Aircraft loaded = dao.findByAid("T200");

        assertThat(loaded).isInstanceOf(Transport.class);
        assertThat(((Transport) loaded).getPayloadCapacityKg()).isEqualTo(3000);
    }

    // -------------------------------------------------------------
    // 3. UPSERT TEST
    // -------------------------------------------------------------
    @Test @Order(3)
    void testUpsertUpdatesSubtypeDetails() throws Exception {
        Fighter f = new Fighter("F300", 2, 600, true);
        dao.save(f);

        Fighter updated = new Fighter("F300", 2, 600, false);
        dao.save(updated);

        Fighter loaded = (Fighter) dao.findByAid("F300");

        assertThat(loaded.hasAfterburner()).isFalse();
    }

    // -------------------------------------------------------------
    // 4. ASSIGN TO BASE (requires base to exist)
    // -------------------------------------------------------------
    @Test @Order(4)
    void testAssignToBase() throws Exception {
        // create base
        Base b = new Base("B1", 10);
        b.setCommander("CMD001");
        baseDao.save(b);

        Transport t = new Transport("T999", 4, 800, 2000);
        dao.save(t);

        dao.assignToBase("T999", "B1");

        Aircraft loaded = dao.findByAid("T999");
        assertThat(loaded.getBaseCode()).isEqualTo("B1");
    }

    // -------------------------------------------------------------
    // 5. FIND BY BASE → requires base, then aircraft
    // -------------------------------------------------------------
    @Test @Order(5)
    void testFindByBaseCode_minimalObject() throws Exception {
        // Create base BX
        Base bx = new Base("BX", 10);
        bx.setCommander("CMD001");
        baseDao.save(bx);

        Fighter f = new Fighter("F111", 2, 500, true);
        f.setBaseCode("BX");
        dao.save(f);

        List<Aircraft> list = dao.findByBaseCode("BX");

        assertThat(list).hasSize(1);
        assertThat(list.get(0).getAid()).isEqualTo("F111");
        assertThat(list.get(0).getType()).isEqualTo("Fighter");
    }

    // -------------------------------------------------------------
    // 6. FULL FIND → requires base B555
    // -------------------------------------------------------------
    @Test @Order(6)
    void testFindFullByBaseCode_fullSubtypeReconstruction() throws Exception {
        // Create base B555
        Base b = new Base("B555", 10);
        b.setCommander("CMD001");
        baseDao.save(b);

        Transport t = new Transport("TX1", 2, 700, 5000);
        t.setBaseCode("B555");
        dao.save(t);

        List<Aircraft> list = dao.findFullByBaseCode("B555");

        assertThat(list).hasSize(1);

        Transport tt = (Transport) list.get(0);
        assertThat(tt.getPayloadCapacityKg()).isEqualTo(5000);
    }

    // -------------------------------------------------------------
    // 7. FIND BY AID - NOT FOUND
    // -------------------------------------------------------------
    @Test @Order(7)
    void testFindByAid_NotFound() throws Exception {
        Aircraft a = dao.findByAid("UNKNOWN_ABC");
        assertThat(a).isNull();
    }
}
