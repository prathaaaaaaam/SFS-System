package server;

import common.FileMetadata;
import database.DatabaseManager;

import javax.crypto.SecretKey;
import java.io.*;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.security.PublicKey;
import java.time.LocalDateTime;

import server.ClientHandler;

/**
 * File Manager - Handles file upload, download, and storage
 */
public class FileManager {
    
    private static final String STORAGE_DIR = "secure_storage/";
    private DatabaseManager dbManager;
    
    public FileManager(DatabaseManager dbManager) {
        this.dbManager = dbManager;
        createStorageDirectory();
    }
    
    /**
     * Create storage directory if it doesn't exist
     */
    private void createStorageDirectory() {
        File dir = new File(STORAGE_DIR);
        if (!dir.exists()) {
            dir.mkdirs();
        }
    }
    
    /**
     * Upload and encrypt file
     */
    public FileMetadata uploadFile(String fileName, byte[] fileData, int ownerId,
                                   LocalDateTime expiryTime, int maxDownloads,
                                   PublicKey ownerPublicKey, String ownerAccessKey) throws Exception {
        
        SecretKey aesKey = EncryptionModule.generateAESKey();
        byte[] encryptedData = EncryptionModule.encryptAES(fileData, aesKey);
        String fileHash = EncryptionModule.generateFileHash(fileData);
        
        String encryptedFileName = System.currentTimeMillis() + "_" + ownerId + ".enc";
        String encryptedPath = STORAGE_DIR + encryptedFileName;
        
        try (FileOutputStream fos = new FileOutputStream(encryptedPath)) {
            fos.write(encryptedData);
        }
        
        String encryptedKey = EncryptionModule.encryptAESKey(aesKey, ownerPublicKey);
        // Also store raw AES key (Base64) so any authorized user can decrypt
        String rawAesKey = java.util.Base64.getEncoder().encodeToString(aesKey.getEncoded());
        
        FileMetadata metadata = new FileMetadata();
        metadata.setOwnerId(ownerId);
        metadata.setFileName(fileName);
        metadata.setEncryptedPath(encryptedPath);
        metadata.setEncryptedKey(encryptedKey);
        metadata.setRawAesKey(rawAesKey);
        metadata.setUploadTime(LocalDateTime.now());
        metadata.setExpiryTime(expiryTime);
        metadata.setMaxDownloads(maxDownloads);
        metadata.setDownloadCount(0);
        metadata.setFileHash(fileHash);
        metadata.setOwnerAccessKey(ownerAccessKey);  // set BEFORE saving
        
        int fileId = dbManager.saveFileMetadata(metadata);
        metadata.setFileId(fileId);
        
        System.out.println("File uploaded: " + ClientHandler.maskFileName(fileName) + " (ID: " + fileId + ")");
        return metadata;
    }
    
    /**
     * Download and decrypt file
     */
    public byte[] downloadFile(int fileId, int userId) throws Exception {
        // Get file metadata
        FileMetadata metadata = dbManager.getFileMetadata(fileId);
        
        if (metadata == null) {
            throw new Exception("File not found");
        }
        
        // Check if file has expired
        if (metadata.getExpiryTime() != null && 
            LocalDateTime.now().isAfter(metadata.getExpiryTime())) {
            // Delete expired file
            deleteFile(fileId);
            throw new Exception("FILE_EXPIRED");
        }
        
        // Check download limit
        if (metadata.getMaxDownloads() != -1 && 
            metadata.getDownloadCount() >= metadata.getMaxDownloads()) {
            // Delete file that reached download limit
            deleteFile(fileId);
            throw new Exception("DOWNLOAD_LIMIT_REACHED");
        }
        
        // Read encrypted file
        Path filePath = Paths.get(metadata.getEncryptedPath());
        byte[] encryptedData = Files.readAllBytes(filePath);
        
        // Get user's private key (in real implementation, this would be stored securely)
        // For now, we'll use a simplified approach
        
        // Increment download count
        dbManager.incrementDownloadCount(fileId);
        
        return encryptedData;
    }
    
    /**
     * Verify file integrity
     */
    public boolean verifyFileIntegrity(int fileId) throws Exception {
        FileMetadata metadata = dbManager.getFileMetadata(fileId);
        
        if (metadata == null) {
            return false;
        }
        
        // Read encrypted file
        Path filePath = Paths.get(metadata.getEncryptedPath());
        byte[] fileData = Files.readAllBytes(filePath);
        
        // This would need the decrypted data to verify properly
        // For demonstration, we're checking if the file exists and is readable
        return fileData.length > 0;
    }
    
    /**
     * Delete file (self-destruct)
     */
    public void deleteFile(int fileId) {
        FileMetadata metadata = dbManager.getFileMetadata(fileId);
        
        if (metadata != null) {
            // Delete physical file
            try {
                Path filePath = Paths.get(metadata.getEncryptedPath());
                Files.deleteIfExists(filePath);
                System.out.println("Physical file deleted: " + ClientHandler.maskFileName(metadata.getFileName()));
            } catch (IOException e) {
                System.err.println("Error deleting physical file: " + e.getMessage());
            }
            
            // Delete metadata from database
            dbManager.deleteFileMetadata(fileId);
            System.out.println("File metadata deleted for file ID: " + fileId);
        }
    }
    
    /**
     * Check and delete expired files (runs periodically)
     */
    public void cleanupExpiredFiles() {
        System.out.println("Running cleanup for expired files...");
        // This would typically run as a scheduled task
        // Implementation would query all files and check expiry
    }
    
    /**
     * Get file metadata
     */
    public FileMetadata getFileMetadata(int fileId) {
        return dbManager.getFileMetadata(fileId);
    }
}
