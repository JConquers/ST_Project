package com.airforce.app.dao;

import java.sql.Connection;
import java.sql.Statement;

public class InitScript {
    public static final String SQL = """

            CREATE TABLE IF NOT EXISTS aviators (
            id INT AUTO_INCREMENT PRIMARY KEY,
            service_number VARCHAR(50) UNIQUE NOT NULL,
            name VARCHAR(255) NOT NULL
            );

            CREATE TABLE IF NOT EXISTS bases (
            code VARCHAR(50) PRIMARY KEY,
            holding_capacity INT NOT NULL,
            commander_sn VARCHAR(50),
            FOREIGN KEY (commander_sn) REFERENCES aviators(service_number) ON DELETE SET NULL
            );


            CREATE TABLE IF NOT EXISTS aircraft (
            id INT AUTO_INCREMENT PRIMARY KEY,
            aid VARCHAR(50) UNIQUE NOT NULL,
            type VARCHAR(50) NOT NULL,
            max_time_between_overhaul BIGINT NOT NULL,
            flight_hours BIGINT NOT NULL,
            base_code VARCHAR(50),
            number_of_overhauls_done INT NOT NULL,
            FOREIGN KEY (base_code) REFERENCES bases(code) ON DELETE SET NULL
            );


            CREATE TABLE IF NOT EXISTS flying_records (
            id INT AUTO_INCREMENT PRIMARY KEY,
            aviator_sn VARCHAR(50) NOT NULL,
            aid VARCHAR(50) NOT NULL,
            hours BIGINT NOT NULL
            );


            CREATE TABLE IF NOT EXISTS fighter_details (
                aid VARCHAR(50) PRIMARY KEY,
                has_afterburner BOOLEAN NOT NULL,
                FOREIGN KEY (aid) REFERENCES aircraft(aid) ON DELETE CASCADE
            );

            CREATE TABLE IF NOT EXISTS transport_details (
                aid VARCHAR(50) PRIMARY KEY,
                payload_capacity_kg INT NOT NULL,
                FOREIGN KEY (aid) REFERENCES aircraft(aid) ON DELETE CASCADE
            );

            CREATE TABLE IF NOT EXISTS chopper_details (
                aid VARCHAR(50) PRIMARY KEY,
                has_rotor_escape_system BOOLEAN NOT NULL,
                FOREIGN KEY (aid) REFERENCES aircraft(aid) ON DELETE CASCADE
            );

            CREATE TABLE IF NOT EXISTS reconnaissance_details (
                aid VARCHAR(50) PRIMARY KEY,
                has_stealth BOOLEAN NOT NULL,
                FOREIGN KEY (aid) REFERENCES aircraft(aid) ON DELETE CASCADE
            );

            """;

    public static void run(Connection conn) throws Exception {
        try (Statement st = conn.createStatement()) {
            for (String stmt : SQL.split(";")) {
                String s = stmt.trim();
                if (!s.isEmpty()) {
                    st.execute(s);
                }
            }
        }
    }

}