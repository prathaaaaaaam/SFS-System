# Quick Start Guide - Secure File Sharing System

## ⚡ 5-Minute Setup

### Prerequisites
- Java JDK 11 or higher installed
- Terminal/Command Prompt access

### Step 1: Download SQLite JDBC Driver (1 minute)

**Linux/Mac:**
```bash
cd SecureFileSharing/lib
wget https://repo1.maven.org/maven2/org/xerial/sqlite-jdbc/3.44.1.0/sqlite-jdbc-3.44.1.0.jar
cd ..
```

**Windows:**
- Download from: https://repo1.maven.org/maven2/org/xerial/sqlite-jdbc/3.44.1.0/sqlite-jdbc-3.44.1.0.jar
- Save to `SecureFileSharing\lib\` directory

### Step 2: Build the Project (1 minute)

**Linux/Mac:**
```bash
chmod +x build.sh
./build.sh
```

**Windows:**
```cmd
build.bat
```

### Step 3: Start the Server (30 seconds)

**Terminal 1 - Linux/Mac:**
```bash
chmod +x run-server.sh
./run-server.sh
```

**Terminal 1 - Windows:**
```cmd
run-server.bat
```

You should see:
```
═══════════════════════════════════════════════════
   SECURE FILE SHARING SERVER
═══════════════════════════════════════════════════
Server started on port: 5555
```

### Step 4: Start the Client (30 seconds)

**Terminal 2 - Linux/Mac:**
```bash
chmod +x run-client.sh
./run-client.sh
```

**Terminal 2 - Windows:**
```cmd
run-client.bat
```

### Step 5: Try It Out! (2 minutes)

#### Create Account
```
--- Login Menu ---
1. Register
2. Login
3. Exit
Choose option: 1

Enter username: alice
Enter password: SecurePass123

✓ Registration successful. Please save your private key securely!
Private Key: MIIEvQIBADANBgkqhki...
```

⚠️ **IMPORTANT**: Save this private key! You'll need it to decrypt files.

#### Login
```
Choose option: 2

Enter username: alice
Enter password: SecurePass123
Enter private key (or file path): [paste your private key]

✓ Login successful! Welcome, alice
```

#### Upload a Test File
```
--- Main Menu ---
1. Upload File
Choose option: 1

Enter file path to upload: /path/to/test.txt
Set expiry time in hours (0 for no expiry): 24
Set max download count (-1 for unlimited): 3

✓ File uploaded successfully!
File ID: 1
```

#### Download Your File
```
Choose option: 2

Enter file ID to download: 1
Enter download location (directory): ./downloads

✓ File downloaded and decrypted successfully!
Saved to: ./downloads/test.txt
```

---

## 🎯 Common Use Cases

### Use Case 1: Share Confidential Document with Time Limit
```
1. Upload file with 48-hour expiry
2. Share file ID with recipient
3. File auto-deletes after 48 hours
```

### Use Case 2: One-Time Secret Sharing
```
1. Upload file with max 1 download
2. Send file ID to recipient
3. After first download, file self-destructs
```

### Use Case 3: Secure Team Document Sharing
```
1. Upload shared document (no expiry)
2. Use file sharing feature to grant access
3. Track downloads in file list
```

---

## 🐛 Troubleshooting

### Problem: "Connection refused"
**Solution**: Make sure server is running first

### Problem: "Class not found: org.sqlite.JDBC"
**Solution**: SQLite JDBC driver missing from lib/ directory

### Problem: "Unable to decrypt file"
**Solution**: Using wrong private key. Use the key from registration.

### Problem: "FILE_EXPIRED"
**Solution**: File reached expiry time and was auto-deleted

### Problem: "Permission denied" on .sh files
**Solution**: Run `chmod +x *.sh` to make scripts executable

---

## 🔐 Security Best Practices

1. ✅ Always save your private key securely
2. ✅ Use strong passwords (8+ characters, mixed case, numbers)
3. ✅ Set reasonable expiry times for sensitive files
4. ✅ Limit downloads for one-time sharing
5. ✅ Regularly check security logs for suspicious activity
6. ❌ Never share your private key with anyone
7. ❌ Don't use the same password for multiple services

---

## 📁 File Organization Tips

```
your-work-directory/
├── SecureFileSharing/          # Project files
│   ├── bin/                     # Compiled classes
│   ├── lib/                     # Libraries
│   ├── secure_storage/          # Encrypted files (server)
│   └── ...
├── my-private-keys/             # Store your keys here
│   ├── alice_private.key
│   └── bob_private.key
└── shared-files/                # Files to upload/download
    ├── uploads/
    └── downloads/
```

---

## 🎓 Learning Path

### Beginner (Day 1)
- ✅ Complete Quick Start
- ✅ Upload and download a file
- ✅ Understand private key concept

### Intermediate (Day 2-3)
- ✅ Test self-destruct features
- ✅ Explore file sharing
- ✅ Review security logs in database

### Advanced (Week 1)
- ✅ Read full documentation
- ✅ Understand encryption flow
- ✅ Modify code for custom features
- ✅ Run penetration tests

---

## 📞 Quick Commands Reference

### Server Commands
```bash
# Start server
./run-server.sh

# Stop server
Ctrl+C
```

### Client Commands
```bash
# Start client
./run-client.sh

# Main Menu Options:
# 1 - Upload File
# 2 - Download File
# 3 - List My Files
# 4 - Delete File
# 5 - Logout
```

### Database Queries (SQLite CLI)
```bash
sqlite3 secure_file_sharing.db

# View all users
SELECT * FROM users;

# View all files
SELECT * FROM files;

# View security logs
SELECT * FROM security_logs ORDER BY timestamp DESC LIMIT 10;

# Exit
.exit
```

---

## ✨ Cool Features to Try

### 1. Self-Destructing Secret Message
```
1. Create text file: secret.txt
2. Upload with 1-hour expiry, max 1 download
3. Share file ID with friend
4. File disappears after they download or 1 hour passes
```

### 2. Secure Photo Sharing
```
1. Upload photo with 7-day expiry
2. Set max 5 downloads
3. Share with family group
4. Auto-cleanup after a week
```

### 3. Trigger Honeypot (Educational)
```
1. Intentionally fail login 3 times
2. Login successfully
3. List files - see decoy files appear!
4. Check security_logs table
```

---

## 🚀 Next Steps

After mastering the basics:

1. **Customize**: Modify code for your needs
2. **Integrate**: Add web interface or REST API
3. **Deploy**: Set up on cloud server
4. **Enhance**: Add 2FA, blockchain tracking
5. **Share**: Present your project!

---

**Happy Secure File Sharing! 🔐**

For detailed documentation, see:
- [README.md](../README.md)
- [PROJECT_DOCUMENTATION.md](docs/PROJECT_DOCUMENTATION.md)
