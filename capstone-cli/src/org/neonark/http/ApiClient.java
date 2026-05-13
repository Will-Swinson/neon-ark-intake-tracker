package org.neonark.http;

import java.io.*;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;

/**
 * Thin HTTP client for communicating with the Neon Ark Spring Boot backend.
 * Wraps {@link java.net.HttpURLConnection} — no external libraries required.
 * Reads the error stream on 4xx/5xx so callers always receive a body to parse.
 */
public class ApiClient {

    private final String baseUrl;

    public ApiClient(String baseUrl) {
        this.baseUrl = baseUrl;
    }

    public ApiResponse get(String path) throws IOException {
        HttpURLConnection conn = open(baseUrl + path, "GET");
        return read(conn);
    }

    public ApiResponse post(String path, String json) throws IOException {
        HttpURLConnection conn = open(baseUrl + path, "POST");
        conn.setDoOutput(true);
        conn.setRequestProperty("Content-Type", "application/json");
        try (OutputStream os = conn.getOutputStream()) {
            os.write(json.getBytes(StandardCharsets.UTF_8));
        }
        return read(conn);
    }

    public ApiResponse put(String path, String json) throws IOException {
        HttpURLConnection conn = open(baseUrl + path, "PUT");
        conn.setDoOutput(true);
        conn.setRequestProperty("Content-Type", "application/json");
        try (OutputStream os = conn.getOutputStream()) {
            os.write(json.getBytes(StandardCharsets.UTF_8));
        }
        return read(conn);
    }

    public ApiResponse delete(String path) throws IOException {
        HttpURLConnection conn = open(baseUrl + path, "DELETE");
        return read(conn);
    }

    private HttpURLConnection open(String url, String method) throws IOException {
        HttpURLConnection conn = (HttpURLConnection) new URL(url).openConnection();
        conn.setRequestMethod(method);
        conn.setRequestProperty("Accept", "application/json");
        conn.setConnectTimeout(5000);
        conn.setReadTimeout(10000);
        return conn;
    }

    private ApiResponse read(HttpURLConnection conn) throws IOException {
        int status = conn.getResponseCode();
        InputStream stream = status < 400 ? conn.getInputStream() : conn.getErrorStream();
        String body = stream == null ? "" : readStream(stream);
        return new ApiResponse(status, body);
    }

    private String readStream(InputStream is) throws IOException {
        try (BufferedReader reader = new BufferedReader(new InputStreamReader(is, StandardCharsets.UTF_8))) {
            StringBuilder sb = new StringBuilder();
            String line;
            while ((line = reader.readLine()) != null) sb.append(line);
            return sb.toString();
        }
    }
}
