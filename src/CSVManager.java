import java.io.*;
import java.nio.file.*;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.ArrayList;

public class CSVManager {

    // SINGLETON instance
    private static CSVManager instance = null;

    private static final String CSV_FILE = "co2_readings.csv";
    private static final String HEADER = "Timestamp,UserID,Postcode,CO2_ppm";
    private static final Object FILE_LOCK = new Object();

    // Constructor
    private CSVManager() {
        initializeFile();
    }

    // Thread-safe singleton getter
    public static synchronized CSVManager getInstance() {
        if (instance == null) {
            instance = new CSVManager();
        }
        return instance;
    }

    // Create new CSV file if it doesn't exist
    private void initializeFile() {
        File file = new File(CSV_FILE);

        if (!file.exists()) {
            try (PrintWriter writer = new PrintWriter(new FileWriter(file))) {
                writer.println(HEADER);
            } catch (IOException e) {
                System.err.println("FATAL: Cannot create CSV file: " + e.getMessage());
                throw new RuntimeException("CSV initialization failed", e);
            }
        }
    }

    // Append CO2 reading to csv file
    public synchronized void appendReading(CO2Reading reading) {

        // Double-locking for extra safety
        synchronized (FILE_LOCK) {
            try (FileWriter fw = new FileWriter(CSV_FILE, true);  // 'true' = append mode
                 BufferedWriter bw = new BufferedWriter(fw);
                 PrintWriter out = new PrintWriter(bw)) {

                String csvLine = reading.toCSVString();
                out.println(csvLine);

                logOperation("Saved reading: " + csvLine);

            } catch (IOException e) {
                System.err.println("ERROR: Failed to write to CSV: " + e.getMessage());
                throw new RuntimeException("Failed to save reading", e);
            }
        }
    }

    // Log activity with timestamps
    private void logOperation(String message) {
        String timestamp = LocalDateTime.now().format(
                DateTimeFormatter.ofPattern("HH:mm:ss")
        );
        System.out.println(String.format("[%s] CSVManager: %s", timestamp, message));
    }
}