# AirforceDB - A CLI based management system for Air Forces


A low scake CLI based management system for an airforce. This repoistory includes both the code to run the CLI and tests. Here we employ mutaion testing at unit and integration level. 


Features:
- Full model hierarchy: Aircraft subtypes, Personnel (Aviator, Commander)
- DAO layer with SQL schema and JDBC code
- Service layer with transactional flows
- Tests: unit tests (model-level) and integration tests (DAO and Service layers)
- POM configured for PIT mutation testing

App(cli based usage) <--> Service <--> Dao (data access object) <--> MySQL


Mutation operator used:
- Unit-level: MATH, INCREMENTS, NEGATE_CONDITIONALS
- Integration-level: VOID_METHOD_CALLS, PRIMITIVE_RETURNS, REMOVE_CONDITIONALS_EQUAL_IF, NULL_RETURNS, FALSE_RETURNS, EMPTY_RETURNS, TRUE_RETURNS



Requirements:
- Java 17 (<21)
- Maven 3.6+
- This project uses local MySQL server(not configured for containerized MySQL server) 


## After cloning this repository,

In the root directory of this repo run the following:

### How to run CLI locally?

1. `mvn clean compile`

2. `mvn exec:java -Dexec.mainClass="com.airforce.app.app.Main"`

### How to run tests:

1. Build & run unit/integration tests:

`mvn clean test`

2. Run PIT mutation testing:

`mvn org.pitest:pitest-maven:mutationCoverage`

(or)

`mvn  pitest:mutationCoverage`

### To delete build files: 

`mvn clean`

Reports will appear under `target/pit-reports/index.html`.                                                                                                                     