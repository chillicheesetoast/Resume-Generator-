package com.resumegen.handler;

import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;

import java.io.*;
import java.net.URL;
import java.nio.file.*;

public class StaticFileHandler implements HttpHandler {

    private final String staticDir;

    public StaticFileHandler(String staticDir) {
        this.staticDir = staticDir;
    }

    @Override
    public void handle(HttpExchange exchange) throws IOException {
        exchange.getResponseHeaders().add("Access-Control-Allow-Origin", "*");

        String path = exchange.getRequestURI().getPath();
        if (path.equals("/") || path.isEmpty()) {
            path = "/index.html";
        }

        // Try classpath first (for jar deployment)
        InputStream is = getClass().getResourceAsStream("/static" + path);

        // Then try filesystem
        if (is == null) {
            File f = new File(staticDir + path);
            if (f.exists() && f.isFile()) {
                is = new FileInputStream(f);
            }
        }

        if (is == null) {
            byte[] msg = ("404 Not Found: " + path).getBytes();
            exchange.sendResponseHeaders(404, msg.length);
            exchange.getResponseBody().write(msg);
            exchange.getResponseBody().close();
            return;
        }

        String contentType = getContentType(path);
        exchange.getResponseHeaders().add("Content-Type", contentType);

        byte[] data = is.readAllBytes();
        is.close();

        exchange.sendResponseHeaders(200, data.length);
        try (OutputStream os = exchange.getResponseBody()) {
            os.write(data);
        }
    }

    private String getContentType(String path) {
        if (path.endsWith(".html")) return "text/html; charset=utf-8";
        if (path.endsWith(".css")) return "text/css";
        if (path.endsWith(".js")) return "application/javascript";
        if (path.endsWith(".png")) return "image/png";
        if (path.endsWith(".ico")) return "image/x-icon";
        return "application/octet-stream";
    }
}
