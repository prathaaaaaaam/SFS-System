package server;

import database.DatabaseManager;

import java.io.IOException;
import java.net.ServerSocket;
import java.net.Socket;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * Main Server class - Handles client connections
 */
public class Server {
    
    private static final int PORT = 5555;
    private static final int THREAD_POOL_SIZE = 10;
    
    private ServerSocket serverSocket;
    private ExecutorService threadPool;
    private DatabaseManager dbManager;
    private FileManager fileManager;
    private HoneypotModule honeypot;
    private boolean running;
    private LogCallback logCallback;
    
    public Server() {
        this.dbManager = new DatabaseManager();
        this.fileManager = new FileManager(dbManager);
        this.honeypot = new HoneypotModule(dbManager);
        this.threadPool = Executors.newFixedThreadPool(THREAD_POOL_SIZE);
        this.running = false;
    }
    
    public interface LogCallback {
        void log(String message);
    }
    
    public void setLogCallback(LogCallback callback) {
        this.logCallback = callback;
    }
    
    private void log(String message) {
        if (logCallback != null) {
            logCallback.log(message);
        } else {
            System.out.println(message);
        }
    }
    
    /**
     * Start the server
     */
    public void start() {
        try {
            serverSocket = new ServerSocket(PORT);
            running = true;
            
            log("═══════════════════════════════════════════════════");
            log("   SECURE FILE SHARING SERVER");
            log("═══════════════════════════════════════════════════");
            log("Server started on port: " + PORT);
            log("Security features enabled:");
            log("  ✓ AES-256 Encryption");
            log("  ✓ RSA Key Exchange");
            log("  ✓ File Integrity Verification (SHA-256)");
            log("  ✓ Self-Destructing Files");
            log("  ✓ Honeypot Security");
            log("═══════════════════════════════════════════════════");
            log("Waiting for clients...\n");
            
            // Start cleanup task for expired files
            startCleanupTask();
            
            while (running) {
                try {
                    Socket clientSocket = serverSocket.accept();
                    ClientHandler handler = new ClientHandler(clientSocket, dbManager, 
                                                             fileManager, honeypot);
                    threadPool.execute(handler);
                } catch (IOException e) {
                    if (running) {
                        log("Error accepting client: " + e.getMessage());
                    }
                }
            }
        } catch (IOException e) {
            log("Server error: " + e.getMessage());
        } finally {
            shutdown();
        }
    }
    
    /**
     * Start periodic cleanup task for expired files
     */
    private void startCleanupTask() {
        Thread cleanupThread = new Thread(() -> {
            while (running) {
                try {
                    Thread.sleep(3600000); // Run every hour
                    fileManager.cleanupExpiredFiles();
                } catch (InterruptedException e) {
                    break;
                }
            }
        });
        cleanupThread.setDaemon(true);
        cleanupThread.start();
    }
    
    /**
     * Shutdown the server
     */
    public void shutdown() {
        running = false;
        try {
            if (serverSocket != null && !serverSocket.isClosed()) {
                serverSocket.close();
            }
            threadPool.shutdown();
            dbManager.close();
            System.out.println("Server shut down successfully");
        } catch (IOException e) {
            System.err.println("Error during shutdown: " + e.getMessage());
        }
    }
    
    /**
     * Main method
     */
    public static void main(String[] args) {
        Server server = new Server();
        
        // Add shutdown hook
        Runtime.getRuntime().addShutdownHook(new Thread(() -> {
            System.out.println("\nShutting down server...");
            server.shutdown();
        }));
        
        server.start();
    }
}
