import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/**
 * PackageDAO
 * Purpose: all SQL related to the packages table lives here (only SELECT).
 */
public class PackageDAO {

    /**
     * SELECT all packages and return them as a list.
     */
    public List<TravelPackage> getAllPackages() throws SQLException {

        List<TravelPackage> list = new ArrayList<>();
        String sql = "SELECT * FROM packages";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            // rs.next() moves to the next row. It returns false when rows are finished.
            while (rs.next()) {
                TravelPackage p = new TravelPackage(
                        rs.getInt("package_id"),
                        rs.getString("package_name"),
                        rs.getString("destination"),
                        rs.getInt("duration_days"),
                        rs.getDouble("price"),
                        rs.getString("description"));
                list.add(p);
            }
        }
        return list;
    }

    /**
     * SELECT one package by its id. Returns null if it does not exist.
     */
    public TravelPackage getPackageById(int packageId) throws SQLException {

        String sql = "SELECT * FROM packages WHERE package_id = ?";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, packageId);
            ResultSet rs = ps.executeQuery();

            if (rs.next()) {
                return new TravelPackage(
                        rs.getInt("package_id"),
                        rs.getString("package_name"),
                        rs.getString("destination"),
                        rs.getInt("duration_days"),
                        rs.getDouble("price"),
                        rs.getString("description"));
            }
        }
        return null;
    }
}
