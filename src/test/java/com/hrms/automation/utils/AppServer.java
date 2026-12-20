package com.hrms.automation.utils;

import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;

import java.io.IOException;
import java.io.OutputStream;
import java.net.InetAddress;
import java.net.InetSocketAddress;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Map;

/** Tiny static file server (JDK only) so the tests need no extra tooling to host the HR app. */
public final class AppServer {
    private static final Map<String, String> TYPES = Map.of(
            "html", "text/html; charset=utf-8", "css", "text/css; charset=utf-8",
            "js", "text/javascript; charset=utf-8", "png", "image/png", "svg", "image/svg+xml", "ico", "image/x-icon");
    private static HttpServer server;

    private AppServer() { }

    public static synchronized String start(Path root, int port) throws IOException {
        if (server == null) {
            Path base = root.toAbsolutePath().normalize();
            if (!Files.isDirectory(base)) throw new IOException("App folder not found: " + base);
            server = HttpServer.create(new InetSocketAddress(InetAddress.getByName("127.0.0.1"), port), 0);
            server.createContext("/", ex -> serve(base, ex));
            server.start();
        }
        return "http://127.0.0.1:" + server.getAddress().getPort();
    }

    public static synchronized void stop() {
        if (server != null) { server.stop(0); server = null; }
    }

    private static void serve(Path base, HttpExchange ex) throws IOException {
        try (ex) {
            String raw = ex.getRequestURI().getPath();
            Path file = base.resolve(raw.equals("/") ? "index.html" : raw.substring(1)).normalize();
            if (!file.startsWith(base) || !Files.isRegularFile(file)) {
                byte[] msg = "404 Not Found".getBytes();
                ex.sendResponseHeaders(404, msg.length);
                try (OutputStream os = ex.getResponseBody()) { os.write(msg); }
                return;
            }
            String name = file.getFileName().toString();
            ex.getResponseHeaders().set("Content-Type", TYPES.getOrDefault(name.substring(name.lastIndexOf('.') + 1), "application/octet-stream"));
            ex.getResponseHeaders().set("Cache-Control", "no-store");
            byte[] body = Files.readAllBytes(file);
            ex.sendResponseHeaders(200, body.length);
            try (OutputStream os = ex.getResponseBody()) { os.write(body); }
        }
    }

    /** Run the app manually: java -cp target/test-classes com.hrms.automation.utils.AppServer [port] */
    public static void main(String[] args) throws Exception {
        int port = args.length > 0 ? Integer.parseInt(args[0]) : 8080;
        System.out.println("HR app running at " + start(Path.of("app"), port) + "  (Ctrl+C to stop)");
        Thread.currentThread().join();
    }
}
