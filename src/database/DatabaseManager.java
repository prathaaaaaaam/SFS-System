package database;

import common.User;
import common.FileMetadata;
import java.sql.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * Database Manager - Handles all database operations
 */
public class DatabaseManager {
    
    private static final String DB_URL = "jdbc:sqlite:secure_file_sharing.db";
    private Connection connection;
    
    public DatabaseManager() {
        try {
            Class.forName("org.sqlite.JDBC");
            connection = DriverManager.getConnection(DB_URL);
            initializeTables();
        } catch (Exception e) {
            System.err.println("Database initialization error: " + e.getMessage());
            e.printStackTrace();
        }
    }
    
    /**
     * Initialize database tables
     */
    private void initializeTables() throws SQLException {
        Statement stmt = connection.createStatement();
        
        // Users table
        String createUsersTable = """
            CREATE TABLE IF NOT EXISTS users (
                user_id INTEGER PRIMARY KEY AUTOINCREMENT,
                username TEXT UNIQUE NOT NULL,
                password_hash TEXT NOT NULL,
                public_key TEXT NOT NULL
            )
        """;
        
        // Files table
        String createFilesTable = """
            CREATE TABLE IF NOT EXISTS files (
                file_id INTEGER PRIMARY KEY AUTOINCREMENT,
                owner_id INTEGER NOT NULL,
                file_name TEXT NOT NULL,
                encrypted_path TEXT NOT NULL,
                encrypted_key TEXT NOT NULL,
                raw_aes_key TEXT NOT NULL DEFAULT '',
                upload_time TEXT NOT NULL,
                expiry_time TEXT,
                max_downloads INTEGER DEFAULT -1,
                download_count INTEGER DEFAULT 0,
                file_hash TEXT NOT NULL,
                owner_access_key TEXT NOT NULL DEFAULT '',
                FOREIGN KEY (owner_id) REFERENCES users(user_id)
            )
        """;
        
        // Security logs table
        String createLogsTable = """
            CREATE TABLE IF NOT EXISTS security_logs (
                log_id INTEGER PRIMARY KEY AUTOINCREMENT,
                user_id INTEGER,
                activity TEXT NOT NULL,
                timestamp TEXT NOT NULL,
                ip_address TEXT,
                FOREIGN KEY (user_id) REFERENCES users(user_id)
            )
        """;
        
        // File shares table
        String createSharesTable = """
            CREATE TABLE IF NOT EXISTS file_shares (
                share_id INTEGER PRIMARY KEY AUTOINCREMENT,
                file_id INTEGER NOT NULL,
                shared_with_user_id INTEGER NOT NULL,
                share_access_key TEXT NOT NULL DEFAULT '',
                FOREIGN KEY (file_id) REFERENCES files(file_id),
                FOREIGN KEY (shared_with_user_id) REFERENCES users(user_id)
            )
        """;
        
        stmt.execute(createUsersTable);
        stmt.execute(createFilesTable);
        stmt.execute(createLogsTable);
        stmt.execute(createSharesTable);
        
        // Migrate existing databases — add columns if they don't exist yet
        try { stmt.execute("ALTER TABLE files ADD COLUMN owner_access_key TEXT NOT NULL DEFAULT ''"); }
        catch (SQLException ignored) { }
        try { stmt.execute("ALTER TABLE files ADD COLUMN raw_aes_key TEXT NOT NULL DEFAULT ''"); }
        catch (SQLException ignored) { }
        try { stmt.execute("ALTER TABLE file_shares ADD COLUMN share_access_key TEXT NOT NULL DEFAULT ''"); }
        catch (SQLException ignored) { }
        
        stmt.close();
    }
    
    /**
     * Register a new user
     */
    public boolean registerUser(String username, String passwordHash, String publicKey) {
        String sql = "INSERT INTO users (username, password_hash, public_key) VALUES (?, ?, ?)";
        try (PreparedStatement pstmt = connection.prepareStatement(sql)) {
            pstmt.setString(1, username);
            pstmt.setString(2, passwordHash);
            pstmt.setString(3, publicKey);
            pstmt.executeUpdate();
            return true;
        } catch (SQLException e) {
            System.err.println("Error registering user: " + e.getMessage());
            return false;
        }
    }
    
