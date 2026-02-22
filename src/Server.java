import java.io.IOException;
import java.io.PrintWriter;
import java.net.ServerSocket;
import java.net.Socket;
import java.util.ArrayList;
import java.util.List;

public class Server extends NetworkNode {

    // FIELDS

    // Private - internal server state
    private ServerSocket serverSocket;
    private final CSVManager csvManager;
    private final DataValidator validator;
    private final List<ClientHandler> activeClients;
    private int clientCounter;

    // Client constant
    private static final int MAX_CLIENTS = 4;


    // Server Constructor
    public Server(String host, int port, DataValidator validator) {
        super(host, port);
        this.csvManager = CSVManager.getInstance();
        this.validator = validator;
        this.activeClients = new ArrayList<>();
        this.clientCounter = 0;
        logMessage("Server initialized with " +
                validator.getClass().getSimpleName());
    }


    // Server Public Methods

    // Start server
    @Override
    public void start() throws IOException {
        serverSocket = new ServerSocket(port);
        running = true;

        logMessage("Server started successfully!");
        logMessage("Max clients: " + MAX_CLIENTS);
        logMessage("Waiting for connections");

        acceptClients();
    }

    // Stop server
    @Override
    public void stop() throws IOException {
        running = false;
        logMessage("Shutting down server");

        // Close all client connections
        for (ClientHandler client : activeClients) {
            client.closeConnection();
        }

        // Close server socket
        if (serverSocket != null && !serverSocket.isClosed()) {
            serverSocket.close();
        }
    }
    // Server Private Methods

    // Accept new clients
    private void acceptClients() throws IOException {
        while (running) {
            try {
                // Accept client connection
                Socket clientSocket = serverSocket.accept();

                // Check if max clients reached
                if (activeClients.size() >= MAX_CLIENTS) {
                    logMessage("Maximum clients reached. Not accepting new connections.");
                    PrintWriter out = new PrintWriter(clientSocket.getOutputStream(), true);
                    out.println("Server is at full capacity. Please try again later!");
                    clientSocket.close();

                } else {
                    // Normal client handling
                    clientCounter++;
                    logMessage("Client #" + clientCounter + " connected from " +
                            clientSocket.getInetAddress().getHostAddress());

                    ClientHandler handler = new ClientHandler(
                            clientSocket,
                            csvManager,
                            validator,
                            clientCounter
                    );

                    Thread clientThread = new Thread(handler);
                    clientThread.setName("ClientHandler-" + clientCounter);
                    clientThread.start();

                    activeClients.add(handler);

                    logMessage("Active clients: " + activeClients.size() +
                            "/" + MAX_CLIENTS);
                }

            } catch (IOException e) {
                if (running) {
                    logMessage("Error accepting client: " + e.getMessage());
                }
            }
        }
    }



    // Main Method
    public static void main(String[] args) {
        String host = "localhost";
        int port = 8080;

        // Parse command line arguments
        try {
            if (args.length > 0) {
                port = Integer.parseInt(args[0]);
            }
            if (args.length > 1) {
                host = args[1];
            }
        } catch (NumberFormatException e) {
            System.err.println("Invalid port number. Using default: 8080");
            port = 8080;
        }

        // Create input validator
        DataValidator validator = new StrictValidator();

        // Create and start server
        Server server = new Server(host, port, validator);

        // Add shutdown hook for graceful termination
        Runtime.getRuntime().addShutdownHook(new Thread(() -> {
            try {
                server.stop();
            } catch (IOException e) {
                System.err.println("Error during shutdown: " + e.getMessage());
            }
        }));

        try {
            server.start();
        } catch (IOException e) {
            System.err.println("FATAL: Server failed to start: " +
                    e.getMessage());
            e.printStackTrace();
        }
    }
}