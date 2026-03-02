import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class DBConnection {

    // Oracle 23c FREE uses service name "FREE", not "xe"
    // URL format: jdbc:oracle:thin:@//host:port/service_name
    private static final String URL      = "jdbc:oracle:thin:@localhost:1521:FREE";
    private static final String USER     = "system";
    private static final String PASSWORD = "sharvin123";

    /**
     * Returns a live Connection, or throws a RuntimeException describing
     * exactly why the connection failed (driver missing, wrong credentials, etc.)
     */
    public static Connection getConnection() {
        try {
            try {
                Class.forName("oracle.jdbc.driver.OracleDriver");
            } catch (ClassNotFoundException cnf) {
                throw new RuntimeException(
                    "Oracle JDBC driver not found on classpath.\n"
                  + "Make sure ojdbc8.jar is added to the project libraries.\n"
                  + "(" + cnf.getMessage() + ")", cnf);
            }

            Connection con = DriverManager.getConnection(URL, USER, PASSWORD);
            if (con == null) {
                throw new RuntimeException("DriverManager returned null — check Oracle is running.");
            }
            return con;

        } catch (SQLException se) {
            throw new RuntimeException(
                "Cannot connect to Oracle database.\n"
              + "URL : " + URL + "\n"
              + "Error: " + se.getMessage()
              + " (SQL State: " + se.getSQLState() + ", Code: " + se.getErrorCode() + ")", se);
        }
    }
}
