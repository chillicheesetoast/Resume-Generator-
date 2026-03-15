package com.resumegen.handler;

import com.resumegen.model.ResumeData;
import com.resumegen.pdf.ResumePdfGenerator;
import com.resumegen.util.JsonParser;
import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;

import java.io.*;
import java.nio.charset.StandardCharsets;

public class GenerateHandler implements HttpHandler {

    @Override
    public void handle(HttpExchange exchange) throws IOException {
        // CORS headers
        exchange.getResponseHeaders().add("Access-Control-Allow-Origin", "*");
        exchange.getResponseHeaders().add("Access-Control-Allow-Methods", "POST, OPTIONS");
        exchange.getResponseHeaders().add("Access-Control-Allow-Headers", "Content-Type");

        if ("OPTIONS".equalsIgnoreCase(exchange.getRequestMethod())) {
            exchange.sendResponseHeaders(204, -1);
            return;
        }

        if (!"POST".equalsIgnoreCase(exchange.getRequestMethod())) {
            sendError(exchange, 405, "Method Not Allowed");
            return;
        }

        try {
            // Read request body
            InputStream is = exchange.getRequestBody();
            String body = new String(is.readAllBytes(), StandardCharsets.UTF_8);

            // Parse JSON
            ResumeData data = JsonParser.parseResumeData(body);

            // Generate PDF
            ResumePdfGenerator generator = new ResumePdfGenerator();
            byte[] pdfBytes = generator.generate(data);

            // Send response
            String filename = sanitizeFilename(data.getFullName()) + "_Resume.pdf";
            exchange.getResponseHeaders().add("Content-Type", "application/pdf");
            exchange.getResponseHeaders().add("Content-Disposition", "attachment; filename=\"" + filename + "\"");
            exchange.sendResponseHeaders(200, pdfBytes.length);

            try (OutputStream os = exchange.getResponseBody()) {
                os.write(pdfBytes);
            }

        } catch (Exception e) {
            e.printStackTrace();
            sendError(exchange, 500, "Failed to generate PDF: " + e.getMessage());
        }
    }

    private void sendError(HttpExchange exchange, int code, String msg) throws IOException {
        byte[] resp = ("{\"error\": \"" + msg + "\"}").getBytes(StandardCharsets.UTF_8);
        exchange.getResponseHeaders().add("Content-Type", "application/json");
        exchange.sendResponseHeaders(code, resp.length);
        try (OutputStream os = exchange.getResponseBody()) {
            os.write(resp);
        }
    }

    private String sanitizeFilename(String name) {
        if (name == null || name.isEmpty()) return "Resume";
        return name.replaceAll("[^a-zA-Z0-9_\\- ]", "").trim().replace(" ", "_");
    }
}
