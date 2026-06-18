package app.src.main.java.server;

import java.io.IOException;
import java.net.ServerSocket;
import java.net.Socket;

public class HttpServer {

    private final int port;

    public HttpServer(int port) {
        this.port = port;
    }

    public void start() throws IOException {

        try (ServerSocket serverSocket = new ServerSocket(port)) {
            System.out.println("✅ Server started on port " + port);

            while (true) {
                // Yahan block hoga jab tak koi client connect na kare
                Socket clientSocket = serverSocket.accept();
                System.out.println("🔗 New connection: " + clientSocket.getInetAddress());

                // Abhi single-threaded — ek ek request handle hogi
                new ClientHandle(clientSocket).handle();
            }
        }
    }

    public static void main(String[] args) throws IOException {
        new HttpServer(8080).start();
    }
}