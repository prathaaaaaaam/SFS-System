# Secure File Sharing System - GUI Version

## 🎨 NEW: Beautiful Graphical User Interface!

This version includes a **modern, easy-to-use GUI** built with Java Swing that allows you to:
- ✅ Choose between Server or Client mode from one application
- ✅ Upload and download files with drag-and-drop ease
- ✅ View all your files in a nice table
- ✅ No need to run separate server and client programs!

---

## 🚀 Quick Start (Super Easy!)

### Step 1: Build (One Command!)
```bash
./build-gui.sh      # Linux/Mac
# or
build-gui.bat       # Windows
```

### Step 2: Run (One Application!)
```bash
./run-gui.sh        # Linux/Mac
# or  
run-gui.bat         # Windows
```

That's it! The GUI will open and you can choose:
- **🖥️ SERVER MODE** - Host files for others
- **👤 CLIENT MODE** - Upload and download files

---

## 📖 How to Use

### For the First User (Server + Client):

1. **Run the GUI**
   ```bash
   ./run-gui.sh
   ```

2. **Click "🖥️ SERVER MODE"**
   - Server starts automatically
   - Keep this window open
   - You'll see all activity in the log

3. **Run the GUI AGAIN** (in another window/terminal)
   ```bash
   ./run-gui.sh
   ```

4. **Click "👤 CLIENT MODE"**
   - On the Login tab, click "Register New Account"
   - Enter username and password
   - **SAVE YOUR PRIVATE KEY!** (the app will help you save it)
   - Login with your credentials and private key
   - Now you can upload/download files!

### For Additional Users:

Just run the GUI and select **👤 CLIENT MODE**! The server is already running.

---

## 📁 GUI Features

### Server Mode:
- ✅ Real-time activity log
- ✅ See all connections and file operations
- ✅ Security events displayed
- ✅ Easy stop/start
- ✅ Status indicator

### Client Mode - Login Tab:
- ✅ Simple registration form
- ✅ Automatic private key generation
- ✅ Save private key to file
- ✅ Login with username, password, and key
- ✅ Server address configuration

### Client Mode - Dashboard:
- ✅ Welcome message
- ✅ Feature cards showing security capabilities
- ✅ Quick access to all functions
- ✅ Logout button

### Client Mode - Upload Tab:
- ✅ Browse button to select files
- ✅ Set expiry time (hours)
- ✅ Set max download limit
- ✅ Upload log showing results
- ✅ File ID displayed after upload

### Client Mode - Download Tab:
- ✅ Enter file ID to download
- ✅ Choose download location
- ✅ Download log with status
- ✅ Automatic file decryption

### Client Mode - My Files Tab:
- ✅ Beautiful table showing all your files
- ✅ File ID, name, download count, expiry time
- ✅ Status column (Active/Expired/Limit Reached)
- ✅ Refresh button
- ✅ Delete selected file button

---

## 💡 Usage Scenarios

### Scenario 1: Single Computer (Testing)
1. Run GUI → Select SERVER MODE
2. Run GUI again → Select CLIENT MODE
3. Register, login, and use!

### Scenario 2: Multiple Computers (Real Use)
**On Server Computer:**
1. Run GUI → Select SERVER MODE
2. Leave it running

**On Client Computers:**
1. Run GUI → Select CLIENT MODE
2. Change server address to server computer's IP
3. Register/Login and use!

### Scenario 3: Share Files Between Friends
1. One person runs in SERVER MODE (becomes the host)
2. Share your IP address with friends
3. Friends run in CLIENT MODE and connect to your IP
4. Everyone can upload/download securely!

---

## 🎯 Key Differences from Console Version

| Feature | Console Version | GUI Version |
|---------|----------------|-------------|
| Interface | Text-based commands | Beautiful graphical interface |
| Mode Selection | Run separate programs | Choose mode in one app |
| File Selection | Type file path | Browse button |
| File List | Text table | Sortable table with colors |
| Server Logs | Console output | Scrollable log area |
| User Experience | ⭐⭐⭐ | ⭐⭐⭐⭐⭐ |

---

## 🔧 Requirements

- Java 11 or higher
- 2 GB RAM (4 GB recommended)
- 500 MB disk space

---

## 📷 GUI Screenshots

### Mode Selection Screen:
```
┌────────────────────────────────────────┐
│   Secure File Sharing System           │
│   with Advanced Threat Protection      │
│                                        │
│        Select Mode:                    │
│                                        │
│    🖥️  SERVER MODE      👤 CLIENT MODE │
│                                        │
│   Features:                            │
│   • AES-256 Encryption                 │
│   • Self-Destructing Files             │
│   • Honeypot Security                  │
│   • File Integrity Verification        │
└────────────────────────────────────────┘
```

