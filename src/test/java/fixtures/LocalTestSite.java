package fixtures;

import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;
import utilities.TestConfig;

import java.io.IOException;
import java.net.InetSocketAddress;
import java.net.URLDecoder;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** An isolated browser test site. It never contacts Open Library. */
public class LocalTestSite {
    private HttpServer server;
    private boolean signedIn;
    private String listName = "";
    private final List<String> books = new ArrayList<>();
    private final Map<String, String> titles = Map.of(
            "/works/OL66554W", "Pride and Prejudice",
            "/works/OL450063W", "Frankenstein");

    public void start() {
        try {
            server = HttpServer.create(new InetSocketAddress("127.0.0.1", 0), 0);
            server.createContext("/", this::handle);
            server.start();
            TestConfig.setLocalUrl("http://127.0.0.1:" + server.getAddress().getPort());
        } catch (IOException e) {
            throw new IllegalStateException("Could not start the local test site", e);
        }
    }

    public void stop() {
        if (server != null) server.stop(0);
        TestConfig.clearLocalUrl();
    }

    private void handle(HttpExchange exchange) throws IOException {
        String path = exchange.getRequestURI().getPath();
        boolean post = exchange.getRequestMethod().equals("POST");
        Map<String, String> fields = parse(post
                ? new String(exchange.getRequestBody().readAllBytes(), StandardCharsets.UTF_8)
                : exchange.getRequestURI().getRawQuery());

        if (path.equals("/")) {
            send(exchange, "<h1>Open Library test site</h1><a href='/account/login'>Log in</a> " +
                    "<a href='/account/create'>Sign up</a>");
        } else if (path.equals("/account/login")) {
            if (post) {
                if (TestConfig.accountEmail("defaultAccount").equals(fields.get("email")) &&
                        TestConfig.accountPassword("defaultAccount").equals(fields.get("password"))) {
                    signedIn = true;
                    redirect(exchange, "/account/books");
                } else {
                    send(exchange, loginForm() + "<p>Invalid test account</p>");
                }
            } else if (signedIn) {
                String name = TestConfig.accountScreenName("defaultAccount");
                send(exchange, "<p>You are already logged into Open Library as <a href='/people/" +
                        encodePath(name) + "'>" + escape(name) + "</a></p>");
            } else {
                send(exchange, loginForm());
            }
        } else if (path.equals("/account/logout") && post) {
            signedIn = false;
            redirect(exchange, "/");
        } else if (path.equals("/account/create")) {
            if (post && fields.containsKey("email") && fields.containsKey("username") &&
                    fields.containsKey("password")) {
                send(exchange, "<h1>Hi " + escape(fields.get("username")) + "!</h1><p>We have sent an email to " +
                        escape(fields.get("email")) + " to verify your account.</p>");
            } else {
                send(exchange, signupForm());
            }
        } else if (!signedIn) {
            redirect(exchange, "/account/login");
        } else if (path.equals("/account/books")) {
            send(exchange, "<h1>My Books</h1><a href='/people/" +
                    encodePath(TestConfig.accountScreenName("defaultAccount")) + "/lists'>All lists</a>");
        } else if (path.startsWith("/people/") && path.endsWith("/lists")) {
            send(exchange, "<h1>My lists</h1><a href='/account/lists/add'>Create a list</a>");
        } else if (path.equals("/account/lists/add") || path.equals("/lists/edit")) {
            boolean editing = path.equals("/lists/edit");
            if (post) {
                listName = fields.getOrDefault("name", "");
                books.clear();
                for (var entry : fields.entrySet()) {
                    if (entry.getKey().startsWith("seeds--") || entry.getKey().startsWith("seed-")) {
                        if (titles.containsKey(entry.getValue()) && !books.contains(entry.getValue())) {
                            books.add(entry.getValue());
                        }
                    }
                }
                redirect(exchange, "/lists/view");
            } else {
                List<String> seeds = editing ? new ArrayList<>(books) : new ArrayList<>();
                if (!editing && fields.containsKey("seeds")) {
                    for (String seed : fields.get("seeds").split(",")) {
                        if (titles.containsKey(seed)) seeds.add(seed);
                    }
                }
                send(exchange, listForm(editing, seeds));
            }
        } else if (path.equals("/lists/remove") && post) {
            books.remove(fields.get("key"));
            send(exchange, "Removed");
        } else if (path.equals("/lists/view")) {
            send(exchange, listView());
        } else {
            exchange.sendResponseHeaders(404, -1);
            exchange.close();
        }
    }

    private String loginForm() {
        return """
                <form method="post">
                  <label>Email <input type="email" name="email" required></label>
                  <label>Password <input type="password" name="password" required></label>
                  <button type="submit">Log in</button>
                </form>
                """;
    }

