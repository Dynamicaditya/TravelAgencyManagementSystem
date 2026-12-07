import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

/**
 * BookingDAO
 * Purpose: all SQL related to the bookings table lives here (INSERT).
 */
public class BookingDAO {

    /**
     * INSERT a new booking. Returns the new booking_id.
     * travelDate must be in the form  yyyy-MM-dd  (example: 2026-12-25)
     */
    public int addBooking(int customerId, int packageId, String travelDate,
                          int numPersons, double totalPrice) throws SQLException {

        String sql = "INSERT INTO bookings (customer_id, package_id, travel_date, num_persons, total_price) "
                   + "VALUES (?, ?, ?, ?, ?)";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            ps.setInt(1, customerId);
            ps.setInt(2, packageId);
            ps.setDate(3, Date.valueOf(travelDate));  // convert text "2026-12-25" into a SQL date
            ps.setInt(4, numPersons);
            ps.setDouble(5, totalPrice);

            ps.executeUpdate();

            ResultSet keys = ps.getGeneratedKeys();
            if (keys.next()) {
                return keys.getInt(1);
            }
        }
        return -1;
    }
}
