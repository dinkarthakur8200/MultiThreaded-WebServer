package app.src.main.java.server;

import java.io.IOException;
import java.io.OutputStream;
import java.io.PrintWriter;
import java.net.Socket;

public class ClientHandle {

    private final Socket socket;

    public ClientHandle(Socket socket) {
        this.socket = socket;
    }

    public void handle() {
        try (socket) {
            // Request parse karo
            HttpRequest request = HttpRequest.parse(socket.getInputStream());

            if (request == null) {
                sendResponse(socket.getOutputStream(), 400, "Bad Request", "Empty request.");
                return;
            }

            System.out.println("📥 Handling: " + request);

            // Simple router
            switch (request.getPath()) {
                case "/" -> sendResponse(socket.getOutputStream(), 200, "OK",
                        "<h1>Welcome!</h1><p>Multithreaded server is working!</p>");
                case "/ping" -> sendResponse(socket.getOutputStream(), 200, "OK",
                        "pong");
                default -> sendResponse(socket.getOutputStream(), 404, "Not Found",
                        "<h1>404</h1><p>Not found: " + request.getPath() + "</p>");
            }

        } catch (IOException e) {
            System.err.println("❌ Error: " + e.getMessage());
        }
    }

    private void sendResponse(OutputStream out, int statusCode,
            String statusText, String body) throws IOException {
        PrintWriter writer = new PrintWriter(out, true);

        writer.println("HTTP/1.1 " + statusCode + " " + statusText);
        writer.println("Content-Type: text/html; charset=utf-8");
        writer.println("Content-Length: " + body.getBytes().length);
        writer.println("Connection: close");
        writer.println(); // ← blank line — HTTP spec mandatory
        writer.print(body);
        writer.flush();
    }
}