import java.io.*;
import java.net.*;
import java.nio.charset.StandardCharsets;

public class ClientOne {
    public static void main(String[] args) throws Exception {
        Socket socket = new Socket("localhost", 9000);
        BufferedReader console = new BufferedReader(new InputStreamReader(System.in));
        BufferedReader in = new BufferedReader(
                new InputStreamReader(socket.getInputStream(), StandardCharsets.UTF_8));
        PrintWriter out = new PrintWriter(
                new OutputStreamWriter(socket.getOutputStream(), StandardCharsets.UTF_8), true);

        out.println("Клиент 1");

        Thread reader = new Thread(() -> {
            try {
                String line;
                while ((line = in.readLine()) != null) System.out.println(line);
            } catch (IOException e) {}
        });
        reader.setDaemon(true);
        reader.start();

        String msg;
        while ((msg = console.readLine()) != null) out.println(msg);
        socket.close();
    }
}
