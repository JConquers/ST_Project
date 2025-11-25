# AirforceDB - A CLI based management system for Air Forces


This repository is a consistent, runnable starter project for the AirforceDB
assignment and is designed for mutation testing with PIT.


Features:
- Full model hierarchy: Aircraft subtypes, Personnel (Aviator, Commander)
- DAO layer with SQL schema and explicit JDBC code
- Service layer with transactional flows
- Utilities for validation and time calculations
- Tests: unit tests (model-level) and integration tests (Testcontainers + MySQL)
- POM configured for PIT mutation testing


Included mutation operator targets:
- Unit-level: ARITHMETIC, INVERT_NEGS, RELATIONAL
- Integration-level: SQL WHERE removal, METHOD_CALL_REMOVAL (skipping DAO persistence), TRANSACTION removal


Requirements:
- Java 17+
- Maven 3.6+
- This project uses local MySQL server, its not configured for containerized MySQL server 


How to run CLI locally?
1. mvn clean compile
2. mvn exec:java -Dexec.mainClass="com.airforce.app.app.Main"

How to run tests:
1. Build & run unit/integration tests:
mvn clean test


2. Run PIT mutation testing:
mvn org.pitest:pitest-maven:mutationCoverage

(or)

mvn -q pitest:mutationCoverage

3. To delete build files: mvn clean

Reports will appear under `target/pit-reports`.                                                                                                                     