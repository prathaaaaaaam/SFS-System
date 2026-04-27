#!/bin/bash

# Complete Setup Script for Secure File Sharing System
# This script handles full setup including SQLite download and compilation

echo "═══════════════════════════════════════════════════════════════"
echo "   SECURE FILE SHARING SYSTEM - COMPLETE SETUP"
echo "═══════════════════════════════════════════════════════════════"
echo ""

# Check Java installation
echo "Step 1/5: Checking Java installation..."
if ! command -v java &> /dev/null; then
    echo "❌ Java is not installed!"
    echo "Please install Java JDK 11 or higher and try again."
    exit 1
fi

if ! command -v javac &> /dev/null; then
    echo "❌ Java compiler (javac) is not found!"
    echo "Please install Java JDK (not just JRE) and try again."
    exit 1
fi

JAVA_VERSION=$(java -version 2>&1 | awk -F '"' '/version/ {print $2}' | cut -d'.' -f1)
if [ "$JAVA_VERSION" -lt 11 ]; then
    echo "❌ Java version is too old. Found version $JAVA_VERSION, need 11 or higher."
    exit 1
fi

echo "✓ Java JDK is installed (version $JAVA_VERSION)"
echo ""

# Create directories
echo "Step 2/5: Creating project directories..."
mkdir -p bin
mkdir -p lib
mkdir -p secure_storage
mkdir -p downloads
mkdir -p logs
echo "✓ Directories created"
echo ""

# Download SQLite JDBC driver
echo "Step 3/5: Setting up SQLite JDBC driver..."
SQLITE_JAR="sqlite-jdbc-3.44.1.0.jar"
SQLITE_URL="https://repo1.maven.org/maven2/org/xerial/sqlite-jdbc/3.44.1.0/${SQLITE_JAR}"

if [ -f "lib/${SQLITE_JAR}" ]; then
    echo "✓ SQLite JDBC driver already exists"
else
    echo "Downloading SQLite JDBC driver..."
    if command -v wget &> /dev/null; then
        wget -q -O "lib/${SQLITE_JAR}" "${SQLITE_URL}"
    elif command -v curl &> /dev/null; then
        curl -s -o "lib/${SQLITE_JAR}" "${SQLITE_URL}"
    else
        echo "❌ Neither wget nor curl is installed!"
        echo "Please download manually from:"
        echo "${SQLITE_URL}"
        echo "and save it to lib/${SQLITE_JAR}"
        exit 1
    fi
    
    if [ -f "lib/${SQLITE_JAR}" ]; then
        echo "✓ SQLite JDBC driver downloaded successfully"
    else
        echo "❌ Failed to download SQLite JDBC driver"
        exit 1
    fi
fi
echo ""

# Compile the project
echo "Step 4/5: Compiling Java source files..."
echo "This may take a minute..."

javac -d bin -cp "lib/*" \
    src/common/*.java \
    src/database/*.java \
    src/server/*.java \
    src/client/*.java 2>&1 | tee compile.log

if [ $? -eq 0 ]; then
    echo "✓ Compilation successful!"
    rm -f compile.log
else
    echo "❌ Compilation failed! Check compile.log for details."
    exit 1
fi
echo ""

# Verify compiled classes
echo "Step 5/5: Verifying installation..."
if [ -f "bin/server/Server.class" ] && [ -f "bin/client/Client.class" ]; then
    echo "✓ All components compiled successfully"
else
    echo "❌ Some components failed to compile"
    exit 1
fi
echo ""

# Create quick launch scripts if they don't exist
if [ ! -f "run-server.sh" ]; then
    cat > run-server.sh << 'EOF'
#!/bin/bash
echo "Starting Secure File Sharing Server..."
java -cp "bin:lib/*" server.Server
EOF
    chmod +x run-server.sh
fi

if [ ! -f "run-client.sh" ]; then
    cat > run-client.sh << 'EOF'
#!/bin/bash
echo "Starting Secure File Sharing Client..."
java -cp "bin:lib/*" client.Client
EOF
    chmod +x run-client.sh
fi

echo "═══════════════════════════════════════════════════════════════"
echo "   ✓ SETUP COMPLETE!"
echo "═══════════════════════════════════════════════════════════════"
echo ""
echo "Your Secure File Sharing System is ready to use!"
echo ""
echo "Quick Start:"
echo "  1. Start the server:  ./run-server.sh"
echo "  2. In another terminal, start the client:  ./run-client.sh"
echo "  3. Register a new account and start sharing files securely!"
echo ""
echo "Documentation:"
echo "  • Quick Start Guide:    QUICKSTART.md"
echo "  • Full Documentation:   docs/PROJECT_DOCUMENTATION.md"
echo "  • README:               README.md"
echo ""
echo "Test file available:      test_file.txt"
echo "Configuration:            config/application.properties"
echo ""
echo "═══════════════════════════════════════════════════════════════"
echo ""
echo "Press Enter to continue..."
read
