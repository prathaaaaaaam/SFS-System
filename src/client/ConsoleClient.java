package client;

import common.*;
import server.EncryptionModule;

import javax.crypto.SecretKey;
import java.io.*;
import java.net.Socket;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.security.PrivateKey;
import java.util.*;

/**
 * Client Application - Console-based interface
 */
public class ConsoleClient {
    
    private static final String SERVER_HOST = "localhost";
    private static final int SERVER_PORT = 5555;
    
    private Socket socket;
    private ObjectOutputStream objectOut;
    private ObjectInputStream objectIn;
    private Scanner scanner;
    private User currentUser;
    private String privateKey;
    
    public ConsoleClient() {
        this.scanner = new Scanner(System.in);
    }
    
    /**
     * Connect to server
     */
    public boolean connect() {
        try {
            socket = new Socket(SERVER_HOST, SERVER_PORT);
            objectOut = new ObjectOutputStream(socket.getOutputStream());
            objectOut.flush();
            objectIn = new ObjectInputStream(socket.getInputStream());
            System.out.println("Connected to server successfully!\n");
            return true;
        } catch (IOException e) {
            System.err.println("Failed to connect to server: " + e.getMessage());
            return false;
        }
    }
    
    /**
     * Send request to server and receive response
     */
    private Protocol sendRequest(Protocol request) throws IOException, ClassNotFoundException {
        objectOut.writeObject(request);
        objectOut.flush();
        return (Protocol) objectIn.readObject();
    }
    
    /**
     * Start client application
     */
    public void start() {
        if (!connect()) {
            return;
        }
        
        displayWelcome();
        
        while (true) {
            if (currentUser == null) {
                showLoginMenu();
            } else {
                showMainMenu();
            }
        }
    }
    
    /**
     * Display welcome message
     */
    private void displayWelcome() {
        System.out.println("═══════════════════════════════════════════════════");
        System.out.println("   SECURE FILE SHARING SYSTEM - CLIENT");
        System.out.println("═══════════════════════════════════════════════════");
        System.out.println("  Features:");
        System.out.println("  • End-to-end encryption (AES-256 + RSA)");
        System.out.println("  • Self-destructing files");
        System.out.println("  • File integrity verification");
        System.out.println("  • Secure file sharing");
        System.out.println("═══════════════════════════════════════════════════\n");
    }
    
    /**
     * Show login menu
     */
    private void showLoginMenu() {
        System.out.println("\n--- Login Menu ---");
        System.out.println("1. Register");
        System.out.println("2. Login");
        System.out.println("3. Exit");
        System.out.print("Choose option: ");
        
        int choice = scanner.nextInt();
        scanner.nextLine(); // Consume newline
        
        switch (choice) {
            case 1:
                register();
                break;
            case 2:
                login();
                break;
            case 3:
                exit();
                break;
            default:
                System.out.println("Invalid option!");
        }
    }
    
    /**
     * Show main menu
     */
    private void showMainMenu() {
        System.out.println("\n--- Main Menu ---");
        System.out.println("Logged in as: " + currentUser.getUsername());
        System.out.println("1. Upload File");
        System.out.println("2. Download File");
        System.out.println("3. List My Files");
        System.out.println("4. Delete File");
        System.out.println("5. Logout");
        System.out.print("Choose option: ");
        
        int choice = scanner.nextInt();
        scanner.nextLine(); // Consume newline
        
        switch (choice) {
            case 1:
                uploadFile();
                break;
            case 2:
                downloadFile();
                break;
            case 3:
                listFiles();
                break;
            case 4:
                deleteFile();
                break;
            case 5:
                logout();
                break;
            default:
                System.out.println("Invalid option!");
        }
    }
    
    /**
     * Register new user
     */
    private void register() {
        try {
            System.out.print("Enter username: ");
            String username = scanner.nextLine();
            
            System.out.print("Enter password: ");
            String password = scanner.nextLine();
            
            Map<String, String> data = new HashMap<>();
            data.put("username", username);
            data.put("password", password);
            
            Protocol request = new Protocol(Protocol.REGISTER, data, null);
            Protocol response = sendRequest(request);
            
            if (Protocol.SUCCESS.equals(response.getCommand())) {
                @SuppressWarnings("unchecked")
                Map<String, String> keys = (Map<String, String>) response.getData();
                
                System.out.println("\n✓ " + response.getMessage());
                System.out.println("\n⚠️  IMPORTANT: Save your private key securely!");
                System.out.println("Private Key: " + keys.get("privateKey"));
                System.out.println("\nYou will need this key to decrypt your files.");
                System.out.println("Store it in a secure location!\n");
                
                // Option to save to file
                System.out.print("Save private key to file? (y/n): ");
                String save = scanner.nextLine();
                if (save.equalsIgnoreCase("y")) {
                    savePrivateKeyToFile(username, keys.get("privateKey"));
                }
            } else {
                System.out.println("✗ " + response.getMessage());
            }
        } catch (Exception e) {
            System.err.println("Registration error: " + e.getMessage());
        }
    }
    
