package com.resumegen;

import com.resumegen.handler.GenerateHandler;
import com.resumegen.handler.StaticFileHandler;
import com.sun.net.httpserver.HttpServer;

import java.net.InetSocketAddress;
import java.util.concurrent.Executors;

public class Main {

    private static final int PORT = 8080;

    public static void main(String[] args) throws Exception {
        // Allow custom port via argument: java -jar resume-generator.jar 9090
        int port = PORT;
        if (args.length > 0) {
            try { port = Integer.parseInt(args[0]); } catch (NumberFormatException ignored) {}
        }

        HttpServer server = HttpServer.create(new InetSocketAddress(port), 0);

        // API endpoint for PDF generation
        server.createContext("/api/generate", new GenerateHandler());

        // Static file server for frontend
        String staticDir = "src/main/resources/static";
        server.createContext("/", new StaticFileHandler(staticDir));

        server.setExecutor(Executors.newFixedThreadPool(10));
        server.start();

        System.out.println("╔══════════════════════════════════════════╗");
        System.out.println("║      Resume Generator Server Started     ║");
        System.out.println("║  http://localhost:" + port + "                   ║");
        System.out.println("╚══════════════════════════════════════════╝");
    }
}
