package server;

import common.*;
import database.DatabaseManager;

import java.io.*;
import java.net.Socket;
import java.security.KeyPair;
import java.security.PrivateKey;
import java.security.PublicKey;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * Client Handler - Handles individual client connections
 */
public class ClientHandler implements Runnable {
    
    private Socket clientSocket;
    private ObjectInputStream objectIn;
    private ObjectOutputStream objectOut;
    private DatabaseManager dbManager;
    private FileManager fileManager;
    private HoneypotModule honeypot;
    private User currentUser;
    private String clientIP;
    private Map<String, Integer> failedAttempts;
    
    public ClientHandler(Socket socket, DatabaseManager dbManager, 
                        FileManager fileManager, HoneypotModule honeypot) {
        this.clientSocket = socket;
        this.dbManager = dbManager;
        this.fileManager = fileManager;
        this.honeypot = honeypot;
        this.clientIP = socket.getInetAddress().getHostAddress();
        this.failedAttempts = new HashMap<>();
        
        try {
            this.objectOut = new ObjectOutputStream(socket.getOutputStream());
            this.objectOut.flush();
            this.objectIn = new ObjectInputStream(socket.getInputStream());
        } catch (IOException e) {
            System.err.println("Error setting up client handler: " + e.getMessage());
        }
    }
    
    @Override
    public void run() {
        System.out.println("Client connected from: " + clientIP);
        
        try {
            while (true) {
                Protocol request = (Protocol) objectIn.readObject();
                Protocol response = processRequest(request);
                objectOut.writeObject(response);
                objectOut.flush();
                
                if (Protocol.LOGOUT.equals(request.getCommand())) {
                    break;
                }
            }
        } catch (Exception e) {
            System.err.println("Client handler error: " + e.getMessage());
        } finally {
            closeConnection();
        }
    }
    
    /**
     * Process client request
     */
    private Protocol processRequest(Protocol request) {
        String command = request.getCommand();
        
        try {
            switch (command) {
                case Protocol.REGISTER:
                    return handleRegister(request);
                case Protocol.LOGIN:
                    return handleLogin(request);
                case Protocol.UPLOAD:
                    return handleUpload(request);
                case Protocol.DOWNLOAD:
                    return handleDownload(request);
                case Protocol.LIST_FILES:
                    return handleListFiles(request);
                case Protocol.SHARE_FILE:
                    return handleShareFile(request);
                case Protocol.DELETE_FILE:
                    return handleDeleteFile(request);
                case Protocol.LOGOUT:
                    return handleLogout(request);
                default:
                    return new Protocol(Protocol.FAILURE, null, "Unknown command");
            }
        } catch (Exception e) {
            e.printStackTrace();
            return new Protocol(Protocol.FAILURE, null, "Error: " + e.getMessage());
        }
    }
    
    /**
     * Handle user registration
     */
    private Protocol handleRegister(Protocol request) {
        try {
            @SuppressWarnings("unchecked")
            Map<String, String> data = (Map<String, String>) request.getData();
            String username = data.get("username");
            String password = data.get("password");
            
            // Generate RSA key pair for user
            KeyPair keyPair = EncryptionModule.generateRSAKeyPair();
            String publicKeyStr = EncryptionModule.publicKeyToString(keyPair.getPublic());
            String privateKeyStr = EncryptionModule.privateKeyToString(keyPair.getPrivate());
            
            // Hash password
            String passwordHash = EncryptionModule.hashPassword(password);
            
            // Register user
            boolean success = dbManager.registerUser(username, passwordHash, publicKeyStr);
            
            if (success) {
                dbManager.logSecurityEvent(null, "USER_REGISTERED: " + username, clientIP);
                
                Map<String, String> responseData = new HashMap<>();
                responseData.put("publicKey", publicKeyStr);
                responseData.put("privateKey", privateKeyStr);
                
                return new Protocol(Protocol.SUCCESS, responseData, 
                                  "Registration successful. Please save your private key securely!");
            } else {
                return new Protocol(Protocol.FAILURE, null, "Username already exists");
            }
        } catch (Exception e) {
            return new Protocol(Protocol.FAILURE, null, "Registration failed: " + e.getMessage());
        }
    }
    