    /**
     * Login user
     */
    private void login() {
        try {
            System.out.print("Enter username: ");
            String username = scanner.nextLine();
            
            System.out.print("Enter password: ");
            String password = scanner.nextLine();
            
            System.out.print("Enter private key (or file path): ");
            String keyInput = scanner.nextLine();
            
            // Check if it's a file path
            if (keyInput.endsWith(".key")) {
                keyInput = new String(Files.readAllBytes(Paths.get(keyInput))).trim();
            }
            
            Map<String, String> data = new HashMap<>();
            data.put("username", username);
            data.put("password", password);
            
            Protocol request = new Protocol(Protocol.LOGIN, data, null);
            Protocol response = sendRequest(request);
            
            if (Protocol.SUCCESS.equals(response.getCommand())) {
                currentUser = (User) response.getData();
                privateKey = keyInput;
                System.out.println("\n✓ Login successful! Welcome, " + currentUser.getUsername());
            } else {
                System.out.println("✗ " + response.getMessage());
            }
        } catch (Exception e) {
            System.err.println("Login error: " + e.getMessage());
        }
    }
    
    /**
     * Upload file
     */
    private void uploadFile() {
        try {
            System.out.print("Enter file path to upload: ");
            String filePath = scanner.nextLine();
            
            File file = new File(filePath);
            if (!file.exists()) {
                System.out.println("✗ File not found!");
                return;
            }
            
            System.out.print("Set expiry time in hours (0 for no expiry): ");
            int expiryHours = scanner.nextInt();
            
            System.out.print("Set max download count (-1 for unlimited): ");
            int maxDownloads = scanner.nextInt();
            scanner.nextLine(); // Consume newline
            
            // Read file data
            byte[] fileData = Files.readAllBytes(file.toPath());
            
            Map<String, Object> data = new HashMap<>();
            data.put("fileName", file.getName());
            data.put("fileData", fileData);
            data.put("expiryHours", expiryHours > 0 ? expiryHours : null);
            data.put("maxDownloads", maxDownloads);
            
            System.out.println("Uploading file...");
            Protocol request = new Protocol(Protocol.UPLOAD, data, null);
            Protocol response = sendRequest(request);
            
            if (Protocol.SUCCESS.equals(response.getCommand())) {
                FileMetadata metadata = (FileMetadata) response.getData();
                System.out.println("\n✓ File uploaded successfully!");
                System.out.println("File ID: " + metadata.getFileId());
                if (metadata.getExpiryTime() != null) {
                    System.out.println("Expires at: " + metadata.getExpiryTime());
                }
                if (metadata.getMaxDownloads() != -1) {
                    System.out.println("Max downloads: " + metadata.getMaxDownloads());
                }
                System.out.println("\n🔑 YOUR DOWNLOAD ACCESS KEY (save this!):");
                System.out.println("   " + metadata.getOwnerAccessKey());
                System.out.println("   You and anyone you share this file with will need this key to download.");
            } else {
                System.out.println("✗ Upload failed: " + response.getMessage());
            }
        } catch (Exception e) {
            System.err.println("Upload error: " + e.getMessage());
        }
    }
    
    private void downloadFile() {
        try {
            System.out.print("Enter access key: ");
            String accessKey = scanner.nextLine().trim();

            Protocol request = new Protocol(Protocol.DOWNLOAD, accessKey, null);
            Protocol response = sendRequest(request);
            
            if (Protocol.SUCCESS.equals(response.getCommand())) {
                @SuppressWarnings("unchecked")
                Map<String, Object> data = (Map<String, Object>) response.getData();
                byte[] encryptedData = (byte[]) data.get("fileData");
                String fileName = (String) data.get("fileName");
                String rawAesKey = (String) data.get("rawAesKey");
                
                // Decrypt file using raw AES key — works for both owner and shared users
                System.out.println("Decrypting file...");
                byte[] aesKeyBytes = java.util.Base64.getDecoder().decode(rawAesKey);
                SecretKey aesKey = new javax.crypto.spec.SecretKeySpec(aesKeyBytes, "AES");
                byte[] decryptedData = EncryptionModule.decryptAES(encryptedData, aesKey);
                
                // Save file
                System.out.print("Enter download location (directory): ");
                String downloadPath = scanner.nextLine();
                String fullPath = downloadPath + File.separator + fileName;
                
                try (FileOutputStream fos = new FileOutputStream(fullPath)) {
                    fos.write(decryptedData);
                }
                
                System.out.println("\n✓ File downloaded and decrypted successfully!");
                System.out.println("Saved to: " + fullPath);
            } else if (Protocol.FILE_EXPIRED.equals(response.getCommand())) {
                System.out.println("✗ " + response.getMessage());
            } else if (Protocol.DOWNLOAD_LIMIT_REACHED.equals(response.getCommand())) {
                System.out.println("✗ " + response.getMessage());
            } else {
                System.out.println("✗ Download failed: " + response.getMessage());
            }
        } catch (Exception e) {
            System.err.println("Download error: " + e.getMessage());
            e.printStackTrace();
        }
    }
    
