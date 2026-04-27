#!/bin/bash

# Build script for Secure File Sharing System with GUI

echo "═══════════════════════════════════════════════════"
echo "   Building Secure File Sharing System with GUI"
echo "═══════════════════════════════════════════════════"

# Create directories
echo "Creating directories..."
mkdir -p bin
mkdir -p secure_storage
mkdir -p downloads
mkdir -p lib

# Check for SQLite JDBC driver
if [ ! -f "lib/sqlite-jdbc-3.44.1.0.jar" ]; then
    echo "Downloading SQLite JDBC driver..."
    cd lib
    wget https://repo1.maven.org/maven2/org/xerial/sqlite-jdbc/3.44.1.0/sqlite-jdbc-3.44.1.0.jar
    cd ..
fi

# Compile the project
echo "Compiling source files..."
javac -d bin -cp "lib/*" \
    src/common/*.java \
    src/database/*.java \
    src/server/*.java \
    src/client/*.java \
    src/gui/*.java

if [ $? -eq 0 ]; then
    echo "✓ Compilation successful!"
    echo ""
    echo "To run the application:"
    echo "  ./run-gui.sh"
    echo ""
    echo "Or run individual modes:"
    echo "  Server only: ./run-server.sh"
    echo "  Client only: ./run-client.sh"
else
    echo "✗ Compilation failed!"
    exit 1
fi

echo "═══════════════════════════════════════════════════"