    /**
     * Handle user login
     */
    private Protocol handleLogin(Protocol request) {
        try {
            @SuppressWarnings("unchecked")
            Map<String, String> data = (Map<String, String>) request.getData();
            String username = data.get("username");
            String password = data.get("password");
            
            String passwordHash = EncryptionModule.hashPassword(password);
            User user = dbManager.authenticateUser(username, passwordHash);
            
            if (user != null) {
                currentUser = user;
                failedAttempts.put(clientIP, 0);
                dbManager.logSecurityEvent(user.getUserId(), "LOGIN_SUCCESS", clientIP);
                
                return new Protocol(Protocol.SUCCESS, user, "Login successful");
            } else {
                // Track failed attempts
                int attempts = failedAttempts.getOrDefault(clientIP, 0) + 1;
                failedAttempts.put(clientIP, attempts);
                
                dbManager.logSecurityEvent(null, "LOGIN_FAILED: " + username, clientIP);
                
                // Trigger honeypot if suspicious
                if (honeypot.shouldTriggerHoneypot(clientIP, attempts)) {
                    System.out.println("Triggering honeypot for IP: " + clientIP);
                }
                
                return new Protocol(Protocol.FAILURE, null, "Invalid credentials");
            }
        } catch (Exception e) {
            return new Protocol(Protocol.FAILURE, null, "Login failed: " + e.getMessage());
        }
    }
    
    /**
     * Handle file upload
     */
    private Protocol handleUpload(Protocol request) {
        if (currentUser == null) {
            return new Protocol(Protocol.UNAUTHORIZED, null, "Please login first");
        }
        
        try {
            @SuppressWarnings("unchecked")
            Map<String, Object> data = (Map<String, Object>) request.getData();
            String fileName = (String) data.get("fileName");
            byte[] fileData = (byte[]) data.get("fileData");
            Integer expiryHours = (Integer) data.get("expiryHours");
            Integer maxDownloads = (Integer) data.get("maxDownloads");
            
            LocalDateTime expiryTime = null;
            if (expiryHours != null && expiryHours > 0) {
                expiryTime = LocalDateTime.now().plusHours(expiryHours);
            }
            if (maxDownloads == null) maxDownloads = -1;
            
            PublicKey publicKey = EncryptionModule.stringToPublicKey(currentUser.getPublicKey());
            
            // Generate access key BEFORE saving so it's stored in one INSERT
            String ownerAccessKey = UUID.randomUUID().toString();
            
            FileMetadata metadata = fileManager.uploadFile(fileName, fileData,
                    currentUser.getUserId(), expiryTime, maxDownloads, publicKey, ownerAccessKey);
            
            dbManager.logSecurityEvent(currentUser.getUserId(),
                    "FILE_UPLOADED: " + maskFileName(fileName), clientIP);
            
            return new Protocol(Protocol.SUCCESS, metadata, "File uploaded successfully");
        } catch (Exception e) {
            e.printStackTrace();
            return new Protocol(Protocol.FAILURE, null, "Upload failed: " + e.getMessage());
        }
    }
    
