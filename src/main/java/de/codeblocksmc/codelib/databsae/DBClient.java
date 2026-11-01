package de.codeblocksmc.codelib.databsae;

import org.bukkit.configuration.file.FileConfiguration;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.List;
import java.util.logging.Logger;


/**
 * Template class for creating database connections.
 * This class provides methods for connecting to a database and checking the connection status.
 * It works in conjunction with {@link Logger} for logging any issues or errors during the connection process.
 * This is commonly used in Bukkit and Paper plugins for logging database-related activities.
 *
 * @author Julian Weinelt
 * @version 2.0
 */
public abstract class DBClient {

    // The connection object to the database
    public Connection conn;

    // Logger for logging messages related to the connection
    public final Logger log;

    // database connection details
    public final String host;
    public final int port;
    public final String database;
    public final String user;
    public final String password;
    private final String type;
    private final List<String> properties;

    /**
     * Constructor for initializing the MySQL connection template.
     *
     * @param log {@link Logger} of the plugin, typically used to log connection issues.
     * @param host Hostname of the MySQL server (e.g., "localhost").
     * @param port Port of the MySQL server. Default is 3306.
     * @param database Name of the MySQL database to connect to.
     * @param user Username to authenticate with the MySQL server.
     * @param password Password for the given username.
     */
    public DBClient(Logger log, String type, String host, int port, String database, String user, String password,
                    List<String> properties) {
        this.log = log;
        this.host = host;
        this.port = port;
        this.database = database;
        this.user = user;
        this.password = password;
        this.type = type.toLowerCase();
        this.properties = properties;
    }


    /**
     * Create a new database client instance from a configuration file.
     * @param log The logger to use for logging messages.
     * @param config The configuration file to read database connection details from.
     * @param hostPath The path to the host name in the configuration file.
     * @param portPath The path to the port number in the configuration file.
     * @param databasePath The path to the database name in the configuration file.
     * @param userPath The path to the username in the configuration file.
     * @param passwordPath The path to the password in the configuration file.
     * @param typePath The path to the database type in the configuration file.
     * @param propertiesPath The path to the database properties in the configuration file.
     */
    public DBClient(Logger log, FileConfiguration config, String hostPath, String portPath, String databasePath, String userPath,
                          String passwordPath, String typePath, String propertiesPath) {
        String host = config.getString(hostPath);
        int port = config.getInt(portPath);
        String database = config.getString(databasePath);
        String user = config.getString(userPath);
        String password = config.getString(passwordPath);
        String type = config.getString(typePath);
        List<String> properties = config.getStringList(propertiesPath);
        if (host == null || user == null || password == null || type == null) {
            throw new IllegalArgumentException("Missing required configuration values");
        }
        if (properties.isEmpty()) {
            log.warning("No properties provided in the configuration. This may lead to errors in database connections.");
        }

        this.type = type;
        this.host = host;
        this.port = port;
        this.database = database;
        this.user = user;
        this.password = password;
        this.properties = properties;
        this.log = log;
    }

    /**
     * Establishes a connection to the database server and creates a {@link Connection} object.
     * This method attempts to connect to the database
     * and logs any exceptions if the connection fails.
     */
    public void connect() {
        final String URL = buildURL() + buildProperties();
        try {
            // Establish a connection using the provided connection details
            conn = DriverManager.getConnection(URL, user, password);

            afterSuccessfulConnection();
        } catch (Exception ex) {
            // Log any exception that occurs during the connection process
            log.warning("Database connection failed: " + ex.getMessage());
        }
    }

    /**
     * Checks the current database connection to verify if it is still open and valid.
     * If the connection is closed or null, this method will attempt to reconnect using {@link DBClient#connect()}.
     */
    public void checkConnection() {
        try {
            if (conn == null || conn.isClosed()) {
                // Attempt to reconnect if the connection is null or closed
                connect();
            }
        } catch (SQLException e) {
            // Log any exceptions encountered while checking the connection status
            log.warning("Database connection check failed: " + e.getMessage());
        }
    }


    /**
     * Disconnects from the database if the connection is open.
     */
    public void disconnect() {
        try {
            conn.close();
        } catch (SQLException e) {
            log.severe(e.getMessage());
        }
    }

    /**
     * Executed after the connection in {@link DBClient#connect()} was successful.
     * @implNote This method is intended to be overridden by subclasses to perform any necessary actions after a successful connection,
     * e.g., initializing database tables or setting up initial data.
     */
    public abstract void afterSuccessfulConnection();


    /**
     * Builds the URL for the database connection based on the type.
     * @return The URL string for the database connection.
     */
    public String buildURL() {
        if (type.equals("sqlserver")) return "jdbc:%s://%s:%s;databaseName=%s;".formatted(type, host, port, database);
        return "jdbc:%s://%s:%s/%s?".formatted(type, host, port, database);
    }

    /**
     * Builds the properties string for the database connection based on the type.
     * @return The properties string for the database connection.
     */
    public String buildProperties() {
        StringBuilder sb = new StringBuilder();
        if (type.equals("sqlserver")) sb.append(String.join(";", properties));
        else sb.append(String.join("&", properties));
        return sb.toString();
    }
}
