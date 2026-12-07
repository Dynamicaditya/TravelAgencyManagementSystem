import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

/**
 * DBConnection
 * Purpose: gives us a connection to the MySQL database.
 * Every other class that needs the database calls DBConnection.getConnection().
 */
public class DBConnection {

    // The address of our database.
    // jdbc:mysql://  -> we are using the MySQL driver
    // localhost:3306 -> MySQL is running on this computer, on port 3306
    // travel_agency  -> the database name we created
    private static final String URL = "jdbc:mysql://localhost:3306/travel_agency";

    // CHANGE THESE TWO to match your own MySQL login
    private static final String USER = "root";
    private static final String PASSWORD = "root";

    public static Connection getConnection() throws SQLException {
        try {
            // Load the MySQL driver class (it lives inside the mysql-connector jar in the lib folder)
            Class.forName("com.mysql.cj.jdbc.Driver");
        } catch (ClassNotFoundException e) {
            throw new SQLException("MySQL driver not found. Put the mysql-connector jar file in the lib folder.");
        }

        // Open and return the connection
        return DriverManager.getConnection(URL, USER, PASSWORD);
    }
}
