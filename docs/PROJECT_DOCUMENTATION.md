# Project Documentation: Secure File Sharing System

## Table of Contents
1. [System Architecture](#system-architecture)
2. [Module Documentation](#module-documentation)
3. [Security Implementation](#security-implementation)
4. [Database Design](#database-design)
5. [API Reference](#api-reference)
6. [Testing Guide](#testing-guide)

---

## System Architecture

### Overview
The system follows a client-server architecture with three main layers:

```
┌─────────────────────────────────────────────────────────┐
│                    CLIENT LAYER                          │
│  ┌──────────────────────────────────────────────────┐  │
│  │  Console Interface / User Interaction            │  │
│  └──────────────────────────────────────────────────┘  │
│  ┌──────────────────────────────────────────────────┐  │
│  │  Encryption/Decryption (Client-side)             │  │
│  └──────────────────────────────────────────────────┘  │
└─────────────────────────────────────────────────────────┘
                          ↕ TCP/IP
┌─────────────────────────────────────────────────────────┐
│                    SERVER LAYER                          │
│  ┌──────────────────────────────────────────────────┐  │
│  │  Connection Handler (Multi-threaded)             │  │
│  └──────────────────────────────────────────────────┘  │
│  ┌──────────────────────────────────────────────────┐  │
│  │  Business Logic Modules                          │  │
│  │  • Authentication    • File Management            │  │
│  │  • Encryption        • Honeypot Security          │  │
│  │  • Self-Destruct     • Integrity Verification     │  │
│  └──────────────────────────────────────────────────┘  │
└─────────────────────────────────────────────────────────┘
                          ↕
┌─────────────────────────────────────────────────────────┐
│                  DATABASE LAYER                          │
│  ┌──────────────────────────────────────────────────┐  │
│  │  SQLite Database                                  │  │
│  │  • User accounts      • File metadata             │  │
│  │  • Security logs      • File shares               │  │
│  └──────────────────────────────────────────────────┘  │
└─────────────────────────────────────────────────────────┘
```

### Communication Protocol
- **Transport**: Java Object Serialization over TCP sockets
- **Port**: 5555 (configurable)
- **Protocol Structure**:
  ```java
  Protocol {
      String command;    // Operation type
      Object data;       // Request/response data
      String message;    // Status message
  }
  ```

---

## Module Documentation

### 1. Common Package (`common/`)

#### User.java
Represents a system user with credentials and encryption keys.

**Fields:**
- `userId`: Unique identifier
- `username`: Login username
- `passwordHash`: SHA-256 hashed password
- `publicKey`: RSA public key for encryption

#### FileMetadata.java
Stores file information and security settings.

**Fields:**
- `fileId`: Unique file identifier
- `ownerId`: User who uploaded the file
- `fileName`: Original filename
- `encryptedPath`: Location of encrypted file on server
- `encryptedKey`: AES key encrypted with RSA
- `uploadTime`: When file was uploaded
- `expiryTime`: When file should auto-delete (optional)
- `maxDownloads`: Maximum allowed downloads (optional)
- `downloadCount`: Current download count
- `fileHash`: SHA-256 hash for integrity verification

#### Protocol.java
Defines communication messages between client and server.

**Commands:**
- `REGISTER`: Create new user account
- `LOGIN`: Authenticate user
- `UPLOAD`: Upload encrypted file
- `DOWNLOAD`: Download and decrypt file
- `LIST_FILES`: Get user's files
- `SHARE_FILE`: Share with another user
- `DELETE_FILE`: Remove file permanently
- `LOGOUT`: End session

**Responses:**
- `SUCCESS`: Operation completed
- `FAILURE`: Operation failed
- `FILE_EXPIRED`: File auto-deleted (time)
- `FILE_TAMPERED`: Integrity check failed
- `DOWNLOAD_LIMIT_REACHED`: File auto-deleted (downloads)
- `UNAUTHORIZED`: Permission denied

### 2. Database Package (`database/`)

#### DatabaseManager.java
Handles all database operations using SQLite.

**Key Methods:**

```java
// User Management
boolean registerUser(String username, String passwordHash, String publicKey)
User authenticateUser(String username, String passwordHash)
User getUserById(int userId)

// File Management
int saveFileMetadata(FileMetadata metadata)
FileMetadata getFileMetadata(int fileId)
List<FileMetadata> listUserFiles(int userId)
List<FileMetadata> listSharedFiles(int userId)
void incrementDownloadCount(int fileId)
void deleteFileMetadata(int fileId)

// File Sharing
boolean shareFile(int fileId, int sharedWithUserId)

// Security Logging
void logSecurityEvent(Integer userId, String activity, String ipAddress)
```

**Thread Safety:** Uses synchronized database connections for multi-threaded access.

### 3. Server Package (`server/`)

#### Server.java
Main server class managing client connections.

**Features:**
- Multi-threaded connection handling
- Thread pool (default: 10 threads)
- Graceful shutdown mechanism
- Periodic cleanup task for expired files

**Initialization:**
```java
Server server = new Server();
server.start(); // Blocks and listens for connections
```

#### ClientHandler.java
Handles individual client connections (one per thread).

**Responsibilities:**
- Process client requests
- Enforce security policies
- Track failed login attempts
- Trigger honeypot when suspicious

**Request Processing Flow:**
1. Receive Protocol object from client
2. Validate user session (if required)
3. Execute requested operation
4. Log security event
5. Send Protocol response

#### EncryptionModule.java
Provides all cryptographic operations.

**Algorithms:**
- **AES-256**: Symmetric file encryption
- **RSA-2048**: Asymmetric key exchange
- **SHA-256**: Hashing for passwords and integrity

**Key Methods:**

```java
// Key Generation
SecretKey generateAESKey()
KeyPair generateRSAKeyPair()

// File Encryption/Decryption
byte[] encryptAES(byte[] data, SecretKey key)
byte[] decryptAES(byte[] encryptedData, SecretKey key)

// Key Encryption/Decryption
String encryptAESKey(SecretKey aesKey, PublicKey publicKey)
SecretKey decryptAESKey(String encryptedKey, PrivateKey privateKey)

// Hashing
String hashPassword(String password)
String generateFileHash(byte[] fileData)
boolean verifyFileIntegrity(byte[] fileData, String storedHash)

// Key Conversion
String publicKeyToString(PublicKey key)
PublicKey stringToPublicKey(String keyString)
String privateKeyToString(PrivateKey key)
PrivateKey stringToPrivateKey(String keyString)
```

#### FileManager.java
Manages file storage, encryption, and retrieval.

**Upload Process:**
1. Generate random AES key
2. Encrypt file with AES
3. Calculate SHA-256 hash
4. Save encrypted file to disk
5. Encrypt AES key with user's RSA public key
6. Store metadata in database

**Download Process:**
1. Verify user authorization
2. Check expiry time
3. Check download limit
4. Verify file integrity
5. Return encrypted file + encrypted AES key
6. Increment download count

**Self-Destruct Logic:**
- Checks expiry before every download
- Compares download count to limit
- Automatically deletes expired files
- Runs cleanup task every hour

#### HoneypotModule.java
Implements security monitoring and intrusion detection.

**Decoy Files:**
- Generates fake files with enticing names
- Returns fake content if accessed
- Logs all access attempts

**Trigger Conditions:**
- 3+ failed login attempts
- Unauthorized file access
- Suspicious behavior patterns

**Actions on Trigger:**
- Log event with timestamp, user ID, IP
- Display decoy files to attacker
- Alert administrators (extensible)

### 4. Client Package (`client/`)

#### Client.java
Console-based client application.

**Features:**
- Interactive menu system
- File upload with encryption
- File download with decryption
- Private key management
- Session management

**User Workflow:**

```
1. Connect to server
2. Register or Login
3. Main Menu:
   - Upload file → Select file, set expiry/limits
   - Download file → Enter ID, decrypt, save
   - List files → View owned and shared
   - Delete file → Remove permanently
   - Logout
```

---

## Security Implementation

### 1. Encryption Architecture

#### File Encryption (AES-256)
- **Algorithm**: Advanced Encryption Standard
- **Mode**: ECB (can be enhanced to CBC/GCM)
- **Key Size**: 256 bits
- **Key Generation**: Secure random generation per file

**Why AES?**
- Industry standard for symmetric encryption
- Fast and efficient for large files
- Strong security with 256-bit keys

#### Key Exchange (RSA-2048)
- **Algorithm**: Rivest-Shamir-Adleman
- **Key Size**: 2048 bits
- **Purpose**: Encrypt AES keys for secure transmission

**Why RSA?**
- Enables public-key cryptography
- Users can share public keys safely
- Private key never leaves client

#### Complete Encryption Flow:

```
CLIENT UPLOAD:
1. User selects file (plaintext)
2. Generate random AES-256 key
3. Encrypt file: E_AES(file) → encrypted_file
4. Encrypt AES key: E_RSA(AES_key, public_key) → encrypted_key
5. Send to server: {encrypted_file, encrypted_key}

SERVER STORAGE:
6. Calculate hash: SHA256(plaintext) → file_hash
7. Store: {encrypted_file, encrypted_key, file_hash}

CLIENT DOWNLOAD:
8. Request file from server
9. Receive: {encrypted_file, encrypted_key}
10. Decrypt AES key: D_RSA(encrypted_key, private_key) → AES_key
11. Decrypt file: D_AES(encrypted_file, AES_key) → plaintext
```

### 2. File Integrity Verification

**Hash Generation:**
```java
SHA256(original_file_bytes) → 64-character hex string
```

**Verification Process:**
1. Store hash during upload
2. Before download, recalculate hash
3. Compare: stored_hash == calculated_hash
4. If mismatch → File tampered, reject download

**Use Cases:**
- Detect unauthorized file modification
- Verify file corruption during storage
- Ensure file authenticity

### 3. Self-Destructing Files

#### Time-Based Deletion
- User sets expiry time (hours from now)
- Stored as: `current_time + hours`
- Check before download: `now > expiry_time`
- If expired → Delete file + metadata

#### Download-Count-Based Deletion
- User sets max download limit
- Increment counter after each download
- Check before download: `count >= max`
- If limit reached → Delete file + metadata

**Implementation:**
```java
if (expiryTime != null && now.isAfter(expiryTime)) {
    deleteFile(fileId);
    throw new Exception("FILE_EXPIRED");
}

if (maxDownloads != -1 && downloadCount >= maxDownloads) {
    deleteFile(fileId);
    throw new Exception("DOWNLOAD_LIMIT_REACHED");
}
```

### 4. Honeypot Security

**Concept:** Create fake files to trap attackers.

**Implementation:**
1. Generate decoy files with enticing names:
   - "confidential_passwords.txt"
   - "company_secrets.docx"
   - "admin_credentials.txt"

2. Assign negative file IDs (e.g., -1, -2, -3)

3. Display decoys when:
   - Multiple failed login attempts detected
   - Suspicious behavior patterns observed

4. If decoy accessed:
   - Log: user ID, IP, timestamp, decoy ID
   - Return fake content
   - Alert administrators
   - Optionally block IP/lock account

**Benefits:**
- Early intrusion detection
- Gather attacker intelligence
- Deter unauthorized access
- Legal evidence collection

### 5. Authentication Security

**Password Storage:**
- Never store plaintext passwords
- Hash with SHA-256 before storage
- Salt can be added for enhanced security

**Session Management:**
- Track logged-in user per connection
- Require authentication for all operations
- Clear session on logout

**Failed Attempt Tracking:**
- Count failed logins per IP address
- Trigger honeypot after threshold (3 attempts)
- Log all authentication events

---

## Database Design

### Schema Diagram

```
┌─────────────────────┐
│      USERS          │
├─────────────────────┤
│ user_id (PK)        │
│ username (UNIQUE)   │
│ password_hash       │
│ public_key          │
└──────────┬──────────┘
           │
           │ 1:N
           │
┌──────────┴──────────┐
│      FILES          │
├─────────────────────┤
│ file_id (PK)        │
│ owner_id (FK)       │◄────┐
│ file_name           │     │
│ encrypted_path      │     │
│ encrypted_key       │     │ N:M
│ upload_time         │     │
│ expiry_time         │     │
│ max_downloads       │     │
│ download_count      │     │
│ file_hash           │     │
└──────────┬──────────┘     │
           │                 │
           │ 1:N             │
           │                 │
┌──────────┴──────────┐     │
│   FILE_SHARES       │     │
├─────────────────────┤     │
│ share_id (PK)       │     │
│ file_id (FK)        │─────┘
│ shared_with_user_id │
└─────────────────────┘

┌─────────────────────┐
│  SECURITY_LOGS      │
├─────────────────────┤
│ log_id (PK)         │
│ user_id (FK)        │
│ activity            │
│ timestamp           │
│ ip_address          │
└─────────────────────┘
```

### Table Specifications

#### USERS
- **Purpose**: Store user accounts and public keys
- **Indexes**: username (unique)
- **Constraints**: username NOT NULL

#### FILES
- **Purpose**: Store file metadata and encryption info
- **Indexes**: owner_id, file_id
- **Constraints**: 
  - owner_id references users(user_id)
  - encrypted_path must be unique

#### SECURITY_LOGS
- **Purpose**: Audit trail for security events
- **Indexes**: user_id, timestamp
- **Retention**: Consider purging old logs periodically

#### FILE_SHARES
- **Purpose**: Track file sharing permissions
- **Indexes**: file_id, shared_with_user_id
- **Constraints**: Composite unique (file_id, shared_with_user_id)

---

## API Reference

### Client → Server Requests

#### 1. REGISTER
**Purpose**: Create new user account

**Request:**
```java
Protocol request = new Protocol(
    Protocol.REGISTER,
    Map.of(
        "username", "john_doe",
        "password", "SecurePass123"
    ),
    null
);
```

**Response (Success):**
```java
Protocol response = new Protocol(
    Protocol.SUCCESS,
    Map.of(
        "publicKey", "MIIBIjANBgkqhkiG9w0BAQEF...",
        "privateKey", "MIIEvQIBADANBgkqhkiG9w0BAQ..."
    ),
    "Registration successful"
);
```

#### 2. LOGIN
**Purpose**: Authenticate user

**Request:**
```java
Protocol request = new Protocol(
    Protocol.LOGIN,
    Map.of(
        "username", "john_doe",
        "password", "SecurePass123"
    ),
    null
);
```

**Response (Success):**
```java
Protocol response = new Protocol(
    Protocol.SUCCESS,
    User object,
    "Login successful"
);
```

#### 3. UPLOAD
**Purpose**: Upload and encrypt file

**Request:**
```java
Protocol request = new Protocol(
    Protocol.UPLOAD,
    Map.of(
        "fileName", "document.pdf",
        "fileData", byte[],
        "expiryHours", 24,
        "maxDownloads", 5
    ),
    null
);
```

**Response (Success):**
```java
Protocol response = new Protocol(
    Protocol.SUCCESS,
    FileMetadata object,
    "File uploaded successfully"
);
```

#### 4. DOWNLOAD
**Purpose**: Download and decrypt file

**Request:**
```java
Protocol request = new Protocol(
    Protocol.DOWNLOAD,
    fileId (Integer),
    null
);
```

**Response (Success):**
```java
Protocol response = new Protocol(
    Protocol.SUCCESS,
    Map.of(
        "fileData", byte[],
        "fileName", "document.pdf",
        "encryptedKey", "encrypted_AES_key"
    ),
    "File downloaded"
);
```

**Error Responses:**
- `FILE_EXPIRED`: File auto-deleted due to expiry
- `DOWNLOAD_LIMIT_REACHED`: File auto-deleted, limit reached
- `FILE_TAMPERED`: Integrity check failed
- `UNAUTHORIZED`: No permission

---

## Testing Guide

### Unit Testing

#### Test Encryption Module
```bash
# Create test class: EncryptionModuleTest.java
javac -d bin src/test/EncryptionModuleTest.java
java -cp bin test.EncryptionModuleTest
```

**Test Cases:**
1. AES key generation
2. RSA key pair generation
3. File encryption/decryption
4. Key encryption/decryption
5. Hash generation and verification

#### Test Database Operations
```bash
javac -d bin src/test/DatabaseManagerTest.java
java -cp "bin:lib/*" test.DatabaseManagerTest
```

**Test Cases:**
1. User registration
2. User authentication
3. File metadata CRUD operations
4. File sharing
5. Security logging

### Integration Testing

#### Test 1: Complete Upload-Download Cycle
1. Start server
2. Register user
3. Login with credentials
4. Upload test file
5. Download same file
6. Verify file integrity

#### Test 2: Self-Destruct (Time-Based)
1. Upload file with 1-minute expiry
2. Wait 61 seconds
3. Attempt download
4. Verify "FILE_EXPIRED" error
5. Confirm file deleted from storage

#### Test 3: Self-Destruct (Download-Based)
1. Upload file with max 2 downloads
2. Download file (count = 1)
3. Download file (count = 2)
4. Attempt third download
5. Verify "DOWNLOAD_LIMIT_REACHED" error

#### Test 4: Honeypot Trigger
1. Attempt login with wrong password (3 times)
2. Login with correct credentials
3. List files
4. Verify decoy files appear in list
5. Attempt to download decoy
6. Check security logs for honeypot trigger

#### Test 5: File Integrity
1. Upload file
2. Manually modify encrypted file on server
3. Attempt download
4. Verify integrity check failure

### Load Testing

#### Concurrent Clients
```bash
# Run multiple clients simultaneously
for i in {1..10}; do
    java -cp "bin:lib/*" client.Client &
done
```

**Monitor:**
- Server thread pool usage
- Database connection handling
- Memory consumption
- Response times

#### Large File Uploads
- Test with files: 1MB, 10MB, 100MB, 1GB
- Measure encryption time
- Measure transfer time
- Monitor memory usage

### Security Testing

#### Penetration Testing Checklist
- [ ] SQL Injection attempts (prepared statements protect)
- [ ] Buffer overflow attempts
- [ ] Unauthorized file access
- [ ] Man-in-the-middle attacks (encrypt network traffic)
- [ ] Brute force password attacks (rate limiting needed)
- [ ] Session hijacking
- [ ] File path traversal
- [ ] Denial of Service

---

## Performance Optimization

### Recommended Improvements

1. **Database Connection Pooling**
   - Use HikariCP or similar
   - Maintain pool of reusable connections

2. **Encryption Optimization**
   - Use CBC or GCM mode for AES
   - Implement chunked encryption for large files
   - Cache key pairs where appropriate

3. **Network Optimization**
   - Implement compression for file transfer
   - Use buffered streams
   - Add progress indicators

4. **Caching**
   - Cache frequently accessed file metadata
   - Cache user public keys
   - Implement LRU cache for decoy files

5. **Asynchronous Processing**
   - Use CompletableFuture for file operations
   - Background thread for cleanup tasks
   - Async logging

---

## Deployment Guide

### Production Deployment

#### Server Setup
1. Dedicated Linux server (Ubuntu 20.04+)
2. Java 11+ installed
3. Firewall configured (allow port 5555)
4. SSL/TLS certificates (for encrypted communication)

#### Database Setup
1. Migrate to PostgreSQL/MySQL for production
2. Configure regular backups
3. Set up replication
4. Implement connection pooling

#### Security Hardening
1. Run server as non-root user
2. Implement rate limiting
3. Add IP whitelisting/blacklisting
4. Enable detailed logging
5. Set up intrusion detection (fail2ban)
6. Regular security audits

#### Monitoring
1. Server health checks
2. Database performance monitoring
3. Disk space alerts
4. Security event notifications
5. User activity analytics

---

**Document Version**: 1.0  
**Last Updated**: 2026-02-02  
**Maintained By**: Development Team
