import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class CO2Reading {
    // Private fields - encapsulation
    private final LocalDateTime timestamp;
    private final String userID;
    private final String postcode;
    private final double co2ppm;

    // Timestamp formatter
    private static final DateTimeFormatter formatter =
            DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    // Constructor - creates a reading with current timestamp
    public CO2Reading(String userID, String postcode, double co2ppm) {
        this.timestamp = LocalDateTime.now();
        this.userID = userID;
        this.postcode = postcode;
        this.co2ppm = co2ppm;
    }

    // Convert input to CSV format
    public String toCSVString() {
        return String.format("%s,%s,%s,%.2f",
                timestamp.format(formatter), userID, postcode, co2ppm
        );
    }

    // Client reading display
    @Override
    public String toString() {
        return String.format("CO2 Reading [%s] User: %s, Location: %s, Level: %.2f ppm",
                timestamp.format(formatter),
                userID,
                postcode,
                co2ppm
        );
    }
}