    /**
     * Authenticate user
     */
    public User authenticateUser(String username, String passwordHash) {
        String sql = "SELECT * FROM users WHERE username = ? AND password_hash = ?";
        try (PreparedStatement pstmt = connection.prepareStatement(sql)) {
            pstmt.setString(1, username);
            pstmt.setString(2, passwordHash);
            ResultSet rs = pstmt.executeQuery();
            
            if (rs.next()) {
                User user = new User();
                user.setUserId(rs.getInt("user_id"));
                user.setUsername(rs.getString("username"));
                user.setPasswordHash(rs.getString("password_hash"));
                user.setPublicKey(rs.getString("public_key"));
                return user;
            }
        } catch (SQLException e) {
            System.err.println("Error authenticating user: " + e.getMessage());
        }
        return null;
    }
    
    /**
     * Get user by ID
     */
    public User getUserById(int userId) {
        String sql = "SELECT * FROM users WHERE user_id = ?";
        try (PreparedStatement pstmt = connection.prepareStatement(sql)) {
            pstmt.setInt(1, userId);
            ResultSet rs = pstmt.executeQuery();
            
            if (rs.next()) {
                User user = new User();
                user.setUserId(rs.getInt("user_id"));
                user.setUsername(rs.getString("username"));
                user.setPasswordHash(rs.getString("password_hash"));
                user.setPublicKey(rs.getString("public_key"));
                return user;
            }
        } catch (SQLException e) {
            System.err.println("Error getting user: " + e.getMessage());
        }
        return null;
    }
    
    /**
     * Save file metadata
     */
    public int saveFileMetadata(FileMetadata metadata) {
        String sql = """
            INSERT INTO files (owner_id, file_name, encrypted_path, encrypted_key,
                             raw_aes_key, upload_time, expiry_time, max_downloads,
                             download_count, file_hash, owner_access_key)
            VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)
        """;
        try (PreparedStatement pstmt = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            pstmt.setInt(1, metadata.getOwnerId());
            pstmt.setString(2, metadata.getFileName());
            pstmt.setString(3, metadata.getEncryptedPath());
            pstmt.setString(4, metadata.getEncryptedKey());
            pstmt.setString(5, metadata.getRawAesKey() != null ? metadata.getRawAesKey() : "");
            pstmt.setString(6, metadata.getUploadTime().toString());
            pstmt.setString(7, metadata.getExpiryTime() != null ? metadata.getExpiryTime().toString() : null);
            pstmt.setInt(8, metadata.getMaxDownloads());
            pstmt.setInt(9, metadata.getDownloadCount());
            pstmt.setString(10, metadata.getFileHash());
            pstmt.setString(11, metadata.getOwnerAccessKey() != null ? metadata.getOwnerAccessKey() : "");
            pstmt.executeUpdate();
            ResultSet rs = pstmt.getGeneratedKeys();
            if (rs.next()) return rs.getInt(1);
        } catch (SQLException e) {
            System.err.println("Error saving file metadata: " + e.getMessage());
        }
        return -1;
    }
    
    /**
     * Get file metadata by ID
     */
    public FileMetadata getFileMetadata(int fileId) {
        String sql = "SELECT * FROM files WHERE file_id = ?";
        try (PreparedStatement pstmt = connection.prepareStatement(sql)) {
            pstmt.setInt(1, fileId);
            ResultSet rs = pstmt.executeQuery();
            
            if (rs.next()) {
                return extractFileMetadataFromResultSet(rs);
            }
        } catch (SQLException e) {
            System.err.println("Error getting file metadata: " + e.getMessage());
        }
        return null;
    }
    
    /**
     * List files owned by user
     */
    public List<FileMetadata> listUserFiles(int userId) {
        List<FileMetadata> files = new ArrayList<>();
        String sql = "SELECT * FROM files WHERE owner_id = ?";
        
        try (PreparedStatement pstmt = connection.prepareStatement(sql)) {
            pstmt.setInt(1, userId);
            ResultSet rs = pstmt.executeQuery();
            
            while (rs.next()) {
                files.add(extractFileMetadataFromResultSet(rs));
            }
        } catch (SQLException e) {
            System.err.println("Error listing files: " + e.getMessage());
        }
        return files;
    }
    
