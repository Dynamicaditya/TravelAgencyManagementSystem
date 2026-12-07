import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;
import java.io.IOException;
import java.sql.SQLException;
import java.util.Map;

/**
 * RegisterHandler  -  FEATURE 2: Customer Registration
 * The form in register.html sends its data (POST) to  /register-customer.
 * This class checks the data and saves the customer in MySQL.
 */
public class RegisterHandler implements HttpHandler {

    private CustomerDAO customerDAO = new CustomerDAO();

    @Override
    public void handle(HttpExchange exchange) throws IOException {

        // If someone just types this address in the browser (GET), send them to the form
        if (!exchange.getRequestMethod().equalsIgnoreCase("POST")) {
            exchange.getResponseHeaders().set("Location", "/register.html");
            exchange.sendResponseHeaders(302, -1);
            return;
        }

        // 1. Read the values typed in the form
        Map<String, String> form = WebHelper.readForm(exchange);
        String name = form.getOrDefault("name", "");
        String email = form.getOrDefault("email", "");
        String phone = form.getOrDefault("phone", "");
        String city = form.getOrDefault("city", "");

        String content = "";

        // 2. Simple validation: name, email and phone are required
        if (name.isEmpty() || email.isEmpty() || phone.isEmpty()) {
            content = WebHelper.message("error", "Name, email and phone are required.")
                    + "<p><a class=\"button\" href=\"/register.html\">Go back</a></p>";
            WebHelper.sendHtml(exchange, 400, WebHelper.page("Register", content));
            return;
        }

        // 3. Save into the database
        try {
            Customer customer = new Customer(name, email, phone, city);
            int newId = customerDAO.addCustomer(customer);

            content = "<h1>Registration Successful</h1>"
                    + WebHelper.message("success", "Welcome, " + WebHelper.escape(name) + "!")
                    + "<p>Your <b>Customer ID</b> is: <span class=\"big\">" + newId + "</span></p>"
                    + "<p>Please remember this ID. You need it to book a package.</p>"
                    + "<p><a class=\"button\" href=\"/book\">Book a Package</a></p>";
            WebHelper.sendHtml(exchange, 200, WebHelper.page("Registered", content));

        } catch (SQLException e) {
            // Error code 1062 means "duplicate entry" (the email is already in the table)
            String text;
            if (e.getErrorCode() == 1062) {
                text = "This email is already registered. Please use a different email.";
            } else {
                text = "Database error: " + WebHelper.escape(e.getMessage());
            }
            content = WebHelper.message("error", text)
                    + "<p><a class=\"button\" href=\"/register.html\">Go back</a></p>";
            WebHelper.sendHtml(exchange, 500, WebHelper.page("Register", content));
        }
    }
}
