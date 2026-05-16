package chat;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.Socket;
import java.nio.charset.StandardCharsets;
import java.util.Scanner;

public class ChatClient {
    private static final String DEFAULT_HOST = "localhost";
    private static final int DEFAULT_PORT = 5000;

    public static void main(String[] args) {
        String host = args.length > 0 ? args[0] : DEFAULT_HOST;
        int port = args.length > 1 ? Integer.parseInt(args[1]) : DEFAULT_PORT;

        new ChatClient().start(host, port);
    }

    public void start(String host, int port) {
        try (
                Socket socket = new Socket(host, port);
                BufferedReader serverReader = new BufferedReader(
                        new InputStreamReader(socket.getInputStream(), StandardCharsets.UTF_8));
                PrintWriter serverWriter = new PrintWriter(socket.getOutputStream(), true, StandardCharsets.UTF_8);
                Scanner keyboard = new Scanner(System.in, StandardCharsets.UTF_8)
        ) {
            Thread receiver = new Thread(() -> readFromServer(serverReader));
            receiver.setDaemon(true);
            receiver.start();

            System.out.println("Connected to " + host + ":" + port);
            System.out.println("Use REGISTER username password or LOGIN username password.");
            System.out.println("After login, type messages. Use /quit to exit.");

            while (keyboard.hasNextLine()) {
                String line = keyboard.nextLine();
                serverWriter.println(line);
                if (line.equalsIgnoreCase("/quit") || line.equalsIgnoreCase("QUIT")) {
                    break;
                }
            }
        } catch (IOException exception) {
            System.out.println("Client error: " + exception.getMessage());
        }
    }

    private void readFromServer(BufferedReader serverReader) {
        try {
            String line;
            while ((line = serverReader.readLine()) != null) {
                System.out.println(line);
            }
        } catch (IOException exception) {
            System.out.println("Disconnected from server.");
        }
    }
}

