import java.io.*;
import java.net.*;
import java.nio.charset.StandardCharsets;
import java.util.concurrent.CopyOnWriteArrayList;

public class ChatServer {
    private static final CopyOnWriteArrayList<PrintWriter> clients = new CopyOnWriteArrayList<>();

    public static void main(String[] args) throws IOException {
        int port = 9000;
        ServerSocket serverSocket = new ServerSocket(port);
        System.out.println("Чат-сервер запущен на порту " + port);

        while (true) {
            Socket client = serverSocket.accept();
            new Thread(() -> handleClient(client)).start();
        }
    }

    private static void handleClient(Socket client) {
        PrintWriter out = null;
        String name = "unknown";

        try {
            BufferedReader in = new BufferedReader(
                    new InputStreamReader(client.getInputStream(), StandardCharsets.UTF_8)
            );
            out = new PrintWriter(
                    new OutputStreamWriter(client.getOutputStream(), StandardCharsets.UTF_8),
                    true
            );

            clients.add(out);

            name = in.readLine();
            if (name == null || name.isBlank()) {
                name = "unknown";
            }

            broadcast("[" + name + "] присоединился к чату");

            String line;
            while ((line = in.readLine()) != null) {
                broadcast(name + ": " + line);
            }
        } catch (IOException e) {
            System.err.println("Ошибка клиента: " + e.getMessage());
        } finally {
            if (out != null) {
                clients.remove(out);
            }
            broadcast("[" + name + "] покинул чат");
            try {
                client.close();
            } catch (IOException ignored) {
            }
        }
    }

    private static void broadcast(String message) {
        for (PrintWriter client : clients) {
            client.println(message);
            if (client.checkError()) {
                clients.remove(client);
            }
        }
    }
}