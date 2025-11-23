package com.airforce.app;

import org.h2.jdbcx.JdbcDataSource;

import javax.sql.DataSource;

public class TestDataSourceProvider {
    String dbName = "testdb_" + System.nanoTime();

    public static DataSource createH2() {
        JdbcDataSource ds = new JdbcDataSource();
        ds.setURL("jdbc:h2:mem:testdb;MODE=MySQL;DB_CLOSE_DELAY=-1;DATABASE_TO_UPPER=false");
        ds.setUser("root");
        ds.setPassword("ST_Proj123!");
        return ds;
    }

    public static DataSource createFreshH2() {
        String dbName = "testdb_" + System.nanoTime();

        JdbcDataSource ds = new JdbcDataSource();
        ds.setURL("jdbc:h2:mem:" + dbName + ";MODE=MySQL;DB_CLOSE_DELAY=-1;DATABASE_TO_UPPER=false");
        ds.setUser("sa");
        ds.setPassword("sa");
        return ds;
    }
}