    /**
     * Handle file download — only access key needed, no file ID
     */
    private Protocol handleDownload(Protocol request) {
        if (currentUser == null) {
            return new Protocol(Protocol.UNAUTHORIZED, null, "Please login first");
        }

        try {
            String accessKey = (String) request.getData();

            if (accessKey == null || accessKey.trim().isEmpty()) {
                return new Protocol(Protocol.UNAUTHORIZED, null, "Access key is required");
            }

            // Look up the file purely by access key
            FileMetadata metadata = dbManager.getFileByAccessKey(accessKey.trim());

            if (metadata == null) {
                return new Protocol(Protocol.UNAUTHORIZED, null, "Invalid access key");
            }

            int fileId = metadata.getFileId();

            // Honeypot check
            if (honeypot.isDecoyFile(fileId)) {
                honeypot.handleDecoyAccess(fileId, currentUser.getUserId(), clientIP);
                byte[] fakeData = honeypot.generateFakeFileContent(fileId);
                Map<String, Object> fakeResponse = new HashMap<>();
                fakeResponse.put("fileData", fakeData);
                fakeResponse.put("fileName", "de*****y.file");
                return new Protocol(Protocol.SUCCESS, fakeResponse, "File downloaded");
            }

            // Download file
            byte[] encryptedData = fileManager.downloadFile(fileId, currentUser.getUserId());

            Map<String, Object> responseData = new HashMap<>();
            responseData.put("fileData", encryptedData);
            responseData.put("fileName", metadata.getFileName());
            responseData.put("encryptedKey", metadata.getEncryptedKey());
            responseData.put("rawAesKey", metadata.getRawAesKey());

            dbManager.logSecurityEvent(currentUser.getUserId(),
                    "FILE_DOWNLOADED: " + maskFileName(metadata.getFileName()), clientIP);

            return new Protocol(Protocol.SUCCESS, responseData, "File downloaded successfully");

        } catch (Exception e) {
            String message = e.getMessage();
            if ("FILE_EXPIRED".equals(message)) {
                return new Protocol(Protocol.FILE_EXPIRED, null, "File has expired and been deleted");
            } else if ("DOWNLOAD_LIMIT_REACHED".equals(message)) {
                return new Protocol(Protocol.DOWNLOAD_LIMIT_REACHED, null,
                        "File has reached download limit and been deleted");
            }
            return new Protocol(Protocol.FAILURE, null, "Download failed: " + message);
        }
    }
    
    /**
     * Handle list files request
     */
    private Protocol handleListFiles(Protocol request) {
        if (currentUser == null) {
            return new Protocol(Protocol.UNAUTHORIZED, null, "Please login first");
        }
        
        try {
            // Check if user behavior is suspicious - show honeypot files
            int attempts = failedAttempts.getOrDefault(clientIP, 0);
            if (honeypot.detectSuspiciousBehavior(currentUser.getUserId(), attempts)) {
                List<FileMetadata> decoys = honeypot.getDecoyFiles();
                return new Protocol(Protocol.SUCCESS, decoys, 
                                  "Files retrieved (honeypot active)");
            }
            
            List<FileMetadata> files = dbManager.listUserFiles(currentUser.getUserId());
            List<FileMetadata> sharedFiles = dbManager.listSharedFiles(currentUser.getUserId());
            
            Map<String, List<FileMetadata>> responseData = new HashMap<>();
            responseData.put("ownedFiles", files);
            responseData.put("sharedFiles", sharedFiles);
            
            return new Protocol(Protocol.SUCCESS, responseData, "Files retrieved successfully");
        } catch (Exception e) {
            return new Protocol(Protocol.FAILURE, null, "Failed to list files: " + e.getMessage());
        }
    }
    