    /**
     * List files
     */
    private void listFiles() {
        try {
            Protocol request = new Protocol(Protocol.LIST_FILES, null, null);
            Protocol response = sendRequest(request);
            
            if (Protocol.SUCCESS.equals(response.getCommand())) {
                @SuppressWarnings("unchecked")
                Map<String, List<FileMetadata>> data = (Map<String, List<FileMetadata>>) response.getData();
                
                List<FileMetadata> ownedFiles = data.get("ownedFiles");
                List<FileMetadata> sharedFiles = data.get("sharedFiles");
                
                System.out.println("\n--- Your Files ---");
                if (ownedFiles.isEmpty()) {
                    System.out.println("No files uploaded yet.");
                } else {
                    System.out.println("ID  | File Name                  | Downloads  | Expiry");
                    System.out.println("----|-----------------------------|------------|--------");
                    for (FileMetadata file : ownedFiles) {
                        String downloads = file.getMaxDownloads() == -1 ? 
                            file.getDownloadCount() + "/∞" : 
                            file.getDownloadCount() + "/" + file.getMaxDownloads();
                        String expiry = file.getExpiryTime() != null ? 
                            file.getExpiryTime().toString() : "Never";
                        
                        System.out.printf("%-4d| %-28s| %-11s| %s%n", 
                            file.getFileId(), file.getFileName(), downloads, expiry);
                    }
                }
                
                if (!sharedFiles.isEmpty()) {
                    System.out.println("\n--- Shared With You ---");
                    for (FileMetadata file : sharedFiles) {
                        System.out.println("ID: " + file.getFileId() + " | " + file.getFileName());
                    }
                }
            } else {
                System.out.println("✗ Failed to list files: " + response.getMessage());
            }
        } catch (Exception e) {
            System.err.println("List files error: " + e.getMessage());
        }
    }
    
    /**
     * Delete file
     */
    private void deleteFile() {
        try {
            System.out.print("Enter file ID to delete: ");
            int fileId = scanner.nextInt();
            scanner.nextLine(); // Consume newline
            
            System.out.print("Are you sure? (y/n): ");
            String confirm = scanner.nextLine();
            
            if (!confirm.equalsIgnoreCase("y")) {
                System.out.println("Delete cancelled.");
                return;
            }
            
            Protocol request = new Protocol(Protocol.DELETE_FILE, fileId, null);
            Protocol response = sendRequest(request);
            
            if (Protocol.SUCCESS.equals(response.getCommand())) {
                System.out.println("\n✓ File deleted successfully!");
            } else {
                System.out.println("✗ Delete failed: " + response.getMessage());
            }
        } catch (Exception e) {
            System.err.println("Delete error: " + e.getMessage());
        }
    }
    
    /**
     * Logout
     */
    private void logout() {
        try {
            Protocol request = new Protocol(Protocol.LOGOUT, null, null);
            Protocol response = sendRequest(request);
            
            currentUser = null;
            privateKey = null;
            System.out.println("\n✓ Logged out successfully!");
        } catch (Exception e) {
            System.err.println("Logout error: " + e.getMessage());
        }
    }
    
    /**
     * Save private key to file
     */
    private void savePrivateKeyToFile(String username, String privateKey) {
        try {
            String fileName = username + "_private.key";
            try (FileWriter writer = new FileWriter(fileName)) {
                writer.write(privateKey);
            }
            System.out.println("Private key saved to: " + fileName);
        } catch (IOException e) {
            System.err.println("Error saving key: " + e.getMessage());
        }
    }
    
    /**
     * Exit application
     */
    private void exit() {
        try {
            if (socket != null && !socket.isClosed()) {
                socket.close();
            }
            System.out.println("Goodbye!");
            System.exit(0);
        } catch (IOException e) {
            System.err.println("Error closing connection: " + e.getMessage());
        }
    }
    
    /**
     * Main method
     */
    public static void main(String[] args) {
        ConsoleClient client = new ConsoleClient();
        client.start();
    }
}