    private String signupForm() {
        return """
                <form id="register" method="post">
                  <label>Email <input type="email" name="email" required></label>
                  <label>Screen name <input name="username" required></label>
                  <label>Password <input type="password" name="password" required></label>
                  <button type="button" class="password-visibility-toggle"
                    onclick="const p=this.form.elements.password; p.type=p.type==='password'?'text':'password'">Show password</button>
                  <label><input id="ia_newsletter" type="checkbox"> Newsletter</label>
                  <div id="rpd-checkbox"><label><input type="checkbox"> Print access</label></div>
                  <button id="signup" type="submit">Sign up with email</button>
                  <a href="/account/login">Log in</a>
                </form>
                """;
    }

    private String listForm(boolean editing, List<String> seeds) {
        StringBuilder html = new StringBuilder("<form id='list-edit' method='post'>" +
                "<label>List name <input name='name' required value='" + escape(editing ? listName : "") + "'></label>");
        for (int i = 0; i < seeds.size(); i++) {
            html.append("<input type='hidden' name='seeds--").append(i)
                    .append("--thing--key' value='").append(escape(seeds.get(i))).append("'>");
        }
        html.append("""
                <div id="searches"></div>
                <a href="#" class="mia__add" onclick="addSearch(); return false">Add another book</a>
                <button type="submit">Save</button>
                </form>
                <script>
                let counter = 0;
                const works = [
                  ['/works/OL66554W', 'Pride and Prejudice'],
                  ['/works/OL450063W', 'Frankenstein']
                ];
                function addSearch() {
                  const row = document.createElement('div');
                  const input = document.createElement('input');
                  input.className = 'ac-input__visible';
                  input.placeholder = 'Search for a book';
                  const results = document.createElement('div');
                  row.append(input, results);
                  document.getElementById('searches').append(row);
                  input.addEventListener('input', () => {
                    results.replaceChildren();
                    for (const [key, title] of works) {
                      if (!input.value || !title.toLowerCase().includes(input.value.toLowerCase())) continue;
                      const option = document.createElement('div');
                      option.className = 'ac_work';
                      option.textContent = title;
                      option.onclick = () => {
                        const seed = document.createElement('input');
                        seed.type = 'hidden';
                        seed.name = 'seed-' + counter++;
                        seed.value = key;
                        row.replaceChildren(seed, document.createTextNode(title));
                      };
                      results.append(option);
                    }
                  });
                  input.focus();
                }
                </script>
                """);
        return html.toString();
    }

    private String listView() {
        StringBuilder html = new StringBuilder("<h1>" + escape(listName) + "</h1><ul>");
        for (String key : books) {
            html.append("<li><a href='").append(escape(key)).append("'>").append(escape(titles.get(key)))
                    .append("</a> <button type='button' onclick=\"confirmRemove(this)\">Remove this item</button></li>");
        }
        html.append("""
                </ul><a href="/lists/edit">Edit list</a>
                <script>
                function confirmRemove(button) {
                  const row = button.closest('li');
                  const key = row.querySelector('a').getAttribute('href');
                  const confirm = document.createElement('button');
                  confirm.type = 'button';
                  confirm.textContent = 'Remove';
                  confirm.onclick = async () => {
                    await fetch('/lists/remove', {
                      method: 'POST',
                      headers: {'Content-Type': 'application/x-www-form-urlencoded'},
                      body: 'key=' + encodeURIComponent(key)
                    });
                    location.reload();
                  };
                  row.append(confirm);
                }
                </script>
                """);
        return html.toString();
    }

    private Map<String, String> parse(String encoded) {
        Map<String, String> fields = new LinkedHashMap<>();
        if (encoded == null || encoded.isEmpty()) return fields;
        for (String part : encoded.split("&")) {
            String[] pair = part.split("=", 2);
            fields.put(URLDecoder.decode(pair[0], StandardCharsets.UTF_8),
                    URLDecoder.decode(pair.length == 2 ? pair[1] : "", StandardCharsets.UTF_8));
        }
        return fields;
    }

    private String escape(String value) {
        return value.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;")
                .replace("\"", "&quot;").replace("'", "&#39;");
    }

    private String encodePath(String value) {
        return URLEncoder.encode(value, StandardCharsets.UTF_8).replace("+", "%20");
    }

    private void redirect(HttpExchange exchange, String path) throws IOException {
        exchange.getResponseHeaders().set("Location", path);
        exchange.sendResponseHeaders(303, -1);
        exchange.close();
    }

    private void send(HttpExchange exchange, String content) throws IOException {
        String logout = signedIn
                ? "<form action='/account/logout' method='post'><button type='submit'>Log out</button></form>" : "";
        byte[] body = ("<!doctype html><html><head><meta charset='utf-8'></head><body>" +
                "<small>Local test simulation</small>" + logout + content + "</body></html>")
                .getBytes(StandardCharsets.UTF_8);
        exchange.getResponseHeaders().set("Content-Type", "text/html; charset=utf-8");
        exchange.getResponseHeaders().set("Cache-Control", "no-store");
        exchange.sendResponseHeaders(200, body.length);
        exchange.getResponseBody().write(body);
        exchange.close();
    }
}