    /**
     * List files shared with user
     */
    public List<FileMetadata> listSharedFiles(int userId) {
        List<FileMetadata> files = new ArrayList<>();
        String sql = """
            SELECT f.* FROM files f
            JOIN file_shares fs ON f.file_id = fs.file_id
            WHERE fs.shared_with_user_id = ?
        """;
        
        try (PreparedStatement pstmt = connection.prepareStatement(sql)) {
            pstmt.setInt(1, userId);
            ResultSet rs = pstmt.executeQuery();
            
            while (rs.next()) {
                files.add(extractFileMetadataFromResultSet(rs));
            }
        } catch (SQLException e) {
            System.err.println("Error listing shared files: " + e.getMessage());
        }
        return files;
    }
    
    /**
     * Find a file using just the access key (owner key or share key)
     */
    public FileMetadata getFileByAccessKey(String accessKey) {
        if (accessKey == null || accessKey.trim().isEmpty()) return null;
        String key = accessKey.trim();
        System.out.println("[DEBUG] Looking up file for access key: " + key);

        // Check owner access key
        String ownerSql = "SELECT * FROM files WHERE owner_access_key = ?";
        try (PreparedStatement pstmt = connection.prepareStatement(ownerSql)) {
            pstmt.setString(1, key);
            ResultSet rs = pstmt.executeQuery();
            if (rs.next()) {
                System.out.println("[DEBUG] Found via owner key");
                return extractFileMetadataFromResultSet(rs);
            }
        } catch (SQLException e) {
            System.err.println("Error finding file by owner key: " + e.getMessage());
        }

        // Check share access key
        String shareSql = "SELECT f.* FROM files f JOIN file_shares fs ON f.file_id = fs.file_id WHERE fs.share_access_key = ?";
        try (PreparedStatement pstmt = connection.prepareStatement(shareSql)) {
            pstmt.setString(1, key);
            ResultSet rs = pstmt.executeQuery();
            if (rs.next()) {
                System.out.println("[DEBUG] Found via share key");
                return extractFileMetadataFromResultSet(rs);
            }
        } catch (SQLException e) {
            System.err.println("Error finding file by share key: " + e.getMessage());
        }

        System.out.println("[DEBUG] No file found for this access key");
        return null;
    }

    /**
     * Update the owner access key for a file after it has been saved
     */
    public void updateOwnerAccessKey(int fileId, String ownerAccessKey) {
        String sql = "UPDATE files SET owner_access_key = ? WHERE file_id = ?";
        try (PreparedStatement pstmt = connection.prepareStatement(sql)) {
            pstmt.setString(1, ownerAccessKey);
            pstmt.setInt(2, fileId);
            pstmt.executeUpdate();
        } catch (SQLException e) {
            System.err.println("Error updating owner access key: " + e.getMessage());
        }
    }
    
    /**
     * Update download count
     */
    public void incrementDownloadCount(int fileId) {
        String sql = "UPDATE files SET download_count = download_count + 1 WHERE file_id = ?";
        try (PreparedStatement pstmt = connection.prepareStatement(sql)) {
            pstmt.setInt(1, fileId);
            pstmt.executeUpdate();
        } catch (SQLException e) {
            System.err.println("Error updating download count: " + e.getMessage());
        }
    }
    
    /**
     * Delete file metadata
     */
    public void deleteFileMetadata(int fileId) {
        String sql = "DELETE FROM files WHERE file_id = ?";
        try (PreparedStatement pstmt = connection.prepareStatement(sql)) {
            pstmt.setInt(1, fileId);
            pstmt.executeUpdate();
        } catch (SQLException e) {
            System.err.println("Error deleting file metadata: " + e.getMessage());
        }
    }
    
    /**
     * Share file with another user
     */
    public boolean shareFile(int fileId, int sharedWithUserId, String shareAccessKey) {
        String sql = "INSERT INTO file_shares (file_id, shared_with_user_id, share_access_key) VALUES (?, ?, ?)";
        try (PreparedStatement pstmt = connection.prepareStatement(sql)) {
            pstmt.setInt(1, fileId);
            pstmt.setInt(2, sharedWithUserId);
            pstmt.setString(3, shareAccessKey != null ? shareAccessKey : "");
            pstmt.executeUpdate();
            return true;
        } catch (SQLException e) {
            System.err.println("Error sharing file: " + e.getMessage());
            return false;
        }
    }
    
