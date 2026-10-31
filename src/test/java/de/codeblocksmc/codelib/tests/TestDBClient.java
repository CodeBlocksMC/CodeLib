package de.codeblocksmc.codelib.tests;

import de.codeblocksmc.codelib.databsae.DBClient;
import org.junit.Test;

import java.util.List;
import java.util.logging.Logger;

public class TestDBClient {
    @Test
    public void testBuildURL() {
        DBClient sqlServerClient = new DBClient(Logger.getAnonymousLogger(), "sqlserver", "localhost", 1433,
                "somedb", "test", "test", List.of("encrypt=false", "trustServerCertificate=true")) {
            @Override
            public void afterSuccessfulConnection() {}};
        DBClient mariaDBClient = new DBClient(Logger.getAnonymousLogger(), "Mariadb", "127.0.0.1", 3306,
                "somedb", "test", "test", List.of("encrypt=false", "autoReconnect=true")) {
            @Override
            public void afterSuccessfulConnection() {}};

        assert sqlServerClient.buildURL().equals("jdbc:sqlserver://localhost:1433;databaseName=somedb;");
        assert mariaDBClient.buildURL().equals("jdbc:mariadb://127.0.0.1:3306/somedb?");
    }

    @Test
    public void testBuildPropertiesString() {
        DBClient sqlServerClient = new DBClient(Logger.getAnonymousLogger(), "sqlserver", "localhost", 1433,
                "somedb", "test", "test", List.of("encrypt=false", "trustServerCertificate=true")) {
            @Override
            public void afterSuccessfulConnection() {}};
        DBClient mariaDBClient = new DBClient(Logger.getAnonymousLogger(), "Mariadb", "127.0.0.1", 3306,
                "somedb", "test", "test", List.of("encrypt=false", "autoReconnect=true")) {
            @Override
            public void afterSuccessfulConnection() {}};

        assert sqlServerClient.buildProperties().equals("encrypt=false;trustServerCertificate=true");
        assert mariaDBClient.buildProperties().equals("encrypt=false&autoReconnect=true");
    }
}
