import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

/**
 * CustomerDAO  (DAO = Data Access Object)
 * Purpose: all SQL related to the customers table lives here.
 */
public class CustomerDAO {

    /**
     * INSERT a new customer into the database.
     * Returns the new customer_id that MySQL created.
     */
    public int addCustomer(Customer customer) throws SQLException {

        // The ? marks are empty slots. We fill them below. This is safe against SQL injection.
        String sql = "INSERT INTO customers (name, email, phone, city) VALUES (?, ?, ?, ?)";

        // try(...) closes the connection automatically when we are done
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            ps.setString(1, customer.getName());   // 1st ? = name
            ps.setString(2, customer.getEmail());  // 2nd ? = email
            ps.setString(3, customer.getPhone());  // 3rd ? = phone
            ps.setString(4, customer.getCity());   // 4th ? = city

            ps.executeUpdate();                    // run the INSERT

            // Ask MySQL: "which customer_id did you just create?"
            ResultSet keys = ps.getGeneratedKeys();
            if (keys.next()) {
                return keys.getInt(1);
            }
        }
        return -1;
    }

    /**
     * SELECT to check whether a customer id exists.
     */
    public boolean customerExists(int customerId) throws SQLException {

        String sql = "SELECT customer_id FROM customers WHERE customer_id = ?";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, customerId);
            ResultSet rs = ps.executeQuery();   // run the SELECT
            return rs.next();                   // true if at least one row came back
        }
    }
}
