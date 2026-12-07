import com.sun.net.httpserver.HttpExchange;
import java.io.IOException;
import java.io.OutputStream;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Map;

/**
 * WebHelper
 * Purpose: small helper methods used by all the handlers
 * (send a page, read form data, build the common page layout).
 */
public class WebHelper {

    /** Send an HTML page back to the browser. */
    public static void sendHtml(HttpExchange exchange, int statusCode, String html) throws IOException {
        byte[] bytes = html.getBytes(StandardCharsets.UTF_8);
        exchange.getResponseHeaders().set("Content-Type", "text/html; charset=UTF-8");
        exchange.sendResponseHeaders(statusCode, bytes.length);
        OutputStream os = exchange.getResponseBody();
        os.write(bytes);
        os.close();
    }

    /** Read the data a browser sends when a form is submitted (POST). */
    public static Map<String, String> readForm(HttpExchange exchange) throws IOException {
        String body = new String(exchange.getRequestBody().readAllBytes(), StandardCharsets.UTF_8);
        return parseQuery(body);
    }

    /**
     * Turn text like  name=Ravi&city=Puri  into a Map: {name=Ravi, city=Puri}
     * Browsers encode spaces as + and symbols as %XX, so we decode them.
     */
    public static Map<String, String> parseQuery(String text) {
        Map<String, String> map = new HashMap<>();
        if (text == null || text.isEmpty()) {
            return map;
        }
        String[] pairs = text.split("&");
        for (String pair : pairs) {
            String[] parts = pair.split("=", 2);
            String key = URLDecoder.decode(parts[0], StandardCharsets.UTF_8);
            String value = "";
            if (parts.length > 1) {
                value = URLDecoder.decode(parts[1], StandardCharsets.UTF_8);
            }
            map.put(key, value.trim());
        }
        return map;
    }

    /** Make user text safe to show inside HTML (stops people injecting HTML/JavaScript). */
    public static String escape(String text) {
        if (text == null) {
            return "";
        }
        return text.replace("&", "&amp;")
                   .replace("<", "&lt;")
                   .replace(">", "&gt;")
                   .replace("\"", "&quot;");
    }

    /** Wrap some content inside the common page layout (menu bar + footer). */
    public static String page(String title, String content) {
        return "<!DOCTYPE html>\n"
             + "<html>\n<head>\n"
             + "  <meta charset=\"UTF-8\">\n"
             + "  <title>" + title + " - Travel Agency</title>\n"
             + "  <link rel=\"stylesheet\" href=\"/style.css\">\n"
             + "</head>\n<body>\n"
             + "  <div class=\"navbar\">\n"
             + "    <span class=\"logo\">Travel Agency</span>\n"
             + "    <a href=\"/index.html\">Home</a>\n"
             + "    <a href=\"/packages\">View Packages</a>\n"
             + "    <a href=\"/register.html\">Register</a>\n"
             + "    <a href=\"/book\">Book a Package</a>\n"
             + "  </div>\n"
             + "  <div class=\"container\">\n"
             + content
             + "\n  </div>\n"
             + "  <div class=\"footer\">Travel Agency Management System - College Project</div>\n"
             + "</body>\n</html>";
    }

    /** Standard message box. type is "success" or "error". */
    public static String message(String type, String text) {
        return "<div class=\"message " + type + "\">" + text + "</div>";
    }
}
