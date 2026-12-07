import com.sun.net.httpserver.HttpServer;
import java.io.IOException;
import java.net.InetSocketAddress;
import java.sql.Connection;

/**
 * Main  -  the starting point of the project.
 * It starts a small web server (built into Java) on port 8080 and
 * tells it which handler class should answer which web address.
 */
public class Main {

    public static void main(String[] args) throws IOException {

        int port = 8080;

        // 1. Check the database connection first, so problems are visible immediately
        try (Connection con = DBConnection.getConnection()) {
            System.out.println("Database connection: OK");
        } catch (Exception e) {
            System.out.println("Database connection: FAILED -> " + e.getMessage());
            System.out.println("Check README.md (Troubleshooting). The server will still start.");
        }

        // 2. Create the web server
        HttpServer server = HttpServer.create(new InetSocketAddress(port), 0);

        // 3. Connect each web address to the class that handles it
        server.createContext("/", new StaticFileHandler());                 // index.html, register.html, style.css
        server.createContext("/packages", new PackagesHandler());           // Feature 1
        server.createContext("/register-customer", new RegisterHandler());  // Feature 2
        server.createContext("/book", new BookHandler());                   // Feature 3

        // 4. Start the server
        server.start();
        System.out.println("Server started. Open http://localhost:" + port + " in your browser.");
        System.out.println("Press Ctrl + C to stop the server.");
    }
}
