# ☁️📊 CO2 Logging System

## 📌 Project Overview
Traditional data collection often struggles with concurrent inputs and data integrity. This project provides a robust, multithreaded solution for gathering environmental data from remote clients.

The **CO2 Logging System** is a client-server Java application designed to collect, validate, and safely store CO2 concentration readings into a centralized CSV file.

---

## 🧠 System Architecture
  - Client-Server model using TCP/IP Sockets.
  - Multithreaded server handling concurrent connections.
  - Centralized, thread-safe CSV storage manager.

---

## ✨ Key Features
- 🔐 Robust Data Validation
  - Validates User IDs to ensure they are exactly 6 digits.
  - Validates UK postcode formats (e.g., AA11 1AA).
  - Ensures CO2 readings fall within the typical range of 300 to 2000 ppm.

- 📡 Multithreaded Server Operations
  - Handles up to 4 concurrent client connections using separate threads.
  - Rejects new connections gracefully if the server is at full capacity.
  - Dedicated `ClientHandler` for managing individual client I/O streams.

- 🚨 Intruder Detection
  - Uses a synchronized Singleton pattern for the `CSVManager`.
  - Employs a double-locking mechanism on a dedicated `FILE_LOCK` object to ensure safe appends to `co2_readings.csv` from multiple threads.
  - Automatically timestamps every recorded operation and reading.

- 💡 Graceful Lifecycle Management
  - Incorporates a runtime shutdown hook to properly terminate server operations.
  - Safely closes all active client connections and server sockets upon shutdown.

---

## 🧰 Software Components

  🧠 Core Networking
  - `NetworkNode.java`: Abstract base class handling host, port validation (1024-65535), and logging.
  - `Server.java`: Main server application managing sockets and client threads.
  - `Client.java`: Client application interacting with the server via the console.

  🌡 Data Processing & Storage
  - `CO2Reading.java`: Encapsulates timestamp, user ID, postcode, and CO2 level.
  - `CSVManager.java`: Handles all file I/O operations for `co2_readings.csv`.

  🛡 Validation Logic
  - `DataValidator.java`: Interface defining validation rules.
  - `StrictValidator.java`: Concrete implementation of the validation rules.

---

## 🔌 Connectivity Mode

This application uses standard Java Networking (`java.net.Socket` and `java.net.ServerSocket`).

Default connection initialized with:

```bash
String host = "localhost";
int port = 8080;
```

How It Works
1. The Server listens on the specified port.
2. The Client connects using the Server's host IP and port.
3. The Server accepts the connection and spawns a ClientHandler thread.
4. The Client sends inputs, which are validated before being saved.

---

## 🛠 Getting Started
  1️⃣ Compile the Code
  Open your terminal and compile all Java files:
  ```bash
  javac *.java
  ```

  2️⃣ Start the Server
  Run the server first (defaults to port 8080):
  ```bash
  java Server
  ```
  *(Optional: Specify custom port and host like `java Server 9000 127.0.0.1`).*

  3️⃣ Start a Client
  In a new terminal, run the client:
  ```bash
  java Client
  ```
  *(Optional: Specify custom port and host like `java Server 9000 127.0.0.1`).*

---

## 🧠 Engineering Design Highlights
  ✅ Object-Oriented Principles
  - Inheritance: Shared logic extracted into the abstract `NetworkNode` class.
  - Composition: `ClientHandler` HAS-A `CSVManager` and `DataValidator`.
  - Interfaces: `DataValidator` allows for flexible validation rule swapping.

  ✅ Concurrency Control
  - The `CSVManager` guarantees that data from concurrent clients won't interleave or corrupt the output file.

---

## ⚠️ Limitations of Current Version
  - Hardcoded maximum limit of 4 concurrent clients.
  - Data is saved to a local `.csv` file rather than a robust database.
  - Command-line interface only; no GUI.

---

## 🚀 Future Upgrade Path
To make the system more scalable:
  - Integrate a relational database (e.g., PostgreSQL or MySQL) replacing the CSV file.
  - Implement dynamic thread pooling to handle more than 4 clients.
  - Add a graphical user interface (GUI) for the client using JavaFX.

---

## 👨‍💻 Author

Ebrahim Abdul Raoof

[LinkedIn](https://www.linkedin.com/in/ebrahim-ar/)

[GitHub](https://github.com/EbrahimAR)

---

## 📜 License

This project is licensed under the MIT License. See [LICENSE](https://github.com/EbrahimAR/Smart-IoT-Home-Security/blob/main/LICENSE.txt) for details.

