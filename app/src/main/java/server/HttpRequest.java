package app.src.main.java.server;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.util.HashMap;
import java.util.Map;

public class HttpRequest {

    private String method;
    private String path;
    private String version;
    private Map<String, String> headers = new HashMap<>();
    private String body;

    // Private constructor — sirf parse() se banana allowed hai
    private HttpRequest() {
    }

    public static HttpRequest parse(InputStream inputStream) throws IOException {
        HttpRequest request = new HttpRequest();
        BufferedReader reader = new BufferedReader(new InputStreamReader(inputStream));

        // ---- Line 1: "GET /ping HTTP/1.1" ----
        String requestLine = reader.readLine();
        if (requestLine == null || requestLine.isBlank())
            return null;

        String[] parts = requestLine.split(" ");
        request.method = parts[0]; // GET
        request.path = parts[1]; // /ping
        request.version = parts[2]; // HTTP/1.1

        // ---- Headers: "Key: Value" ----
        String line;
        while ((line = reader.readLine()) != null && !line.isBlank()) {
            int colon = line.indexOf(":");
            if (colon > 0) {
                String key = line.substring(0, colon).trim().toLowerCase();
                String value = line.substring(colon + 1).trim();
                request.headers.put(key, value);
            }
        }

        // ---- Body (only if Content-Length header exist kare) ----
        if (request.headers.containsKey("content-length")) {
            int length = Integer.parseInt(request.headers.get("content-length"));
            char[] bodyChars = new char[length];
            reader.read(bodyChars, 0, length);
            request.body = new String(bodyChars);
        }

        return request;
    }

    // Getters
    public String getMethod() {
        return method;
    }

    public String getPath() {
        return path;
    }

    public String getVersion() {
        return version;
    }

    public Map<String, String> getHeaders() {
        return headers;
    }

    public String getBody() {
        return body;
    }

    @Override
    public String toString() {
        return method + " " + path + " " + version;
    }
}