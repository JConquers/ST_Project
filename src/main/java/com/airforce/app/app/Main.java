package com.airforce.app.app;

import com.airforce.app.dao.*;
import com.airforce.app.model.*;
import com.airforce.app.service.*;

import javax.sql.DataSource;
import java.util.List;

public class Main {
    public static void main(String[] args) throws Exception {

        System.out.println("Starting AirforceDB...");

        String url = "jdbc:mysql://localhost:3306/airforce?createDatabaseIfNotExist=true";

        DataSource ds = DataSourceProvider.create(url, "root", "ST_Proj123!");


        CliApp app = new CliApp(ds);
        InitScript.run(ds.getConnection());
        app.app();

    }
}
