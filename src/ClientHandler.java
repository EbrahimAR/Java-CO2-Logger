import java.io.*;
import java.net.Socket;

public class ClientHandler implements Runnable {
    // COMPOSITION - Handler HAS-A these objects
    private Socket clientSocket;
    private CSVManager csvManager;
    private DataValidator validator;
    private int clientID;

    // I/O streams
    private PrintWriter out;
    private BufferedReader in;

    // Constructor
    public ClientHandler(Socket clientSocket, CSVManager csvManager,
                         DataValidator validator, int clientID) {
        this.clientSocket = clientSocket;
        this.csvManager = csvManager;
        this.validator = validator;
        this.clientID = clientID;
    }

    // Required method by runnable interface
    @Override
    public void run() {
        try {

            // Set up input/output streams
            setupStreams();

            // Send welcome message
            sendWelcomeMessage();

            // Collect data from client
            String userID = collectUserID();
            String postcode = collectPostcode();
            double co2Reading = collectCO2Reading();

            // Validate all data
            if (validator.validateAll(userID, postcode, co2Reading)) {

                // Create reading object
                CO2Reading reading = new CO2Reading(userID, postcode, co2Reading);

                // Save to CSV
                csvManager.appendReading(reading);

                // Confirm to client
                sendMessage("SUCCESS: Reading saved successfully!");
                sendMessage("Your reading: " + reading.toString());

                logMessage("Successfully processed reading for client #" + clientID);

            } else {

                // Validation failed
                sendMessage("ERROR: Invalid data provided");
                sendMessage("Please check your inputs and try again");

                logMessage("Validation failed for client #" + clientID);
            }

        } catch (IOException e) {
            logMessage("Error handling client #" + clientID + ": " + e.getMessage());

        } finally {

            // Close connection, even if error occurs
            closeConnection();
        }
    }

    // I/O setup method
    private void setupStreams() throws IOException {

        // Output to client
        out = new PrintWriter(clientSocket.getOutputStream(), true);

        // Input from client
        in = new BufferedReader(new InputStreamReader(clientSocket.getInputStream()));
    }

    // Welcome message
    private void sendWelcomeMessage() {
        sendMessage("Welcome to CO2 Logging System");
        sendMessage("Client ID: " + clientID);
    }

    // Collect user ID
    private String collectUserID() throws IOException {
        while (true) {
            sendMessage("\nPlease enter your User ID (6 numeric characters):");
            sendMessage("Example: 123456");
            sendMessage(">>> ");
            String userID = in.readLine();
            if (userID == null) {
                throw new IOException("Client disconnected");
            }
            userID = userID.trim().toUpperCase();
            logMessage("Client #" + clientID + " entered User ID: " + userID);
            if (validator.validateUserID(userID)) {
                return userID;
            }
            sendMessage("User ID format may be invalid, please try again");
        }
    }

    // Collect postcode
    private String collectPostcode() throws IOException {
        while (true) {
            sendMessage("\nPlease enter the postcode where reading was taken:");
            sendMessage("Example: CF10 1AA or CF243BG");
            sendMessage(">>> ");

            String postcode = in.readLine();

            if (postcode == null) {
                throw new IOException("Client disconnected");
            }

            postcode = postcode.trim().toUpperCase();
            logMessage("Client #" + clientID + " entered postcode: " + postcode);

            if (validator.validatePostcode(postcode)) {
                return postcode;
            }

            sendMessage("Postcode format may be invalid, please try again.");
        }
    }

    // Collect CO2 reading
    private double collectCO2Reading() throws IOException {
        while (true) {
            sendMessage("\nPlease enter CO2 concentration (ppm):");
            sendMessage("Value must be between 300 - 2000 ppm");
            sendMessage(">>> ");

            String input = in.readLine();

            if (input == null) {
                throw new IOException("Client disconnected");
            }

            try {
                double reading = Double.parseDouble(input.trim());
                logMessage("Client #" + clientID + " entered CO2 reading: " + reading + " ppm");

                if (validator.validateCO2Reading(reading)) {
                    return reading;
                }

                sendMessage("CO2 reading may be out of expected range, please try again.");

            } catch (NumberFormatException e) {
                sendMessage("ERROR: Invalid number format — please enter a number.");
            }
        }
    }


    // Send message requests to client
    private void sendMessage(String message) {
        if (out != null) {
            out.println(message);
        }
    }

    // Close connection
    public void closeConnection() {
        try {
            sendMessage("\nConnection closing!");

            if (in != null) in.close();
            if (out != null) out.close();
            if (clientSocket != null && !clientSocket.isClosed()) {
                clientSocket.close();
            }

            logMessage("Client #" + clientID + " disconnected");

        } catch (IOException e) {
            logMessage("Error closing connection for client #" + clientID);
        }
    }

    // Log client activity to server
    private void logMessage(String message) {
        String timestamp = java.time.LocalDateTime.now().format(
                java.time.format.DateTimeFormatter.ofPattern("HH:mm:ss")
        );
        System.out.println(String.format("[%s] ClientHandler #%d: %s",
                timestamp, clientID, message));
    }
}