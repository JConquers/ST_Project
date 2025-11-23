package com.airforce.app.app;

import java.util.Scanner;

import javax.sql.DataSource;

import com.airforce.app.dao.AircraftDao;
import com.airforce.app.dao.BaseDao;
import com.airforce.app.dao.FlyingRecordDao;
import com.airforce.app.dao.PersonnelDao;
import com.airforce.app.model.Aircraft;
import com.airforce.app.model.Aviator;
import com.airforce.app.model.Base;
import com.airforce.app.model.Chopper;
import com.airforce.app.model.Fighter;
import com.airforce.app.model.Reconnaissance;
import com.airforce.app.model.Transport;
import com.airforce.app.service.AircraftService;
import com.airforce.app.service.BaseService;
import com.airforce.app.service.DeploymentService;
import com.airforce.app.service.PersonnelService;

public class CliApp {

    private AircraftService aircraftService;
    private BaseService baseService;
    private DeploymentService deploymentService;
    private PersonnelService personnelService;
    AircraftDao aircraftDao;
    BaseDao baseDao;
    PersonnelDao personnelDao;
    FlyingRecordDao flyingRecordDao;

    public CliApp(DataSource ds) {
        this.aircraftDao = new AircraftDao(ds);
        this.baseDao = new BaseDao(ds);
        this.personnelDao = new PersonnelDao(ds);
        this.flyingRecordDao = new FlyingRecordDao(ds);
        // initializing services
        aircraftService = new AircraftService(aircraftDao);
        baseService = new BaseService(ds, baseDao, aircraftDao);
        deploymentService = new DeploymentService(aircraftDao, flyingRecordDao);
        personnelService = new PersonnelService(personnelDao);
    }

    private final Scanner sc = new Scanner(System.in);

    public void displayMenu() {
        System.out.println("\n=========== AIR FORCE COMMAND MENU ===========");
        System.out.println("1. Register Aircraft");
        System.out.println("2. Register Base");
        System.out.println("3. Register Aviator");
        System.out.println("4. Record Sortie (Flying Hours)");
        System.out.println("5. List Aircraft Needing Overhaul at a Base");
        System.out.println("6. Perform Overhaul");
        System.out.println("7. Deploy Aircraft to Base");
        System.out.println("0. Exit");
        System.out.println("==============================================");
    }

    public void app() {
        int choice = -1;

        while (choice != 0) {
            displayMenu();
            System.out.print("Enter choice: ");

            // safely read choice
            while (!sc.hasNextInt()) {
                System.out.print("Enter a valid number: ");
                sc.next();
            }
            choice = sc.nextInt();

            try {
                switch (choice) {
                    case 1 -> registerAircraft();
                    case 2 -> registerBase();
                    case 3 -> registerAviator();
                    case 4 -> recordSortie();
                    case 5 -> listNeedingOverhaul();
                    case 6 -> performOverhaul();
                    case 7 -> deployAircraft();
                    case 0 -> System.out.println("Exiting...");
                    default -> System.out.println("Invalid option. Try again.");
                }
            } catch (Exception e) {
                System.out.println("Error: " + e.getMessage());
            }
        }
    }

    // -------------------------------------------------------
    // (logic here)
    // -------------------------------------------------------