### Server Mode Screen:
```
┌────────────────────────────────────────┐
│ 🖥️ SERVER MODE     [← Back to Mode]   │
├────────────────────────────────────────┤
│ Server Activity Log:                   │
│ ┌────────────────────────────────────┐ │
│ │ Server started on port: 5555       │ │
│ │ ✓ AES-256 Encryption               │ │
│ │ ✓ Self-Destructing Files           │ │
│ │ Client connected from: 127.0.0.1   │ │
│ │ User alice logged in               │ │
│ │ File uploaded: document.pdf        │ │
│ └────────────────────────────────────┘ │
│                                        │
│ Status: Running    [Stop Server]       │
└────────────────────────────────────────┘
```

### Client Mode - Upload Tab:
```
┌────────────────────────────────────────┐
│ 👤 CLIENT MODE     [← Back to Mode]   │
│ [🔐 Login] [📁 Dashboard] [⬆️ Upload]  │
│          [⬇️ Download] [📋 My Files]   │
├────────────────────────────────────────┤
│ Select File: [document.pdf] [Browse]   │
│ Expiry (hours): [24] (0 = no expiry)  │
│ Max Downloads: [-1] (-1 = unlimited)  │
│                                        │
│        [⬆️ Upload File]                 │
│                                        │
│ Upload Log:                            │
│ ┌────────────────────────────────────┐ │
│ │ Uploading: document.pdf...         │ │
│ │ ✓ Upload successful!               │ │
│ │   File ID: 1                       │ │
│ │   Expires at: 2026-04-06 15:30     │ │
│ └────────────────────────────────────┘ │
└────────────────────────────────────────┘
```

---

## 🎨 Color Scheme

The GUI uses a professional color scheme:
- **Primary Blue**: Buttons and headers
- **Success Green**: Positive actions (Upload, Login)
- **Danger Red**: Destructive actions (Delete, Stop)
- **Dark Background**: Modern look for mode selection
- **Light Background**: Easy reading for main interface

---

## ⚡ Pro Tips

1. **Keep Server Running**: Don't close the server window while others are using it
2. **Save Private Keys**: Always save your private key file somewhere safe
3. **File IDs**: Write down file IDs after uploading for easy downloading
4. **Self-Destruct**: Use expiry times for temporary file sharing
5. **Refresh Files**: Click refresh to see updated download counts

---

## 🐛 Troubleshooting

### GUI doesn't start:
- Make sure Java 11+ is installed: `java -version`
- Rebuild: `./build-gui.sh`

### Can't connect to server:
- Check if server mode is running
- Verify server address and port (default: localhost:5555)
- Check firewall settings

### "Connection Refused":
- Make sure someone is running in SERVER MODE first
- Check if the server is on the correct IP address

### Private key error:
- Make sure you're using the EXACT private key from registration
- Check for extra spaces or missing characters

---

## 📝 Still Want Console Version?

No problem! The old console version still works:

```bash
# Start server (console)
./run-server.sh

# Start client (console)
./run-client.sh
```

---

## 🎓 For Developers

### Project Structure:
```
src/
├── gui/
│   └── SecureFileSharingGUI.java  ← NEW! Main GUI class
├── client/
│   ├── Client.java                 ← Original console client
│   └── ClientAPI.java              ← NEW! API for GUI
├── server/
│   ├── Server.java                 ← Updated with logging
│   └── ... (other server classes)
└── common/
    └── ... (shared classes)
```

### Building from Source:
```bash
javac -d bin -cp "lib/*" src/**/*.java
```

### Running:
```bash
java -cp "bin:lib/*" gui.SecureFileSharingGUI
```

---

## 🌟 What Makes This GUI Great?

1. **All-in-One**: Server and client in one app
2. **Beautiful**: Modern, professional design
3. **Easy**: No command-line needed
4. **Fast**: Quick file operations
5. **Safe**: All security features preserved
6. **Smart**: Automatic file browsing, validation, feedback

---

## 📞 Support

Having issues? Check:
1. Java version: `java -version` (need 11+)
2. Server is running (SERVER MODE window open)
3. Correct server address in CLIENT MODE
4. SQLite JDBC driver in lib/ folder

---

**Enjoy your beautiful, secure file sharing system!** 🎉🔐

Made with ❤️ for easy and secure file sharing.
