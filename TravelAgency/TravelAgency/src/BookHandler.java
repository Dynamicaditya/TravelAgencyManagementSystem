import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;
import java.io.IOException;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;

/**
 * BookHandler  -  FEATURE 3: Book a Travel Package
 * GET  /book  -> shows the booking form (with a drop-down list of packages from MySQL)
 * POST /book  -> saves the booking in MySQL
 */
public class BookHandler implements HttpHandler {

    private PackageDAO packageDAO = new PackageDAO();
    private CustomerDAO customerDAO = new CustomerDAO();
    private BookingDAO bookingDAO = new BookingDAO();

    @Override
    public void handle(HttpExchange exchange) throws IOException {

        String method = exchange.getRequestMethod();

        if (method.equalsIgnoreCase("GET")) {
            showForm(exchange);
        } else if (method.equalsIgnoreCase("POST")) {
            saveBooking(exchange);
        } else {
            WebHelper.sendHtml(exchange, 405, WebHelper.page("Error",
                    WebHelper.message("error", "Method not allowed.")));
        }
    }

    // ---------- Show the booking form ----------
    private void showForm(HttpExchange exchange) throws IOException {

        // If we came from the "Book Now" button, the URL is /book?package=3
        Map<String, String> query = WebHelper.parseQuery(exchange.getRequestURI().getQuery());
        String selectedId = query.getOrDefault("package", "");

        String content = "<h1>Book a Package</h1>";

        try {
            List<TravelPackage> packages = packageDAO.getAllPackages();

            // Build the <option> lines of the drop-down list
            String options = "";
            for (TravelPackage p : packages) {
                String selected = "";
                if (String.valueOf(p.getPackageId()).equals(selectedId)) {
                    selected = " selected";
                }
                options += "<option value=\"" + p.getPackageId() + "\"" + selected + ">"
                        + WebHelper.escape(p.getPackageName()) + " - &#8377; "
                        + String.format("%.2f", p.getPrice()) + " per person</option>\n";
            }

            content += "<form action=\"/book\" method=\"post\">\n"
                    + "  <label>Customer ID</label>\n"
                    + "  <input type=\"number\" name=\"customer_id\" min=\"1\" required>\n"
                    + "  <small>You get this ID after registering. <a href=\"/register.html\">Register here</a></small>\n"
                    + "  <label>Travel Package</label>\n"
                    + "  <select name=\"package_id\" required>\n" + options + "  </select>\n"
                    + "  <label>Travel Date</label>\n"
                    + "  <input type=\"date\" name=\"travel_date\" required>\n"
                    + "  <label>Number of Persons</label>\n"
                    + "  <input type=\"number\" name=\"num_persons\" min=\"1\" max=\"20\" value=\"1\" required>\n"
                    + "  <button type=\"submit\">Confirm Booking</button>\n"
                    + "</form>";

        } catch (SQLException e) {
            content += WebHelper.message("error", "Database error: " + WebHelper.escape(e.getMessage()));
        }

        WebHelper.sendHtml(exchange, 200, WebHelper.page("Book", content));
    }

    // ---------- Save the booking ----------
    private void saveBooking(HttpExchange exchange) throws IOException {

        Map<String, String> form = WebHelper.readForm(exchange);
        String backLink = "<p><a class=\"button\" href=\"/book\">Go back</a></p>";

        try {
            // 1. Read and convert the values (text -> numbers)
            int customerId = Integer.parseInt(form.getOrDefault("customer_id", ""));
            int packageId = Integer.parseInt(form.getOrDefault("package_id", ""));
            int persons = Integer.parseInt(form.getOrDefault("num_persons", ""));
            String travelDate = form.getOrDefault("travel_date", "");

            // 2. Validate
            if (persons < 1) {
                throw new IllegalArgumentException("Number of persons must be at least 1.");
            }
            LocalDate date = LocalDate.parse(travelDate);   // fails if the date text is wrong
            if (date.isBefore(LocalDate.now())) {
                throw new IllegalArgumentException("Travel date cannot be in the past.");
            }

            // 3. Check the customer exists
            if (!customerDAO.customerExists(customerId)) {
                WebHelper.sendHtml(exchange, 400, WebHelper.page("Book", WebHelper.message("error",
                        "Customer ID " + customerId + " not found. Please register first.")
                        + "<p><a class=\"button\" href=\"/register.html\">Register</a></p>"));
                return;
            }

            // 4. Get the package and calculate the total price
            TravelPackage pack = packageDAO.getPackageById(packageId);
            if (pack == null) {
                WebHelper.sendHtml(exchange, 400, WebHelper.page("Book",
                        WebHelper.message("error", "Package not found.") + backLink));
                return;
            }
            double totalPrice = pack.getPrice() * persons;

            // 5. Save the booking in MySQL
            int bookingId = bookingDAO.addBooking(customerId, packageId, travelDate, persons, totalPrice);

            // 6. Show the confirmation page
            String content = "<h1>Booking Confirmed</h1>"
                    + WebHelper.message("success", "Your booking was saved successfully.")
                    + "<table>"
                    + "<tr><th>Booking ID</th><td>" + bookingId + "</td></tr>"
                    + "<tr><th>Customer ID</th><td>" + customerId + "</td></tr>"
                    + "<tr><th>Package</th><td>" + WebHelper.escape(pack.getPackageName()) + "</td></tr>"
                    + "<tr><th>Destination</th><td>" + WebHelper.escape(pack.getDestination()) + "</td></tr>"
                    + "<tr><th>Travel Date</th><td>" + travelDate + "</td></tr>"
                    + "<tr><th>Persons</th><td>" + persons + "</td></tr>"
                    + "<tr><th>Total Price</th><td>&#8377; " + String.format("%.2f", totalPrice) + "</td></tr>"
                    + "</table>"
                    + "<p><a class=\"button\" href=\"/packages\">Back to Packages</a></p>";
            WebHelper.sendHtml(exchange, 200, WebHelper.page("Booked", content));

        } catch (NumberFormatException e) {
            WebHelper.sendHtml(exchange, 400, WebHelper.page("Book",
                    WebHelper.message("error", "Please enter valid numbers.") + backLink));
        } catch (java.time.format.DateTimeParseException e) {
            WebHelper.sendHtml(exchange, 400, WebHelper.page("Book",
                    WebHelper.message("error", "Please choose a valid travel date.") + backLink));
        } catch (IllegalArgumentException e) {
            WebHelper.sendHtml(exchange, 400, WebHelper.page("Book",
                    WebHelper.message("error", WebHelper.escape(e.getMessage())) + backLink));
        } catch (SQLException e) {
            WebHelper.sendHtml(exchange, 500, WebHelper.page("Book",
                    WebHelper.message("error", "Database error: " + WebHelper.escape(e.getMessage())) + backLink));
        }
    }
}
