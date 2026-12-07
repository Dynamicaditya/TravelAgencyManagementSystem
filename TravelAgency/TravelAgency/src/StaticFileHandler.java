import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;
import java.io.File;
import java.io.IOException;
import java.io.OutputStream;
import java.nio.file.Files;

/**
 * StaticFileHandler
 * Purpose: sends the plain files from the "web" folder (index.html, register.html, style.css).
 * "Static" means the file is sent exactly as it is, Java does not change it.
 */
public class StaticFileHandler implements HttpHandler {

    @Override
    public void handle(HttpExchange exchange) throws IOException {

        String path = exchange.getRequestURI().getPath();   // example: /style.css

        // Opening http://localhost:8080/ should show the home page
        if (path.equals("/")) {
            path = "/index.html";
        }

        // Safety: do not allow paths like /../secret.txt
        File file = new File("web" + path);
        if (path.contains("..") || !file.isFile()) {
            String notFound = WebHelper.page("Not Found",
                    WebHelper.message("error", "Page not found: " + WebHelper.escape(path)));
            WebHelper.sendHtml(exchange, 404, notFound);
            return;
        }

        // Choose the content type so the browser knows how to treat the file
        String contentType = "text/plain";
        if (path.endsWith(".html")) {
            contentType = "text/html; charset=UTF-8";
        } else if (path.endsWith(".css")) {
            contentType = "text/css; charset=UTF-8";
        }

        byte[] bytes = Files.readAllBytes(file.toPath());
        exchange.getResponseHeaders().set("Content-Type", contentType);
        exchange.sendResponseHeaders(200, bytes.length);
        OutputStream os = exchange.getResponseBody();
        os.write(bytes);
        os.close();
    }
}
