package com.airforce.app.dao;

public class InitScript {
    public static final String SQL = """
            CREATE TABLE IF NOT EXISTS bases (
            code VARCHAR(50) PRIMARY KEY,
            holding_capacity INT NOT NULL,
            commander_sn VARCHAR(50)
            );


            CREATE TABLE IF NOT EXISTS aircraft (
            id INT AUTO_INCREMENT PRIMARY KEY,
            aid VARCHAR(50) UNIQUE NOT NULL,
            type VARCHAR(50) NOT NULL,
            flight_hours BIGINT NOT NULL,
            base_code VARCHAR(50),
            FOREIGN KEY (base_code) REFERENCES bases(code) ON DELETE SET NULL
            );


            CREATE TABLE IF NOT EXISTS aviators (
            id INT AUTO_INCREMENT PRIMARY KEY,
            service_number VARCHAR(50) UNIQUE NOT NULL,
            name VARCHAR(255) NOT NULL
            );


            CREATE TABLE IF NOT EXISTS flying_records (
            id INT AUTO_INCREMENT PRIMARY KEY,
            aviator_sn VARCHAR(50) NOT NULL,
            aid VARCHAR(50) NOT NULL,
            hours BIGINT NOT NULL
            );
            """;
}