import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;
import java.io.IOException;
import java.sql.SQLException;
import java.util.List;

/**
 * PackagesHandler  -  FEATURE 1: View Travel Packages
 * Runs when the browser opens  http://localhost:8080/packages
 * It reads all packages from MySQL and shows them in an HTML table.
 */
public class PackagesHandler implements HttpHandler {

    private PackageDAO packageDAO = new PackageDAO();

    @Override
    public void handle(HttpExchange exchange) throws IOException {

        String content = "<h1>Travel Packages</h1>";

        try {
            // 1. Ask the DAO to get all packages from the database
            List<TravelPackage> packages = packageDAO.getAllPackages();

            if (packages.isEmpty()) {
                content += WebHelper.message("error", "No packages found. Did you run the SQL script?");
            } else {
                // 2. Build an HTML table, one row for each package
                content += "<table>\n"
                        + "<tr><th>ID</th><th>Package</th><th>Destination</th>"
                        + "<th>Days</th><th>Price per person</th><th>Details</th><th></th></tr>\n";

                for (TravelPackage p : packages) {
                    content += "<tr>"
                            + "<td>" + p.getPackageId() + "</td>"
                            + "<td>" + WebHelper.escape(p.getPackageName()) + "</td>"
                            + "<td>" + WebHelper.escape(p.getDestination()) + "</td>"
                            + "<td>" + p.getDurationDays() + "</td>"
                            + "<td>&#8377; " + String.format("%.2f", p.getPrice()) + "</td>"
                            + "<td>" + WebHelper.escape(p.getDescription()) + "</td>"
                            + "<td><a class=\"button small\" href=\"/book?package=" + p.getPackageId() + "\">Book Now</a></td>"
                            + "</tr>\n";
                }
                content += "</table>";
            }

        } catch (SQLException e) {
            // Something went wrong with the database: show a friendly message
            content += WebHelper.message("error", "Database error: " + WebHelper.escape(e.getMessage()));
        }

        // 3. Send the finished page to the browser
        WebHelper.sendHtml(exchange, 200, WebHelper.page("Packages", content));
    }
}
