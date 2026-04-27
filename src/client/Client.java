package client;

import common.*;
import server.EncryptionModule;

import javax.crypto.SecretKey;
import java.io.*;
import java.net.Socket;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.security.PrivateKey;
import java.security.PublicKey;
import java.time.LocalDateTime;
import java.util.*;

/**
 * Client class for programmatic access (used by GUI and Console)
 */
public class Client {
    
    private String serverHost;
    private int serverPort;
    private Socket socket;
    private ObjectOutputStream objectOut;
    private ObjectInputStream objectIn;
    
    public Client(String serverHost, int serverPort) {
        this.serverHost = serverHost;
        this.serverPort = serverPort;
    }
    
    /**
     * Connect to server
     */
    public boolean connect() {
        try {
            socket = new Socket(serverHost, serverPort);
            objectOut = new ObjectOutputStream(socket.getOutputStream());
            objectOut.flush();
            objectIn = new ObjectInputStream(socket.getInputStream());
            return true;
        } catch (IOException e) {
            System.err.println("Failed to connect: " + e.getMessage());
            return false;
        }
    }
    
    /**
     * Check if connected
     */
    public boolean isConnected() {
        return socket != null && socket.isConnected() && !socket.isClosed();
    }
    
    /**
     * Disconnect from server
     */
    public void disconnect() throws IOException {
        if (objectIn != null) objectIn.close();
        if (objectOut != null) objectOut.close();
        if (socket != null) socket.close();
    }
    
    /**
     * Send request and receive response
     */
    private Protocol sendRequest(Protocol request) throws IOException, ClassNotFoundException {
        objectOut.writeObject(request);
        objectOut.flush();
        return (Protocol) objectIn.readObject();
    }
    
    /**
     * Register new user
     */
    public Map<String, String> register(String username, String password) throws Exception {
        Map<String, String> data = new HashMap<>();
        data.put("username", username);
        data.put("password", password);
        
        Protocol request = new Protocol(Protocol.REGISTER, data, null);
        Protocol response = sendRequest(request);
        
        if (Protocol.SUCCESS.equals(response.getCommand())) {
            @SuppressWarnings("unchecked")
            Map<String, String> keys = (Map<String, String>) response.getData();
            return keys;
        }
        return null;
    }
    
    /**
     * Login user
     */
    public User login(String username, String password, String privateKey) throws Exception {
        Map<String, String> data = new HashMap<>();
        data.put("username", username);
        data.put("password", password);
        
        Protocol request = new Protocol(Protocol.LOGIN, data, null);
        Protocol response = sendRequest(request);
        
        if (Protocol.SUCCESS.equals(response.getCommand())) {
            return (User) response.getData();
        }
        return null;
    }
    
    /**
     * Upload file
     */
    public FileMetadata uploadFile(File file, int expiryHours, int maxDownloads, 
                                   User user, String privateKeyStr) throws Exception {
        byte[] fileData = Files.readAllBytes(file.toPath());
        
        Map<String, Object> data = new HashMap<>();
        data.put("fileName", file.getName());
        data.put("fileData", fileData);
        data.put("expiryHours", expiryHours > 0 ? expiryHours : null);
        data.put("maxDownloads", maxDownloads);
        
        Protocol request = new Protocol(Protocol.UPLOAD, data, null);
        Protocol response = sendRequest(request);
        
        if (Protocol.SUCCESS.equals(response.getCommand())) {
            return (FileMetadata) response.getData();
        }
        return null;
    }
    
    /**
     * Download file — only access key needed
     */
    public String downloadFile(String accessKey, String downloadPath, String privateKeyStr) throws Exception {
        Protocol request = new Protocol(Protocol.DOWNLOAD, accessKey.trim(), null);
        Protocol response = sendRequest(request);
        
        if (Protocol.SUCCESS.equals(response.getCommand())) {
            @SuppressWarnings("unchecked")
            Map<String, Object> data = (Map<String, Object>) response.getData();
            byte[] encryptedData = (byte[]) data.get("fileData");
            String fileName = (String) data.get("fileName");
            String rawAesKey = (String) data.get("rawAesKey");
            
            // Decrypt file using raw AES key — works for both owner and shared users
            byte[] aesKeyBytes = java.util.Base64.getDecoder().decode(rawAesKey);
            javax.crypto.SecretKey aesKey = new javax.crypto.spec.SecretKeySpec(aesKeyBytes, "AES");
            byte[] decryptedData = EncryptionModule.decryptAES(encryptedData, aesKey);
            
            // Save file
            String fullPath = downloadPath + File.separator + fileName;
            try (FileOutputStream fos = new FileOutputStream(fullPath)) {
                fos.write(decryptedData);
            }
            
            return fullPath;
        } else if (Protocol.FILE_EXPIRED.equals(response.getCommand())) {
            throw new Exception("FILE_EXPIRED: " + response.getMessage());
        } else if (Protocol.DOWNLOAD_LIMIT_REACHED.equals(response.getCommand())) {
            throw new Exception("DOWNLOAD_LIMIT_REACHED: " + response.getMessage());
        } else {
            throw new Exception(response.getMessage());
        }
    }
    
    /**
     * List files
     */
    public List<FileMetadata> listFiles() throws Exception {
        Protocol request = new Protocol(Protocol.LIST_FILES, null, null);
        Protocol response = sendRequest(request);
        
        if (Protocol.SUCCESS.equals(response.getCommand())) {
            @SuppressWarnings("unchecked")
            Map<String, List<FileMetadata>> data = (Map<String, List<FileMetadata>>) response.getData();
            
            List<FileMetadata> allFiles = new ArrayList<>();
            allFiles.addAll(data.get("ownedFiles"));
            if (data.get("sharedFiles") != null) {
                allFiles.addAll(data.get("sharedFiles"));
            }
            return allFiles;
        }
        return null;
    }
    
    /**
     * Delete file
     */
    public boolean deleteFile(int fileId) throws Exception {
        Protocol request = new Protocol(Protocol.DELETE_FILE, fileId, null);
        Protocol response = sendRequest(request);
        
        return Protocol.SUCCESS.equals(response.getCommand());
    }
    
    /**
     * Logout
     */
    public void logout() throws Exception {
        Protocol request = new Protocol(Protocol.LOGOUT, null, null);
        sendRequest(request);
    }
}