    /**
     * Validate that a user has access to download a file using the provided access key.
     * The access key itself is the authorization token — we just check it exists for this file.
     * - Owner key: stored in files.owner_access_key
     * - Share key: stored in file_shares.share_access_key
     */
    public boolean validateDownloadAccess(int fileId, int userId, String accessKey) {
        if (accessKey == null || accessKey.trim().isEmpty()) return false;
        
        // Check if key matches the owner access key for this file
        String ownerSql = "SELECT 1 FROM files WHERE file_id = ? AND owner_access_key = ?";
        try (PreparedStatement pstmt = connection.prepareStatement(ownerSql)) {
            pstmt.setInt(1, fileId);
            pstmt.setString(2, accessKey.trim());
            ResultSet rs = pstmt.executeQuery();
            if (rs.next()) return true;
        } catch (SQLException e) {
            System.err.println("Error validating owner access: " + e.getMessage());
        }
        
        // Check if key matches any share access key for this file
        String shareSql = "SELECT 1 FROM file_shares WHERE file_id = ? AND share_access_key = ?";
        try (PreparedStatement pstmt = connection.prepareStatement(shareSql)) {
            pstmt.setInt(1, fileId);
            pstmt.setString(2, accessKey.trim());
            ResultSet rs = pstmt.executeQuery();
            if (rs.next()) return true;
        } catch (SQLException e) {
            System.err.println("Error validating share access: " + e.getMessage());
        }
        
        return false;
    }
    
    /**
     * Log security event
     */
    public void logSecurityEvent(Integer userId, String activity, String ipAddress) {
        String sql = "INSERT INTO security_logs (user_id, activity, timestamp, ip_address) VALUES (?, ?, ?, ?)";
        try (PreparedStatement pstmt = connection.prepareStatement(sql)) {
            if (userId != null) {
                pstmt.setInt(1, userId);
            } else {
                pstmt.setNull(1, Types.INTEGER);
            }
            pstmt.setString(2, activity);
            pstmt.setString(3, LocalDateTime.now().toString());
            pstmt.setString(4, ipAddress);
            pstmt.executeUpdate();
        } catch (SQLException e) {
            System.err.println("Error logging security event: " + e.getMessage());
        }
    }
    
    /**
     * Helper method to extract FileMetadata from ResultSet
     */
    private FileMetadata extractFileMetadataFromResultSet(ResultSet rs) throws SQLException {
        FileMetadata metadata = new FileMetadata();
        metadata.setFileId(rs.getInt("file_id"));
        metadata.setOwnerId(rs.getInt("owner_id"));
        metadata.setFileName(rs.getString("file_name"));
        metadata.setEncryptedPath(rs.getString("encrypted_path"));
        metadata.setEncryptedKey(rs.getString("encrypted_key"));
        metadata.setUploadTime(LocalDateTime.parse(rs.getString("upload_time")));
        
        String expiryTimeStr = rs.getString("expiry_time");
        if (expiryTimeStr != null) {
            metadata.setExpiryTime(LocalDateTime.parse(expiryTimeStr));
        }
        
        metadata.setMaxDownloads(rs.getInt("max_downloads"));
        metadata.setDownloadCount(rs.getInt("download_count"));
        metadata.setFileHash(rs.getString("file_hash"));
        String ownerAccessKey = rs.getString("owner_access_key");
        metadata.setOwnerAccessKey(ownerAccessKey != null ? ownerAccessKey : "");
        try {
            String rawAesKey = rs.getString("raw_aes_key");
            metadata.setRawAesKey(rawAesKey != null ? rawAesKey : "");
        } catch (SQLException ignored) { }
        return metadata;
    }
    
    /**
     * Close database connection
     */
    public void close() {
        try {
            if (connection != null && !connection.isClosed()) {
                connection.close();
            }
        } catch (SQLException e) {
            System.err.println("Error closing database: " + e.getMessage());
        }
    }
}
