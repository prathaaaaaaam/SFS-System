# Project Structure - Secure File Sharing System

```
SecureFileSharing/
│
├── 📄 README.md                        # Main project documentation
├── 📄 QUICKSTART.md                    # 5-minute quick start guide
├── 📄 LICENSE_AND_INFO.md              # License and project information
├── 📄 .gitignore                       # Git ignore rules
├── 📄 test_file.txt                    # Sample file for testing
│
├── 🔧 setup.sh                         # Complete setup script (Linux/Mac)
├── 🔧 build.sh                         # Build script (Linux/Mac)
├── 🔧 build.bat                        # Build script (Windows)
├── 🔧 run-server.sh                    # Start server (Linux/Mac)
├── 🔧 run-server.bat                   # Start server (Windows)
├── 🔧 run-client.sh                    # Start client (Linux/Mac)
├── 🔧 run-client.bat                   # Start client (Windows)
│
├── 📁 src/                             # Source code directory
│   │
│   ├── 📁 common/                      # Shared classes
│   │   ├── User.java                   # User data model
│   │   ├── FileMetadata.java           # File metadata model
│   │   └── Protocol.java               # Communication protocol
│   │
│   ├── 📁 database/                    # Database layer
│   │   └── DatabaseManager.java        # All database operations
│   │
│   ├── 📁 server/                      # Server application
│   │   ├── Server.java                 # Main server class
│   │   ├── ClientHandler.java          # Handle client connections
│   │   ├── EncryptionModule.java       # Cryptography operations
│   │   ├── FileManager.java            # File upload/download
│   │   └── HoneypotModule.java         # Security monitoring
│   │
│   └── 📁 client/                      # Client application
│       └── Client.java                 # Console-based client UI
│
├── 📁 bin/                             # Compiled .class files (generated)
│   ├── 📁 common/
│   ├── 📁 database/
│   ├── 📁 server/
│   └── 📁 client/
│
├── 📁 lib/                             # External libraries
│   └── sqlite-jdbc-3.44.1.0.jar        # SQLite JDBC driver
│
├── 📁 config/                          # Configuration files
│   └── application.properties          # System configuration
│
├── 📁 docs/                            # Documentation
│   └── PROJECT_DOCUMENTATION.md        # Comprehensive documentation
│
├── 📁 secure_storage/                  # Encrypted files (server-side)
│   └── [encrypted files - .enc]        # Generated during runtime
│
├── 📁 downloads/                       # Downloaded files (client-side)
│   └── [decrypted files]               # User downloads go here
│
├── 📁 logs/                            # Log files (optional)
│   └── [system logs]                   # Generated if logging enabled
│
└── 🗄️ secure_file_sharing.db           # SQLite database (auto-created)


═══════════════════════════════════════════════════════════════════════

FILE STATISTICS:

Total Java Files:        9
Lines of Code:          ~2,500
Documentation Files:    4
Build Scripts:          7
Configuration Files:    1

═══════════════════════════════════════════════════════════════════════

KEY FILES DESCRIPTION:

🔴 CRITICAL (Must Read):
- README.md              → Start here! Overview and setup instructions
- QUICKSTART.md          → Get running in 5 minutes
- setup.sh / build.bat   → One-command setup

🟡 IMPORTANT (Understand the System):
- src/server/Server.java              → Server entry point
- src/client/Client.java              → Client entry point
- src/server/EncryptionModule.java    → All encryption logic
- docs/PROJECT_DOCUMENTATION.md       → Deep dive into architecture

🟢 REFERENCE (When Needed):
- config/application.properties       → Customize settings
- LICENSE_AND_INFO.md                 → Legal and academic info
- src/database/DatabaseManager.java   → Database schema and operations

═══════════════════════════════════════════════════════════════════════

RUNTIME GENERATED FILES:

📊 Database:
- secure_file_sharing.db              → Auto-created on first run
- secure_file_sharing.db-journal      → SQLite journal (temporary)

🔐 Storage:
- secure_storage/*.enc                → Encrypted uploaded files
- downloads/*                         → Your downloaded files

🔑 Keys:
- *_private.key                       → User private keys (save these!)
- Keys are generated during registration

📝 Logs:
- logs/*.log                          → System logs (if enabled)
- Security events logged in database

═══════════════════════════════════════════════════════════════════════

FLOW OF EXECUTION:

1. User runs setup.sh
   ↓
2. Downloads SQLite JDBC driver
   ↓
3. Compiles all Java files → bin/
   ↓
4. User runs run-server.sh
   ↓
5. Server creates database and listens on port 5555
   ↓
6. User runs run-client.sh
   ↓
7. Client connects to server
   ↓
8. User registers/logs in
   ↓
9. User uploads file → encrypted → secure_storage/
   ↓
10. User downloads file → decrypted → downloads/

═══════════════════════════════════════════════════════════════════════

MODULE DEPENDENCIES:

Client.java
  ↓ uses
  Protocol.java, User.java, FileMetadata.java
  ↓ communicates with
  Server.java
    ↓ uses
    ClientHandler.java
      ↓ uses
      FileManager.java, HoneypotModule.java, EncryptionModule.java
        ↓ uses
        DatabaseManager.java
          ↓ stores in
          secure_file_sharing.db

═══════════════════════════════════════════════════════════════════════

CUSTOMIZATION POINTS:

Want to change port?
→ Edit: src/server/Server.java (line: private static final int PORT)

Want to change encryption?
→ Edit: src/server/EncryptionModule.java (AES_KEY_SIZE, RSA_KEY_SIZE)

Want to change storage location?
→ Edit: src/server/FileManager.java (STORAGE_DIR)

Want to add more honeypot files?
→ Edit: src/server/HoneypotModule.java (decoyNames array)

Want to change database?
→ Edit: src/database/DatabaseManager.java (DB_URL)

═══════════════════════════════════════════════════════════════════════
```

## Quick Navigation Guide

### For First-Time Users:
1. Read: README.md
2. Run: setup.sh (or build.bat on Windows)
3. Follow: QUICKSTART.md
4. Test with: test_file.txt

### For Developers:
1. Study: docs/PROJECT_DOCUMENTATION.md
2. Explore: src/ directory
3. Modify: Start with EncryptionModule.java or HoneypotModule.java
4. Test: Create your own test scenarios

### For Instructors:
1. Review: LICENSE_AND_INFO.md
2. Demonstrate: Run server + client live
3. Explain: Use PROJECT_DOCUMENTATION.md
4. Assign: Modifications as coursework

### For Researchers:
1. Analyze: Security implementation in EncryptionModule
2. Test: Honeypot effectiveness
3. Benchmark: Performance metrics
4. Extend: Add new features

---

**Legend:**
- 📄 Documentation file
- 🔧 Executable script
- 📁 Directory
- 🗄️ Database file
- 🔴 Critical
- 🟡 Important  
- 🟢 Reference
