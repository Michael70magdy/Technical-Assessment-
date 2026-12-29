package fixtures;

import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;
import utilities.TestConfig;

import java.io.IOException;
import java.net.InetSocketAddress;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Map;

/** Local signup form and confirmation. No account or email is created. */
public class SignupFixture {
    private HttpServer server;

    public void start() {
        if (Boolean.getBoolean("registration.live")) return;
        try {
            server = HttpServer.create(new InetSocketAddress("127.0.0.1", 0), 0);
            server.createContext("/account/create", this::handle);
            server.createContext("/", exchange -> {
                if (!"/".equals(exchange.getRequestURI().getPath())) { exchange.sendResponseHeaders(404, -1); exchange.close(); return; }
                send(exchange, 200, "<h1>Welcome to Open Library</h1><a href='/account/create'>Sign Up</a>");
            });
            server.start();
        } catch (IOException e) {
            throw new IllegalStateException("Could not start local signup fixture", e);
        }
    }

    public String baseUrl() {
        return server == null ? TestConfig.baseUrl() : "http://127.0.0.1:" + server.getAddress().getPort();
    }

    public void stop() {
        if (server != null) {
            server.stop(0);
            server = null;
        }
    }

    private void handle(HttpExchange exchange) throws IOException {
        if ("POST".equals(exchange.getRequestMethod())) {
            Map<String, String> fields = readForm(exchange);
            String email = fields.getOrDefault("email", "");
            String name = fields.getOrDefault("username", "");
            String password = fields.getOrDefault("password", "");
            if (email.isBlank() || name.isBlank() || password.isBlank()) {
                send(exchange, 400, "<h1>Missing registration details</h1>");
                return;
            }
            send(exchange, 200, "<h1>Hi " + escape(name) + "!</h1><p>We've sent an email to " +
                    escape(email) + " containing a link to verify your account.</p>");
            return;
        }
        send(exchange, 200, """
                <h1>Local signup fixture</h1>
                <form id="register" method="post">
                  <label>Email <input name="email" type="email" required></label>
                  <label>Screen Name <input name="username" required></label>
                  <label>Password <input name="password" type="password" required></label>
                  <label><input id="ia_newsletter" type="checkbox"> Newsletter</label>
                  <div id="rpd-checkbox"><label><input type="checkbox"> Optional access</label></div>
                  <button id="signup" type="submit">Sign Up with Email</button>
                </form>
                """);
    }

    private Map<String, String> readForm(HttpExchange exchange) throws IOException {
        Map<String, String> fields = new HashMap<>();
        String body = new String(exchange.getRequestBody().readAllBytes(), StandardCharsets.UTF_8);
        for (String pair : body.split("&")) {
            String[] parts = pair.split("=", 2);
            fields.put(URLDecoder.decode(parts[0], StandardCharsets.UTF_8),
                    URLDecoder.decode(parts.length > 1 ? parts[1] : "", StandardCharsets.UTF_8));
        }
        return fields;
    }

    private String escape(String text) {
        return text.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;")
                .replace(String.valueOf((char) 34), "&quot;").replace("'", "&#39;");
    }

    private void send(HttpExchange exchange, int status, String content) throws IOException {
        byte[] body = ("<!doctype html><html><head><meta charset='utf-8'></head>" +
                "<body><small>Local signup simulation</small>" + content + "</body></html>")
                .getBytes(StandardCharsets.UTF_8);
        exchange.getResponseHeaders().set("Content-Type", "text/html; charset=utf-8");
        exchange.sendResponseHeaders(status, body.length);
        exchange.getResponseBody().write(body);
        exchange.close();
    }
}


