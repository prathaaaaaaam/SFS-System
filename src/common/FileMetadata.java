package common;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * FileMetadata class representing file information
 */
public class FileMetadata implements Serializable {
    private static final long serialVersionUID = 1L;
    
    private int fileId;
    private int ownerId;
    private String fileName;
    private String encryptedPath;
    private String encryptedKey;
    private LocalDateTime uploadTime;
    private LocalDateTime expiryTime;
    private int maxDownloads;
    private int downloadCount;
    private String fileHash;
    private String ownerAccessKey;
    private String rawAesKey; // Base64 AES key — used so any authorized downloader can decrypt
    
    public FileMetadata() {}
    
    public FileMetadata(int fileId, int ownerId, String fileName, String encryptedPath,
                       String encryptedKey, LocalDateTime uploadTime, LocalDateTime expiryTime,
                       int maxDownloads, int downloadCount, String fileHash) {
        this.fileId = fileId;
        this.ownerId = ownerId;
        this.fileName = fileName;
        this.encryptedPath = encryptedPath;
        this.encryptedKey = encryptedKey;
        this.uploadTime = uploadTime;
        this.expiryTime = expiryTime;
        this.maxDownloads = maxDownloads;
        this.downloadCount = downloadCount;
        this.fileHash = fileHash;
    }
    
    // Getters and Setters
    public int getFileId() { return fileId; }
    public void setFileId(int fileId) { this.fileId = fileId; }
    
    public int getOwnerId() { return ownerId; }
    public void setOwnerId(int ownerId) { this.ownerId = ownerId; }
    
    public String getFileName() { return fileName; }
    public void setFileName(String fileName) { this.fileName = fileName; }
    
    public String getEncryptedPath() { return encryptedPath; }
    public void setEncryptedPath(String encryptedPath) { this.encryptedPath = encryptedPath; }
    
    public String getEncryptedKey() { return encryptedKey; }
    public void setEncryptedKey(String encryptedKey) { this.encryptedKey = encryptedKey; }
    
    public LocalDateTime getUploadTime() { return uploadTime; }
    public void setUploadTime(LocalDateTime uploadTime) { this.uploadTime = uploadTime; }
    
    public LocalDateTime getExpiryTime() { return expiryTime; }
    public void setExpiryTime(LocalDateTime expiryTime) { this.expiryTime = expiryTime; }
    
    public int getMaxDownloads() { return maxDownloads; }
    public void setMaxDownloads(int maxDownloads) { this.maxDownloads = maxDownloads; }
    
    public int getDownloadCount() { return downloadCount; }
    public void setDownloadCount(int downloadCount) { this.downloadCount = downloadCount; }
    
    public String getFileHash() { return fileHash; }
    public void setFileHash(String fileHash) { this.fileHash = fileHash; }
    
    public String getOwnerAccessKey() { return ownerAccessKey; }
    public void setOwnerAccessKey(String ownerAccessKey) { this.ownerAccessKey = ownerAccessKey; }

    public String getRawAesKey() { return rawAesKey; }
    public void setRawAesKey(String rawAesKey) { this.rawAesKey = rawAesKey; }
    
    @Override
    public String toString() {
        return "FileMetadata{fileId=" + fileId + ", ownerId=" + ownerId +
               ", downloadCount=" + downloadCount + "/" + maxDownloads + "}";
    }
}
