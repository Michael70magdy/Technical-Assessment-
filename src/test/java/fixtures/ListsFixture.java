package fixtures;

import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;
import utilities.TestConfig;
import java.io.IOException;
import java.net.InetSocketAddress;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.util.*;

public class ListsFixture {
    private HttpServer server;
    private boolean signedIn;
    private String listName = "";
    private List<String> books = new ArrayList<>();
    public static final String FIRST = "Pride and Prejudice";
    public static final String SECOND = "Frankenstein";

    public boolean live() { return Boolean.parseBoolean(System.getProperty("lists.live", "true")); }
    public void start() {
        if (live()) return;
        try {
            server = HttpServer.create(new InetSocketAddress("127.0.0.1", 0), 0);
            server.createContext("/", this::handle);
            server.start();
        } catch (IOException e) { throw new IllegalStateException("Cannot start lists fixture", e); }
    }
    public String baseUrl() {
        return live() ? TestConfig.baseUrl() : "http://127.0.0.1:" + server.getAddress().getPort();
    }
    public String email() { return live() ? TestConfig.accountEmail("defaultAccount") : "reader@example.com"; }
    public String password() { return live() ? TestConfig.accountPassword("defaultAccount") : "local-test-password"; }
    public void stop() { if (server != null) { server.stop(0); server = null; } }

    private void handle(HttpExchange x) throws IOException {
        String path = x.getRequestURI().getPath();
        if (path.equals("/")) {
            send(x, "<h1>Welcome to Open Library</h1><a href='/account/login'>Log In</a>");
        } else if (path.equals("/account/login")) {
            if ("POST".equals(x.getRequestMethod())) { signedIn = true; redirect(x, "/account/books"); return; }
            send(x, "<form method='post'><input name='email' type='email' required>" +
                    "<input type='password' required><button type='submit'>Log in</button></form>");
        } else if (path.equals("/account/logout") && "POST".equals(x.getRequestMethod())) {
            signedIn = false; redirect(x, "/");
        } else if (path.equals("/account/books")) {
            send(x, "<h1>My Books</h1><a href='/people/test/lists'>All lists</a>");
        } else if (path.equals("/people/test/lists")) {
            send(x, "<h1>My lists</h1><a href='/account/lists/add'>Create a list</a>");
        } else if (path.equals("/account/lists/add") || path.equals("/lists/edit")) {
            boolean editing = path.equals("/lists/edit");
            if ("POST".equals(x.getRequestMethod())) {
                Map<String,String> fields = form(x);
                if (fields.getOrDefault("name", "").isBlank()) { send(x, "<h1>List name required</h1>"); return; }
                listName = fields.get("name");
                books = new ArrayList<>();
                for (String key : List.of("book0", "book1")) {
                    String book = fields.getOrDefault(key, "");
                    if (!book.isBlank()) books.add(book);
                }
                redirect(x, "/lists/view"); return;
            }
            StringBuilder html = new StringBuilder("<form id='list-edit' method='post'><label>List name <input name='name' required value='" + escape(editing ? listName : "") + "'></label>");
            for (int i = 0; i < 2; i++) {
                String selected = editing && books.size() > i ? books.get(i) : "";
                html.append("<label>Book <select name='book").append(i).append("'><option value=''>None</option>");
                for (String book : List.of(FIRST, SECOND)) {
                    html.append("<option value='").append(escape(book)).append("'")
                        .append(book.equals(selected) ? " selected" : "").append(">").append(escape(book)).append("</option>");
                }
                html.append("</select></label>");
            }
            send(x, html + "<button type='submit'>Save</button></form>");
        } else if (path.equals("/lists/view")) {
            StringBuilder html = new StringBuilder("<h1>" + escape(listName) + "</h1><ul>");
            for (String book : books) html.append("<li class='book-title'>").append(escape(book)).append("</li>");
            send(x, html + "</ul><a href='/lists/edit'>Edit list</a>");
        } else { x.sendResponseHeaders(404, -1); x.close(); }
    }
    private Map<String,String> form(HttpExchange x) throws IOException {
        Map<String,String> result = new HashMap<>();
        String body = new String(x.getRequestBody().readAllBytes(), StandardCharsets.UTF_8);
        for (String part : body.split("&")) {
            String[] kv = part.split("=", 2);
            result.put(URLDecoder.decode(kv[0], StandardCharsets.UTF_8),
                    URLDecoder.decode(kv.length > 1 ? kv[1] : "", StandardCharsets.UTF_8));
        }
        return result;
    }
    private String escape(String value) {
        return value.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;")
                .replace("'", "&#39;").replace(String.valueOf((char)34), "&quot;");
    }
    private void redirect(HttpExchange x, String path) throws IOException {
        x.getResponseHeaders().set("Location", path);
        x.sendResponseHeaders(303, -1); x.close();
    }
    private void send(HttpExchange x, String html) throws IOException {
        String logout = signedIn ? "<form action='/account/logout' method='post'><button type='submit'>Log out</button></form>" : "";
        byte[] body = ("<!doctype html><html><meta charset='utf-8'><body><small>Local lists simulation</small>" + logout + html + "</body></html>").getBytes(StandardCharsets.UTF_8);
        x.getResponseHeaders().set("Content-Type", "text/html; charset=utf-8");
        x.sendResponseHeaders(200, body.length); x.getResponseBody().write(body); x.close();
    }
}
