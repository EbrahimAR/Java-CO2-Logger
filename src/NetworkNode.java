import java.io.IOException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public abstract class NetworkNode {
    // Protected - only children can access these
    protected String host;
    protected int port;
    protected boolean running;

    private static final DateTimeFormatter timeFormatter =
            DateTimeFormatter.ofPattern("HH:mm:ss");

    // Constructor
    public NetworkNode(String host, int port) {
        validatePort(port);
        this.host = host;
        this.port = port;
        this.running = false;
    }

    // children start method
    public abstract void start() throws IOException;

    // children stop method
    public abstract void stop() throws IOException;

    // children log messages method
    protected void logMessage(String message) {
        String timestamp = LocalDateTime.now().format(timeFormatter);
        String className = this.getClass().getSimpleName();  // "Server" or "Client"
        System.out.println(String.format("[%s] %s: %s", timestamp, className, message));
    }

    // shared port validation logic
    protected void validatePort(int port) {
        if (port < 1024 || port > 65535) {
            throw new IllegalArgumentException("Port must be between 1024 and 65535. Got: " + port);
        }
    }
}