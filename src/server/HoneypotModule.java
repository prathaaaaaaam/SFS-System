package server;

import common.FileMetadata;
import database.DatabaseManager;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

/**
 * Honeypot Module - Creates decoy files to detect unauthorized access
 */
public class HoneypotModule {
    
    private DatabaseManager dbManager;
    private List<FileMetadata> decoyFiles;
    private Random random;
    
    public HoneypotModule(DatabaseManager dbManager) {
        this.dbManager = dbManager;
        this.decoyFiles = new ArrayList<>();
        this.random = new Random();
        initializeDecoyFiles();
    }
    
    /**
     * Initialize honeypot decoy files
     */
    private void initializeDecoyFiles() {
        String[] decoyNames = {
            "confidential_passwords.txt",
            "company_secrets.docx",
            "financial_records_2024.xlsx",
            "customer_database.csv",
            "admin_credentials.txt",
            "backup_keys.pem",
            "sensitive_data.zip"
        };
        
        for (String name : decoyNames) {
            FileMetadata decoy = new FileMetadata();
            decoy.setFileId(-1 * (decoyFiles.size() + 1)); // Negative IDs for decoys
            decoy.setFileName(name);
            decoy.setOwnerId(-1); // System owned
            decoy.setUploadTime(LocalDateTime.now().minusDays(random.nextInt(30)));
            decoyFiles.add(decoy);
        }
        
        System.out.println("Honeypot initialized with " + decoyFiles.size() + " decoy files");
    }
    
    /**
     * Get decoy files to display to suspicious users
     */
    public List<FileMetadata> getDecoyFiles() {
        return new ArrayList<>(decoyFiles);
    }
    
    /**
     * Check if a file ID is a decoy
     */
    public boolean isDecoyFile(int fileId) {
        return fileId < 0;
    }
    
    /**
     * Handle access to decoy file (log the attack)
     */
    public void handleDecoyAccess(int fileId, int userId, String ipAddress) {
        System.out.println("⚠️ ALERT: Honeypot triggered!");
        System.out.println("User ID: " + userId + " attempted to access decoy file: " + fileId);
        System.out.println("IP Address: " + ipAddress);
        System.out.println("Timestamp: " + LocalDateTime.now());
        
        // Log the suspicious activity
        String activity = "HONEYPOT_TRIGGERED - Attempted access to decoy file " + fileId;
        dbManager.logSecurityEvent(userId, activity, ipAddress);
        
        // In a real system, this could trigger additional security measures:
        // - Lock the user account
        // - Alert administrators
        // - Increase monitoring on this IP
        // - Block the IP address
    }
    
    /**
     * Detect suspicious behavior patterns
     */
    public boolean detectSuspiciousBehavior(int userId, int failedAttempts) {
        // If user has multiple failed authentication attempts
        if (failedAttempts > 3) {
            System.out.println("⚠️ Suspicious behavior detected for user " + userId);
            return true;
        }
        return false;
    }
    
    /**
     * Log unauthorized access attempt
     */
    public void logUnauthorizedAccess(int userId, int fileId, String ipAddress) {
        String activity = "UNAUTHORIZED_ACCESS_ATTEMPT - File ID: " + fileId;
        dbManager.logSecurityEvent(userId, activity, ipAddress);
        System.out.println("Logged unauthorized access attempt by user " + userId);
    }
    
    /**
     * Generate fake file content for decoys
     */
    public byte[] generateFakeFileContent(int decoyFileId) {
        String fakeContent = "This is a honeypot decoy file.\n" +
                           "Your access has been logged and monitored.\n" +
                           "Security team has been notified.\n" +
                           "Decoy ID: " + decoyFileId + "\n" +
                           "Timestamp: " + LocalDateTime.now();
        return fakeContent.getBytes();
    }
    
    /**
     * Check if IP address should trigger honeypot
     */
    public boolean shouldTriggerHoneypot(String ipAddress, int failedAttempts) {
        // Trigger honeypot if multiple failed attempts from same IP
        return failedAttempts > 2;
    }
}