    /**
     * Handle share file request
     */
    private Protocol handleShareFile(Protocol request) {
        if (currentUser == null) {
            return new Protocol(Protocol.UNAUTHORIZED, null, "Please login first");
        }
        
        try {
            @SuppressWarnings("unchecked")
            Map<String, Integer> data = (Map<String, Integer>) request.getData();
            int fileId = data.get("fileId");
            int shareWithUserId = data.get("shareWithUserId");
            
            // Only the file owner can share it
            FileMetadata metadata = fileManager.getFileMetadata(fileId);
            if (metadata == null) {
                return new Protocol(Protocol.FAILURE, null, "File not found");
            }
            if (metadata.getOwnerId() != currentUser.getUserId()) {
                return new Protocol(Protocol.UNAUTHORIZED, null, "Only the file owner can share it");
            }
            
            // Generate unique access key for the recipient
            String shareAccessKey = UUID.randomUUID().toString();
            
            boolean success = dbManager.shareFile(fileId, shareWithUserId, shareAccessKey);
            
            if (success) {
                dbManager.logSecurityEvent(currentUser.getUserId(), 
                                          "FILE_SHARED: " + maskFileName(metadata.getFileName()) +
                                          " with user " + shareWithUserId, clientIP);
                
                Map<String, String> responseData = new HashMap<>();
                responseData.put("shareAccessKey", shareAccessKey);
                
                return new Protocol(Protocol.SUCCESS, responseData,
                        "File shared successfully. Give the recipient this access key: " + shareAccessKey);
            } else {
                return new Protocol(Protocol.FAILURE, null, "Failed to share file");
            }
        } catch (Exception e) {
            return new Protocol(Protocol.FAILURE, null, "Share failed: " + e.getMessage());
        }
    }
    
    /**
     * Handle delete file request
     */
    private Protocol handleDeleteFile(Protocol request) {
        if (currentUser == null) {
            return new Protocol(Protocol.UNAUTHORIZED, null, "Please login first");
        }
        
        try {
            Integer fileId = (Integer) request.getData();
            FileMetadata metadata = fileManager.getFileMetadata(fileId);
            
            if (metadata == null) {
                return new Protocol(Protocol.FAILURE, null, "File not found");
            }
            
            if (metadata.getOwnerId() != currentUser.getUserId()) {
                return new Protocol(Protocol.UNAUTHORIZED, null, 
                                  "You don't have permission to delete this file");
            }
            
            fileManager.deleteFile(fileId);
            dbManager.logSecurityEvent(currentUser.getUserId(), 
                                      "FILE_DELETED: " + maskFileName(metadata.getFileName()), clientIP);
            
            return new Protocol(Protocol.SUCCESS, null, "File deleted successfully");
        } catch (Exception e) {
            return new Protocol(Protocol.FAILURE, null, "Delete failed: " + e.getMessage());
        }
    }
    
    /**
     * Handle logout request
     */
    private Protocol handleLogout(Protocol request) {
        if (currentUser != null) {
            dbManager.logSecurityEvent(currentUser.getUserId(), "LOGOUT", clientIP);
            System.out.println("User " + currentUser.getUsername() + " logged out");
            currentUser = null;
        }
        return new Protocol(Protocol.SUCCESS, null, "Logged out successfully");
    }
    
    /**
     * Close connection
     */
    private void closeConnection() {
        try {
            if (objectIn != null) objectIn.close();
            if (objectOut != null) objectOut.close();
            if (clientSocket != null) clientSocket.close();
            System.out.println("Client disconnected: " + clientIP);
        } catch (IOException e) {
            System.err.println("Error closing connection: " + e.getMessage());
        }
    }
    
    /**
     * Mask a filename for logs/display.
     * e.g. "prathamsorte.pdf" -> "pr*****te.file"
     * The extension is always replaced with ".file" to hide file type.
     */
    public static String maskFileName(String fileName) {
        if (fileName == null || fileName.isEmpty()) return "*****.file";
        int dotIndex = fileName.lastIndexOf('.');
        String baseName = dotIndex >= 0 ? fileName.substring(0, dotIndex) : fileName;
        String masked;
        if (baseName.length() <= 2) {
            masked = baseName.charAt(0) + "*****";
        } else if (baseName.length() <= 4) {
            masked = baseName.substring(0, 1) + "*****" + baseName.charAt(baseName.length() - 1);
        } else {
            masked = baseName.substring(0, 2) + "*****" + baseName.substring(baseName.length() - 2);
        }
        return masked + ".file";
    }
}