    private void registerAircraft() {
        System.out.println("=== Register Aircraft ===");

        System.out.print("Enter Aircraft ID (AID): ");
        String aid = sc.next();

        System.out.println("Select Aircraft Type:");
        System.out.println("1. Fighter");
        System.out.println("2. Transport");
        System.out.println("3. Chopper");
        System.out.println("4. Reconnaissance");
        System.out.print("Choice: ");
        int choice = sc.nextInt();

        Aircraft a = null;

        try {
            switch (choice) {

                case 1 -> {
                    System.out.print("Has afterburner? (true/false): ");
                    boolean ab = sc.nextBoolean();
                    System.out.print("Max time between overhaul (hours): ");
                    long max = sc.nextLong();
                    System.out.println("Home base code?");
                    String base_code = sc.next();
                    a = new Fighter(aid, 2, max, ab);
                    a.setBaseCode(base_code);
                }

                case 2 -> {
                    System.out.print("Payload capacity (kg): ");
                    int payload = sc.nextInt();
                    System.out.print("Max time between overhaul (hours): ");
                    long max = sc.nextLong();
                    System.out.println("Home base code?");
                    String base_code = sc.next();
                    a = new Transport(aid, 2, max, payload);
                    a.setBaseCode(base_code);
                }

                case 3 -> {
                    System.out.print("Has rotor escape system? (true/false): ");
                    boolean rotor = sc.nextBoolean();
                    System.out.print("Max time between overhaul (hours): ");
                    long max = sc.nextLong();
                    System.out.println("Home base code?");
                    String base_code = sc.next();
                    a = new Chopper(aid, 1, max, rotor);
                    a.setBaseCode(base_code);
                }

                case 4 -> {
                    System.out.print("Has stealth? (true/false): ");
                    boolean stealth = sc.nextBoolean();
                    System.out.print("Max time between overhaul (hours): ");
                    long max = sc.nextLong();
                    System.out.println("Home base code?");
                    String base_code = sc.next();
                    a = new Reconnaissance(aid, 2, max, stealth);
                    a.setBaseCode(base_code);
                }

                default -> {
                    System.out.println("Invalid aircraft type.");
                    return;
                }
            }

            aircraftService.registerAircraft(a);
            System.out.println("Aircraft registered successfully!");

        } catch (Exception e) {
            System.out.println("Error: " + e.getMessage());
        }
    }

    private void registerBase() {
        System.out.println("=== Register Base ===");

        System.out.print("Enter base code: ");
        String code = sc.next();

        System.out.print("Enter holding capacity: ");
        int capacity = sc.nextInt();

        System.out.print("Enter commander service number: ");
        String commander = sc.next();

        try {
            Base b = new Base(code, capacity);
            b.setCommander(commander);

            baseService.registerBase(b);

            System.out.println("Base registered successfully!");

        } catch (Exception e) {
            System.out.println("Error: " + e.getMessage());
        }
    }

    private void registerAviator() {
        System.out.println("=== Register Aviator ===");

        System.out.print("Enter Service Number: ");
        String sn = sc.next();

        System.out.print("Enter Name: ");
        String name = sc.next();

        try {
            Aviator a = new Aviator(sn, name);

            personnelService.registerPersonel(a);

            System.out.println("Aviator registered successfully!");

        } catch (Exception e) {
            System.out.println("Error: " + e.getMessage());
        }
    }

    private void recordSortie() {
        System.out.println("=== Record Sortie ===");

        System.out.print("Enter Aviator Service Number: ");
        String aviatorSn = sc.next();

        System.out.print("Enter Aircraft ID (AID): ");
        String aid = sc.next();

        System.out.print("Enter Hours Flown: ");
        long hours = sc.nextLong();

        try {
            deploymentService.recordSortie(aviatorSn, aid, hours);
            System.out.println("Sortie recorded successfully!");
        } catch (Exception e) {
            System.out.println("Error: " + e.getMessage());
        }
    }

    private void listNeedingOverhaul() {
        System.out.print("Enter base code: ");
        String base = sc.next();

        try {
            var list = aircraftService.listAircraftNeedingOverhaulAtBase(base);

            if (list.isEmpty()) {
                System.out.println("No aircraft at this base need overhaul.");
                return;
            }

            System.out.println("Aircraft needing overhaul at base " + base + ":");
            list.forEach(a -> System.out.println(" - " + a.getAid() + " (" + a.getType() + ")"));
        } catch (Exception e) {
            System.out.println("Error: " + e.getMessage());
        }
    }

    private void performOverhaul() {
        System.out.print("Enter Aircraft ID (AID): ");
        String aid = sc.next();

        try {
            aircraftService.performOverhaul(aid);
            System.out.println("Overhaul completed for " + aid);
        } catch (Exception e) {
            System.out.println("Error: " + e.getMessage());
        }
    }

    private void deployAircraft() {
        System.out.print("Enter Aircraft ID (AID): ");
        String aid = sc.next();

        System.out.print("Enter Base Code: ");
        String base = sc.next();

        try {
            baseService.deployAircraftToBase(aid, base);
            System.out.println("Aircraft " + aid + " deployed to base " + base);
        } catch (Exception e) {
            System.out.println("Error: " + e.getMessage());
        }
    }
}
