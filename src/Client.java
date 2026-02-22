import java.io.*;
import java.net.Socket;
import java.util.Scanner;

public class Client extends NetworkNode {

    // Client components
    private Socket socket;
    private PrintWriter out;
    private BufferedReader in;
    private Scanner userInput;

    // Constructor
    public Client(String host, int port) {
        super(host, port);
        this.userInput = new Scanner(System.in);
    }

    // Start a client - overrides abstract method
    @Override
    public void start() throws IOException {

        // Connect to server
        socket = new Socket(host, port);
        running = true;
        logMessage("Connected successfully!");

        // Set up streams
        out = new PrintWriter(socket.getOutputStream(), true);
        in = new BufferedReader(new InputStreamReader(socket.getInputStream()));

        // Communicate with server
        communicateWithServer();
    }

    // Client - Server communication method
    private void communicateWithServer() {
        try {
            String serverMessage;

            // Read messages from server
            while ((serverMessage = in.readLine()) != null) {
                System.out.println(serverMessage);

                // If server is asking for input (ends with >>>)
                if (serverMessage.trim().endsWith(">>>")) {

                    // Get user input
                    String userResponse = userInput.nextLine();

                    // Send to server
                    out.println(userResponse);
                }

                // If server says connection closing, break
                if (serverMessage.contains("Connection closing")) {
                    break;
                }
            }

        } catch (IOException e) {
            logMessage("Error communicating with server: " + e.getMessage());
        } finally {
            stop();
        }
    }

    // Close client connection
    @Override
    public void stop() {
        try {
            running = false;

            if (userInput != null) userInput.close();
            if (in != null) in.close();
            if (out != null) out.close();
            if (socket != null && !socket.isClosed()) socket.close();

            logMessage("Disconnected from server");

        } catch (IOException e) {
            logMessage("Error closing connection: " + e.getMessage());
        }
    }

    // Client main method
    public static void main(String[] args) {
        String host = "localhost";
        int port = 8080;

        // Parse command line arguments
        try {
            if (args.length > 0) {
                host = args[0];
            }
            if (args.length > 1) {
                port = Integer.parseInt(args[1]);
            }
        } catch (NumberFormatException e) {
            System.err.println("Invalid port number. Using default: 8080");
            port = 8080;
        }

        // Create and start client

        Client client = new Client(host, port);

        try {
            client.start();
        } catch (IOException e) {
            System.err.println("Failed to connect to server: " + e.getMessage());
            System.err.println("Possible causes:\n" +
                            "- Server is not running\n" +
                            "- Incorrect port number: 8080\n" +
                            "- Network unavailable");
            System.err.println("Make sure the server is running on " + host + ":" + port);
        }
    }
}