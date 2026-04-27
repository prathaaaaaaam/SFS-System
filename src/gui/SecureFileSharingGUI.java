package gui;

import server.*;
import client.*;
import common.*;
import database.DatabaseManager;

import javax.swing.*;
import javax.swing.border.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.*;
import java.io.*;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.List;
import javax.swing.filechooser.FileNameExtensionFilter;
import java.security.PrivateKey;
import javax.crypto.SecretKey;
import java.nio.file.Files;
import java.net.URL;
import java.net.HttpURLConnection;

/**
 * Unified GUI Application - Can run as Server or Client
 */
public class SecureFileSharingGUI extends JFrame {
    
    // UI Components
    private JPanel mainPanel;
    private CardLayout cardLayout;
    
    // Mode selection
    private JPanel modeSelectionPanel;
    private JButton serverModeBtn;
    private JButton clientModeBtn;
    
    // Server components
    private JPanel serverPanel;
    private JTextArea serverLogArea;
    private JButton stopServerBtn;
    private JButton remoteAccessBtn;
    private JLabel serverStatusLabel;
    private JLabel ngrokAddressLabel;
    private Server server;
    private Thread serverThread;
    private Process ngrokProcess;
    private Process sshTunnelProcess;
    
    // Client components
    private JPanel clientPanel;
    private JTabbedPane clientTabs;
    
    // Login panel
    private JPanel loginPanel;
    private JTextField usernameField;
    private JPasswordField passwordField;
    private JTextArea privateKeyArea;
    private JButton loginBtn;
    private JButton registerBtn;
    private JTextField serverAddressField;
    
    // Main client panel
    private JPanel mainClientPanel;
    private JLabel welcomeLabel;
    
    // Upload panel
    private JPanel uploadPanel;
    private JTextField uploadFileField;
    private JButton browseFileBtn;
    private JSpinner expiryHoursSpinner;
    private JSpinner maxDownloadsSpinner;
    private JButton uploadBtn;
    private JTextArea uploadLogArea;
    
    // Download panel
    private JPanel downloadPanel;
    private JTextField fileIdField;
    private JTextField accessKeyField;
    private JTextField downloadPathField;
    private JButton browseDownloadBtn;
    private JButton downloadBtn;
    private JTextArea downloadLogArea;
    
    // File list panel
    private JPanel fileListPanel;
    private JTable fileTable;
    private DefaultTableModel fileTableModel;
    private JButton refreshFilesBtn;
    private JButton deleteFileBtn;
    
    // Client connection
    private client.Client clientConnection;
    private User currentUser;
    private String privateKey;
    
    // Colors
    private final Color PRIMARY_COLOR = new Color(41, 128, 185);
    private final Color SECONDARY_COLOR = new Color(52, 152, 219);
    private final Color SUCCESS_COLOR = new Color(39, 174, 96);
    private final Color DANGER_COLOR = new Color(231, 76, 60);
    private final Color DARK_BG = new Color(44, 62, 80);
    private final Color LIGHT_BG = new Color(236, 240, 241);
    
    public SecureFileSharingGUI() {
        initializeUI();
    }
    
    private void initializeUI() {
        setTitle("Secure File Sharing System");
        setSize(1000, 700);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        
        // Set look and feel
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception e) {
            e.printStackTrace();
        }
        
        // Create main panel with CardLayout
        cardLayout = new CardLayout();
        mainPanel = new JPanel(cardLayout);
        
        // Create panels
        createModeSelectionPanel();
        createServerPanel();
        createClientPanel();
        
        // Add panels to main
        mainPanel.add(modeSelectionPanel, "MODE_SELECTION");
        mainPanel.add(serverPanel, "SERVER");
        mainPanel.add(clientPanel, "CLIENT");
        
        add(mainPanel);
        
        // Show mode selection first
        cardLayout.show(mainPanel, "MODE_SELECTION");
    }
    
    private void createModeSelectionPanel() {
        modeSelectionPanel = new JPanel(new GridBagLayout());
        modeSelectionPanel.setBackground(DARK_BG);
        
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(15, 15, 15, 15);
        
        // Title
        JLabel titleLabel = new JLabel("Secure File Sharing System");
        titleLabel.setFont(new Font("Arial", Font.BOLD, 32));
        titleLabel.setForeground(Color.WHITE);
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.gridwidth = 2;
        modeSelectionPanel.add(titleLabel, gbc);
        
        // Subtitle
        JLabel subtitleLabel = new JLabel("with Advanced Threat Protection");
        subtitleLabel.setFont(new Font("Arial", Font.ITALIC, 18));
        subtitleLabel.setForeground(LIGHT_BG);
        gbc.gridy = 1;
        modeSelectionPanel.add(subtitleLabel, gbc);
        
        // Mode selection label
        JLabel modeLabel = new JLabel("Select Mode:");
        modeLabel.setFont(new Font("Arial", Font.BOLD, 20));
        modeLabel.setForeground(Color.WHITE);
        gbc.gridy = 2;
        gbc.insets = new Insets(40, 15, 15, 15);
        modeSelectionPanel.add(modeLabel, gbc);
        
        // Server mode button
        serverModeBtn = createStyledButton("🖥️ SERVER MODE", PRIMARY_COLOR, 300, 80);
        serverModeBtn.setFont(new Font("Arial", Font.BOLD, 18));
        serverModeBtn.addActionListener(e -> startServerMode());
        gbc.gridy = 3;
        gbc.gridwidth = 1;
        gbc.insets = new Insets(15, 15, 15, 15);
        modeSelectionPanel.add(serverModeBtn, gbc);
        
        // Client mode button
        clientModeBtn = createStyledButton("👤 CLIENT MODE", SUCCESS_COLOR, 300, 80);
        clientModeBtn.setFont(new Font("Arial", Font.BOLD, 18));
        clientModeBtn.addActionListener(e -> startClientMode());
        gbc.gridx = 1;
        modeSelectionPanel.add(clientModeBtn, gbc);
        
        // Features label
        JLabel featuresLabel = new JLabel("<html><center>Features:<br>" +
            "• AES-256 Encryption<br>" +
            "• Self-Destructing Files<br>" +
            "• Honeypot Security<br>" +
            "• File Integrity Verification</center></html>");
        featuresLabel.setFont(new Font("Arial", Font.PLAIN, 14));
        featuresLabel.setForeground(LIGHT_BG);
        gbc.gridx = 0;
        gbc.gridy = 4;
        gbc.gridwidth = 2;
        gbc.insets = new Insets(30, 15, 15, 15);
        modeSelectionPanel.add(featuresLabel, gbc);
    }
    
    private void createServerPanel() {
        serverPanel = new JPanel(new BorderLayout(10, 10));
        serverPanel.setBackground(LIGHT_BG);
        serverPanel.setBorder(new EmptyBorder(15, 15, 15, 15));
        
        // Top panel
        JPanel topPanel = new JPanel(new BorderLayout());
        topPanel.setBackground(DARK_BG);
        topPanel.setBorder(new EmptyBorder(15, 15, 15, 15));
        
        JLabel serverTitle = new JLabel("🖥️ SERVER MODE");
        serverTitle.setFont(new Font("Arial", Font.BOLD, 24));
        serverTitle.setForeground(Color.WHITE);
        topPanel.add(serverTitle, BorderLayout.WEST);
        
        JButton backBtn = createStyledButton("← Back to Mode Selection", DANGER_COLOR, 200, 35);
        backBtn.addActionListener(e -> {
            if (server != null) {
                stopServer();
            }
            cardLayout.show(mainPanel, "MODE_SELECTION");
        });
        topPanel.add(backBtn, BorderLayout.EAST);
        
        serverPanel.add(topPanel, BorderLayout.NORTH);
        
        // Center panel - Server log
        JPanel centerPanel = new JPanel(new BorderLayout(10, 10));
        centerPanel.setBackground(LIGHT_BG);
        
        JLabel logLabel = new JLabel("Server Activity Log:");
        logLabel.setFont(new Font("Arial", Font.BOLD, 16));
        centerPanel.add(logLabel, BorderLayout.NORTH);
        
        serverLogArea = new JTextArea();
        serverLogArea.setEditable(false);
        serverLogArea.setFont(new Font("Consolas", Font.PLAIN, 12));
        serverLogArea.setBackground(Color.BLACK);
        serverLogArea.setForeground(Color.GREEN);
        JScrollPane logScroll = new JScrollPane(serverLogArea);
        logScroll.setBorder(BorderFactory.createLineBorder(DARK_BG, 2));
        centerPanel.add(logScroll, BorderLayout.CENTER);
        
        serverPanel.add(centerPanel, BorderLayout.CENTER);
        
        // Bottom panel
        JPanel bottomPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 20, 10));
        bottomPanel.setBackground(LIGHT_BG);
        
        serverStatusLabel = new JLabel("Status: Not Running");
        serverStatusLabel.setFont(new Font("Arial", Font.BOLD, 14));
        serverStatusLabel.setForeground(DANGER_COLOR);
        bottomPanel.add(serverStatusLabel);
        
        stopServerBtn = createStyledButton("Stop Server", DANGER_COLOR, 150, 40);
        stopServerBtn.setEnabled(false);
        stopServerBtn.addActionListener(e -> stopServer());
        bottomPanel.add(stopServerBtn);
        
        remoteAccessBtn = createStyledButton("🌐 Enable Remote Access", new Color(0, 153, 76), 220, 40);
        remoteAccessBtn.setEnabled(false);
        remoteAccessBtn.addActionListener(e -> {
            if (ngrokProcess != null && ngrokProcess.isAlive()) {
                stopRemoteAccess();
            } else {
                enableRemoteAccess();
            }
        });
        bottomPanel.add(remoteAccessBtn);
        
        // Ngrok address display (hidden until tunnel is active)
        ngrokAddressLabel = new JLabel("");
        ngrokAddressLabel.setFont(new Font("Consolas", Font.BOLD, 13));
        ngrokAddressLabel.setForeground(new Color(0, 200, 100));
        ngrokAddressLabel.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        ngrokAddressLabel.setToolTipText("Click to copy");
        ngrokAddressLabel.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent e) {
                Object addr = ngrokAddressLabel.getClientProperty("fullAddr");
                if (addr != null && !addr.toString().isEmpty()) {
                    java.awt.datatransfer.StringSelection sel =
                        new java.awt.datatransfer.StringSelection(addr.toString());
                    java.awt.Toolkit.getDefaultToolkit().getSystemClipboard().setContents(sel, null);
                    JOptionPane.showMessageDialog(null, "Address copied to clipboard!", "Copied", JOptionPane.INFORMATION_MESSAGE);
                }
            }
        });
        bottomPanel.add(ngrokAddressLabel);
        
        serverPanel.add(bottomPanel, BorderLayout.SOUTH);
    }
    
    private void createClientPanel() {
        clientPanel = new JPanel(new BorderLayout());
        clientPanel.setBackground(LIGHT_BG);
        
        // Create tabbed pane
        clientTabs = new JTabbedPane();
        clientTabs.setFont(new Font("Arial", Font.BOLD, 14));
        
        // Create sub-panels
        createLoginPanel();
        createMainClientPanel();
        createUploadPanel();
        createDownloadPanel();
        createFileListPanel();
        
        // Add tabs
        clientTabs.addTab("🔐 Login", loginPanel);
        clientTabs.addTab("📁 Dashboard", mainClientPanel);
        clientTabs.addTab("⬆️ Upload", uploadPanel);
        clientTabs.addTab("⬇️ Download", downloadPanel);
        clientTabs.addTab("📋 My Files", fileListPanel);
        
        // Disable tabs initially except login
        for (int i = 1; i < clientTabs.getTabCount(); i++) {
            clientTabs.setEnabledAt(i, false);
        }
        
        clientPanel.add(clientTabs, BorderLayout.CENTER);
        
        // Top panel with back button
        JPanel topPanel = new JPanel(new BorderLayout());
        topPanel.setBackground(DARK_BG);
        topPanel.setBorder(new EmptyBorder(15, 15, 15, 15));
        
        JLabel clientTitle = new JLabel("👤 CLIENT MODE");
        clientTitle.setFont(new Font("Arial", Font.BOLD, 24));
        clientTitle.setForeground(Color.WHITE);
        topPanel.add(clientTitle, BorderLayout.WEST);
        
        JButton backBtn = createStyledButton("← Back to Mode Selection", DANGER_COLOR, 200, 35);
        backBtn.addActionListener(e -> {
            if (clientConnection != null) {
                try {
                    clientConnection.disconnect();
                } catch (Exception ex) {}
            }
            // Reset client state
            currentUser = null;
            privateKey = null;
            for (int i = 1; i < clientTabs.getTabCount(); i++) {
                clientTabs.setEnabledAt(i, false);
            }
            clientTabs.setSelectedIndex(0);
            cardLayout.show(mainPanel, "MODE_SELECTION");
        });
        topPanel.add(backBtn, BorderLayout.EAST);
        
        clientPanel.add(topPanel, BorderLayout.NORTH);
    }
    
    private void createLoginPanel() {
        loginPanel = new JPanel(new GridBagLayout());
        loginPanel.setBackground(LIGHT_BG);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 10, 10, 10);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        
        // Server address
        gbc.gridx = 0;
        gbc.gridy = 0;
        JLabel serverLabel = new JLabel("Server Address:");
        serverLabel.setFont(new Font("Arial", Font.BOLD, 14));
        loginPanel.add(serverLabel, gbc);
        
        gbc.gridx = 1;
        gbc.gridwidth = 2;
        serverAddressField = new JTextField("localhost:5555");
        serverAddressField.setFont(new Font("Arial", Font.PLAIN, 14));
        loginPanel.add(serverAddressField, gbc);
        
        // Username
        gbc.gridx = 0;
        gbc.gridy = 1;
        gbc.gridwidth = 1;
        JLabel userLabel = new JLabel("Username:");
        userLabel.setFont(new Font("Arial", Font.BOLD, 14));
        loginPanel.add(userLabel, gbc);
        
        gbc.gridx = 1;
        gbc.gridwidth = 2;
        usernameField = new JTextField(20);
        usernameField.setFont(new Font("Arial", Font.PLAIN, 14));
        loginPanel.add(usernameField, gbc);
        
        // Password
        gbc.gridx = 0;
        gbc.gridy = 2;
        gbc.gridwidth = 1;
        JLabel passLabel = new JLabel("Password:");
        passLabel.setFont(new Font("Arial", Font.BOLD, 14));
        loginPanel.add(passLabel, gbc);
        
        gbc.gridx = 1;
        gbc.gridwidth = 2;
        passwordField = new JPasswordField(20);
        passwordField.setFont(new Font("Arial", Font.PLAIN, 14));
        loginPanel.add(passwordField, gbc);
        
        // Private Key
        gbc.gridx = 0;
        gbc.gridy = 3;
        gbc.gridwidth = 1;
        JLabel keyLabel = new JLabel("Private Key:");
        keyLabel.setFont(new Font("Arial", Font.BOLD, 14));
        loginPanel.add(keyLabel, gbc);
        
        gbc.gridx = 1;
        gbc.gridy = 3;
        gbc.gridwidth = 2;
        gbc.gridheight = 3;
        privateKeyArea = new JTextArea(5, 30);
        privateKeyArea.setFont(new Font("Consolas", Font.PLAIN, 11));
        privateKeyArea.setLineWrap(true);
        JScrollPane keyScroll = new JScrollPane(privateKeyArea);
        loginPanel.add(keyScroll, gbc);
        
        // Buttons
        gbc.gridx = 0;
        gbc.gridy = 6;
        gbc.gridwidth = 3;
        gbc.gridheight = 1;
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 20, 10));
        buttonPanel.setBackground(LIGHT_BG);
        
        registerBtn = createStyledButton("Register New Account", PRIMARY_COLOR, 180, 40);
        registerBtn.addActionListener(e -> handleRegister());
        buttonPanel.add(registerBtn);
        
        loginBtn = createStyledButton("Login", SUCCESS_COLOR, 180, 40);
        loginBtn.addActionListener(e -> handleLogin());
        buttonPanel.add(loginBtn);
        
        loginPanel.add(buttonPanel, gbc);
        
        // Info label
        gbc.gridy = 7;
        JLabel infoLabel = new JLabel("<html><i>Note: For login, paste your private key above.<br>For registration, leave private key empty.</i></html>");
        infoLabel.setFont(new Font("Arial", Font.ITALIC, 12));
        loginPanel.add(infoLabel, gbc);
    }
    
    private void createMainClientPanel() {
        mainClientPanel = new JPanel(new BorderLayout(20, 20));
        mainClientPanel.setBackground(LIGHT_BG);
        mainClientPanel.setBorder(new EmptyBorder(30, 30, 30, 30));
        
        // Welcome message
        welcomeLabel = new JLabel("<html><h1>Welcome to Secure File Sharing!</h1>" +
            "<p>Use the tabs above to upload, download, and manage your files.</p></html>");
        welcomeLabel.setFont(new Font("Arial", Font.PLAIN, 16));
        mainClientPanel.add(welcomeLabel, BorderLayout.NORTH);
        
        // Features panel
        JPanel featuresPanel = new JPanel(new GridLayout(2, 2, 20, 20));
        featuresPanel.setBackground(LIGHT_BG);
        
        featuresPanel.add(createFeatureCard("🔐 AES-256 Encryption", 
            "All files are encrypted with military-grade encryption"));
        featuresPanel.add(createFeatureCard("💣 Self-Destruct", 
            "Files automatically delete after set time or downloads"));
        featuresPanel.add(createFeatureCard("🎭 Honeypot Security", 
            "Advanced intrusion detection system"));
        featuresPanel.add(createFeatureCard("✓ Integrity Check", 
            "SHA-256 verification prevents tampering"));
        
        mainClientPanel.add(featuresPanel, BorderLayout.CENTER);
        
        // Logout button
        JButton logoutBtn = createStyledButton("Logout", DANGER_COLOR, 150, 40);
        logoutBtn.addActionListener(e -> handleLogout());
        JPanel bottomPanel = new JPanel(new FlowLayout(FlowLayout.CENTER));
        bottomPanel.setBackground(LIGHT_BG);
        bottomPanel.add(logoutBtn);
        mainClientPanel.add(bottomPanel, BorderLayout.SOUTH);
    }
    
    private JPanel createFeatureCard(String title, String description) {
        JPanel card = new JPanel(new BorderLayout(10, 10));
        card.setBackground(Color.WHITE);
        card.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(PRIMARY_COLOR, 2),
            new EmptyBorder(15, 15, 15, 15)
        ));
        
        JLabel titleLabel = new JLabel(title);
        titleLabel.setFont(new Font("Arial", Font.BOLD, 16));
        card.add(titleLabel, BorderLayout.NORTH);
        
        JLabel descLabel = new JLabel("<html>" + description + "</html>");
        descLabel.setFont(new Font("Arial", Font.PLAIN, 12));
        card.add(descLabel, BorderLayout.CENTER);
        
        return card;
    }
    
    private void createUploadPanel() {
        uploadPanel = new JPanel(new BorderLayout(15, 15));
        uploadPanel.setBackground(LIGHT_BG);
        uploadPanel.setBorder(new EmptyBorder(20, 20, 20, 20));
        
        // Form panel
        JPanel formPanel = new JPanel(new GridBagLayout());
        formPanel.setBackground(Color.WHITE);
        formPanel.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(PRIMARY_COLOR, 2),
            new EmptyBorder(20, 20, 20, 20)
        ));
        
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 10, 10, 10);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        
        // File selection
        gbc.gridx = 0;
        gbc.gridy = 0;
        JLabel fileLabel = new JLabel("Select File:");
        fileLabel.setFont(new Font("Arial", Font.BOLD, 14));
        formPanel.add(fileLabel, gbc);
        
        gbc.gridx = 1;
        gbc.weightx = 1.0;
        uploadFileField = new JTextField();
        uploadFileField.setFont(new Font("Arial", Font.PLAIN, 14));
        formPanel.add(uploadFileField, gbc);
        
        gbc.gridx = 2;
        gbc.weightx = 0;
        browseFileBtn = createStyledButton("Browse", SECONDARY_COLOR, 100, 30);
        browseFileBtn.addActionListener(e -> browseFile());
        formPanel.add(browseFileBtn, gbc);
        
        // Expiry hours
        gbc.gridx = 0;
        gbc.gridy = 1;
        JLabel expiryLabel = new JLabel("Expiry (hours):");
        expiryLabel.setFont(new Font("Arial", Font.BOLD, 14));
        formPanel.add(expiryLabel, gbc);
        
        gbc.gridx = 1;
        expiryHoursSpinner = new JSpinner(new SpinnerNumberModel(0, 0, 720, 1));
        expiryHoursSpinner.setFont(new Font("Arial", Font.PLAIN, 14));
        formPanel.add(expiryHoursSpinner, gbc);
        
        gbc.gridx = 2;
        JLabel expiryInfo = new JLabel("(0 = no expiry)");
        expiryInfo.setFont(new Font("Arial", Font.ITALIC, 12));
        formPanel.add(expiryInfo, gbc);
        
        // Max downloads
        gbc.gridx = 0;
        gbc.gridy = 2;
        JLabel downloadsLabel = new JLabel("Max Downloads:");
        downloadsLabel.setFont(new Font("Arial", Font.BOLD, 14));
        formPanel.add(downloadsLabel, gbc);
        
        gbc.gridx = 1;
        maxDownloadsSpinner = new JSpinner(new SpinnerNumberModel(-1, -1, 1000, 1));
        maxDownloadsSpinner.setFont(new Font("Arial", Font.PLAIN, 14));
        formPanel.add(maxDownloadsSpinner, gbc);
        
        gbc.gridx = 2;
        JLabel downloadInfo = new JLabel("(-1 = unlimited)");
        downloadInfo.setFont(new Font("Arial", Font.ITALIC, 12));
        formPanel.add(downloadInfo, gbc);
        
        // Upload button
        gbc.gridx = 0;
        gbc.gridy = 3;
        gbc.gridwidth = 3;
        uploadBtn = createStyledButton("⬆️ Upload File", SUCCESS_COLOR, 200, 45);
        uploadBtn.setFont(new Font("Arial", Font.BOLD, 16));
        uploadBtn.addActionListener(e -> handleUpload());
        formPanel.add(uploadBtn, gbc);
        
        uploadPanel.add(formPanel, BorderLayout.NORTH);
        
        // Log area
        JPanel logPanel = new JPanel(new BorderLayout(10, 10));
        logPanel.setBackground(LIGHT_BG);
        
        JLabel logLabel = new JLabel("Upload Log:");
        logLabel.setFont(new Font("Arial", Font.BOLD, 14));
        logPanel.add(logLabel, BorderLayout.NORTH);
        
        uploadLogArea = new JTextArea();
        uploadLogArea.setEditable(false);
        uploadLogArea.setFont(new Font("Consolas", Font.PLAIN, 12));
        JScrollPane logScroll = new JScrollPane(uploadLogArea);
        logPanel.add(logScroll, BorderLayout.CENTER);
        
        uploadPanel.add(logPanel, BorderLayout.CENTER);
    }
    
    private void createDownloadPanel() {
        downloadPanel = new JPanel(new BorderLayout(15, 15));
        downloadPanel.setBackground(LIGHT_BG);
        downloadPanel.setBorder(new EmptyBorder(20, 20, 20, 20));
        
        // Form panel
        JPanel formPanel = new JPanel(new GridBagLayout());
        formPanel.setBackground(Color.WHITE);
        formPanel.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(PRIMARY_COLOR, 2),
            new EmptyBorder(20, 20, 20, 20)
        ));
        
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 10, 10, 10);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        
        // Access Key only — no file ID needed
        gbc.gridx = 0;
        gbc.gridy = 0;
        JLabel keyLabel = new JLabel("Access Key:");
        keyLabel.setFont(new Font("Arial", Font.BOLD, 14));
        formPanel.add(keyLabel, gbc);

        gbc.gridx = 1;
        gbc.gridwidth = 2;
        gbc.weightx = 1.0;
        accessKeyField = new JTextField();
        accessKeyField.setFont(new Font("Arial", Font.PLAIN, 14));
        accessKeyField.setToolTipText("Enter the access key you received when the file was uploaded or shared");
        formPanel.add(accessKeyField, gbc);

        // Download path
        gbc.gridx = 0;
        gbc.gridy = 1;
        gbc.gridwidth = 1;
        gbc.weightx = 0;
        JLabel pathLabel = new JLabel("Download To:");
        pathLabel.setFont(new Font("Arial", Font.BOLD, 14));
        formPanel.add(pathLabel, gbc);
        
        gbc.gridx = 1;
        gbc.weightx = 1.0;
        downloadPathField = new JTextField(System.getProperty("user.home") + "/Downloads");
        downloadPathField.setFont(new Font("Arial", Font.PLAIN, 14));
        formPanel.add(downloadPathField, gbc);
        
        gbc.gridx = 2;
        gbc.weightx = 0;
        browseDownloadBtn = createStyledButton("Browse", SECONDARY_COLOR, 100, 30);
        browseDownloadBtn.addActionListener(e -> browseDownloadPath());
        formPanel.add(browseDownloadBtn, gbc);
        
        // Download button
        gbc.gridx = 0;
        gbc.gridy = 2;
        gbc.gridwidth = 3;
        downloadBtn = createStyledButton("⬇️ Download File", SUCCESS_COLOR, 200, 45);
        downloadBtn.setFont(new Font("Arial", Font.BOLD, 16));
        downloadBtn.addActionListener(e -> handleDownload());
        formPanel.add(downloadBtn, gbc);
        
        downloadPanel.add(formPanel, BorderLayout.NORTH);
        
        // Log area
        JPanel logPanel = new JPanel(new BorderLayout(10, 10));
        logPanel.setBackground(LIGHT_BG);
        
        JLabel logLabel = new JLabel("Download Log:");
        logLabel.setFont(new Font("Arial", Font.BOLD, 14));
        logPanel.add(logLabel, BorderLayout.NORTH);
        
        downloadLogArea = new JTextArea();
        downloadLogArea.setEditable(false);
        downloadLogArea.setFont(new Font("Consolas", Font.PLAIN, 12));
        JScrollPane logScroll = new JScrollPane(downloadLogArea);
        logPanel.add(logScroll, BorderLayout.CENTER);
        
        downloadPanel.add(logPanel, BorderLayout.CENTER);
    }
    
    private void createFileListPanel() {
        fileListPanel = new JPanel(new BorderLayout(15, 15));
        fileListPanel.setBackground(LIGHT_BG);
        fileListPanel.setBorder(new EmptyBorder(20, 20, 20, 20));
        
        // Top panel with buttons
        JPanel topPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 10));
        topPanel.setBackground(LIGHT_BG);
        
        refreshFilesBtn = createStyledButton("🔄 Refresh", PRIMARY_COLOR, 120, 35);
        refreshFilesBtn.addActionListener(e -> refreshFileList());
        topPanel.add(refreshFilesBtn);
        
        deleteFileBtn = createStyledButton("🗑️ Delete Selected", DANGER_COLOR, 150, 35);
        deleteFileBtn.addActionListener(e -> handleDeleteFile());
        topPanel.add(deleteFileBtn);
        
        fileListPanel.add(topPanel, BorderLayout.NORTH);
        
        // Table
        String[] columns = {"File ID", "File Name", "Downloads", "Expiry Time", "Status"};
        fileTableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        
        fileTable = new JTable(fileTableModel);
        fileTable.setFont(new Font("Arial", Font.PLAIN, 12));
        fileTable.setRowHeight(25);
        fileTable.getTableHeader().setFont(new Font("Arial", Font.BOLD, 12));
        fileTable.getTableHeader().setBackground(PRIMARY_COLOR);
        fileTable.getTableHeader().setForeground(Color.WHITE);
        fileTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        
        JScrollPane tableScroll = new JScrollPane(fileTable);
        fileListPanel.add(tableScroll, BorderLayout.CENTER);
    }
    
    private JButton createStyledButton(String text, Color bgColor, int width, int height) {
        JButton btn = new JButton(text);
        btn.setPreferredSize(new Dimension(width, height));
        btn.setBackground(bgColor);
        btn.setForeground(Color.WHITE);
        btn.setFont(new Font("Arial", Font.BOLD, 14));
        btn.setFocusPainted(false);
        btn.setBorderPainted(false);
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        
        // Hover effect
        btn.addMouseListener(new MouseAdapter() {
            public void mouseEntered(MouseEvent e) {
                btn.setBackground(bgColor.brighter());
            }
            public void mouseExited(MouseEvent e) {
                btn.setBackground(bgColor);
            }
        });
        
        return btn;
    }
    
    // SERVER MODE METHODS
    
    private void startServerMode() {
        cardLayout.show(mainPanel, "SERVER");
        appendServerLog("═══════════════════════════════════════════════════");
        appendServerLog("   SECURE FILE SHARING SERVER");
        appendServerLog("═══════════════════════════════════════════════════");
        appendServerLog("Initializing server...");
        
        serverThread = new Thread(() -> {
            try {
                server = new Server();
                server.setLogCallback(this::appendServerLog);
                SwingUtilities.invokeLater(() -> {
                    serverStatusLabel.setText("Status: Running on Port 5555");
                    serverStatusLabel.setForeground(SUCCESS_COLOR);
                    stopServerBtn.setEnabled(true);
                    remoteAccessBtn.setEnabled(true);
                });
                server.start();
            } catch (Exception e) {
                appendServerLog("ERROR: " + e.getMessage());
                e.printStackTrace();
            }
        });
        serverThread.start();
    }
    
    private void stopServer() {
        if (server != null) {
            appendServerLog("Stopping server...");
            server.shutdown();
            server = null;
            serverStatusLabel.setText("Status: Stopped");
            serverStatusLabel.setForeground(DANGER_COLOR);
            stopServerBtn.setEnabled(false);
            remoteAccessBtn.setEnabled(false);
            stopRemoteAccess();
        }
    }
    
    private void enableRemoteAccess() {
        remoteAccessBtn.setEnabled(false);
        remoteAccessBtn.setText("🌐 Connecting...");
        appendServerLog("Starting ngrok tunnel on port 5555...");
        
        new Thread(() -> {
            try {
                // Resolve ngrok - check local folder first (both .exe for Windows and plain for Linux/Mac)
                boolean isWindows = System.getProperty("os.name").toLowerCase().contains("win");
                String ngrokBin = isWindows ? "ngrok.exe" : "ngrok";
                File localNgrok = new File(System.getProperty("user.dir"), ngrokBin);
                String ngrokPath;
                if (localNgrok.exists()) {
                    ngrokPath = localNgrok.getAbsolutePath();
                    appendServerLog("Looking for ngrok at: " + ngrokPath);
                } else {
                    ngrokPath = "ngrok";
                    appendServerLog("Looking for ngrok at: system PATH");
                }
                
                try {
                    ProcessBuilder pb;
                    if (isWindows) {
                        pb = new ProcessBuilder("cmd", "/c", ngrokPath, "tcp", "5555");
                    } else {
                        pb = new ProcessBuilder(ngrokPath, "tcp", "5555");
                    }
                    pb.redirectErrorStream(true);
                    ngrokProcess = pb.start();
                } catch (IOException launchEx) {
                    appendServerLog("ERROR: Could not launch ngrok: " + launchEx.getMessage());
                    appendServerLog("Make sure ngrok" + (isWindows ? ".exe" : "") + " is in the SecureFileSharing folder or on your PATH.");
                    appendServerLog("Download ngrok from: https://ngrok.com/download");
                    SwingUtilities.invokeLater(() -> {
                        remoteAccessBtn.setText("🌐 Enable Remote Access");
                        remoteAccessBtn.setEnabled(true);
                    });
                    return;
                }
                
                // Drain ngrok output in a background thread so the process never blocks on a full pipe
                final StringBuilder ngrokOutput = new StringBuilder();
                final Process capturedProcess = ngrokProcess;
                Thread outputDrainer = new Thread(() -> {
                    try (BufferedReader br = new BufferedReader(
                            new InputStreamReader(capturedProcess.getInputStream()))) {
                        String line;
                        while ((line = br.readLine()) != null) {
                            ngrokOutput.append(line).append("\n");
                        }
                    } catch (IOException ignored) {}
                });
                outputDrainer.setDaemon(true);
                outputDrainer.start();
                
                // Wait for ngrok to establish tunnel
                appendServerLog("Waiting for tunnel to establish...");
                Thread.sleep(5000);
                
                // Check if ngrok is still running
                if (!ngrokProcess.isAlive()) {
                    String output = ngrokOutput.toString().trim();
                    appendServerLog("ERROR: ngrok exited unexpectedly.");
                    if (!output.isEmpty()) {
                        appendServerLog("── ngrok output ──────────────────────────");
                        for (String line : output.split("\n")) {
                            appendServerLog("  " + line);
                        }
                        appendServerLog("──────────────────────────────────────────");
                    }
                    boolean cardError = output.contains("ERR_NGROK_8013")
                                     || output.toLowerCase().contains("credit")
                                     || output.toLowerCase().contains("debit");
                    boolean authError = !cardError && (output.toLowerCase().contains("authtoken")
                                     || output.toLowerCase().contains("auth token")
                                     || output.toLowerCase().contains("authentication")
                                     || output.isEmpty());
                    if (cardError) {
                        appendServerLog("→ ngrok TCP tunnels require a card on file (even free accounts).");
                        appendServerLog("→ Switching to serveo.net — free TCP tunnelling via SSH, no account needed.");
                        SwingUtilities.invokeLater(() -> {
                            int choice = JOptionPane.showConfirmDialog(
                                SecureFileSharingGUI.this,
                                "<html><b>ngrok requires a credit/debit card for TCP tunnels (ERR_NGROK_8013).</b><br><br>"
                                + "Would you like to use <b>serveo.net</b> instead?<br>"
                                + "serveo.net is a free SSH-based TCP tunnel — no account, no card required.<br>"
                                + "It only needs SSH, which is already installed on your system.</html>",
                                "Switch to serveo.net?",
                                JOptionPane.YES_NO_OPTION,
                                JOptionPane.WARNING_MESSAGE
                            );
                            if (choice == JOptionPane.YES_OPTION) {
                                enableServeoTunnel();
                            } else {
                                remoteAccessBtn.setText("🌐 Enable Remote Access");
                                remoteAccessBtn.setEnabled(true);
                            }
                        });
                    } else if (authError) {
                        appendServerLog("→ Your ngrok auth token is missing or invalid.");
                        appendServerLog("  Get a free token at: https://dashboard.ngrok.com/get-started/your-authtoken");
                        SwingUtilities.invokeLater(() -> {
                            int choice = JOptionPane.showConfirmDialog(
                                SecureFileSharingGUI.this,
                                "<html><b>ngrok requires an auth token.</b><br><br>"
                                + "Get your free token at:<br>"
                                + "<tt>https://dashboard.ngrok.com/get-started/your-authtoken</tt><br><br>"
                                + "Would you like to enter your auth token now?</html>",
                                "ngrok Auth Token Required",
                                JOptionPane.YES_NO_OPTION,
                                JOptionPane.WARNING_MESSAGE
                            );
                            if (choice == JOptionPane.YES_OPTION) {
                                configureNgrokAuthToken();
                            } else {
                                remoteAccessBtn.setText("🌐 Enable Remote Access");
                                remoteAccessBtn.setEnabled(true);
                            }
                        });
                    } else {
                        SwingUtilities.invokeLater(() -> {
                            remoteAccessBtn.setText("🌐 Enable Remote Access");
                            remoteAccessBtn.setEnabled(true);
                        });
                    }
                    return;
                }
                
                // Query ngrok local API for tunnel info
                String json = "";
                try {
                    URL url = new URL("http://localhost:4040/api/tunnels");
                    HttpURLConnection conn = (HttpURLConnection) url.openConnection();
                    conn.setConnectTimeout(4000);
                    conn.setReadTimeout(4000);
                    StringBuilder response = new StringBuilder();
                    try (BufferedReader br = new BufferedReader(
                            new InputStreamReader(conn.getInputStream()))) {
                        String line;
                        while ((line = br.readLine()) != null) response.append(line);
                    }
                    json = response.toString();
                } catch (IOException apiEx) {
                    appendServerLog("ERROR: Could not reach ngrok API at localhost:4040");
                    appendServerLog("ngrok may still be starting — try clicking Enable Remote Access again in a few seconds.");
                    SwingUtilities.invokeLater(() -> {
                        remoteAccessBtn.setText("🌐 Enable Remote Access");
                        remoteAccessBtn.setEnabled(true);
                    });
                    return;
                }
                int idx = json.indexOf("\"public_url\":\"tcp://");
                if (idx == -1) idx = json.indexOf("\"public_url\":\"tcp:\\/\\/");
                String publicAddr = "";
                if (idx != -1) {
                    int start = json.indexOf("tcp://", idx) + 6;
                    // handle escaped slashes
                    if (start == idx + 6 - 6) start = json.indexOf("tcp:\\/\\/", idx) + 8;
                    else start = json.indexOf("tcp://", idx) + 6;
                    int end = json.indexOf("\"", start);
                    if (end == -1) end = json.indexOf("\\", start);
                    publicAddr = json.substring(start, end).replace("\\/", "/");
                }
                
                if (publicAddr.isEmpty()) {
                    appendServerLog("ERROR: Could not read ngrok tunnel address.");
                    appendServerLog("Make sure ngrok is installed and on your PATH.");
                    appendServerLog("Download: https://ngrok.com/download");
                    SwingUtilities.invokeLater(() -> {
                        remoteAccessBtn.setText("🌐 Enable Remote Access");
                        remoteAccessBtn.setEnabled(true);
                    });
                    return;
                }
                
                // Split into host:port for display
                String[] parts = publicAddr.split(":");
                String host = parts[0];
                String port = parts.length > 1 ? parts[1] : "5555";
                String displayAddr = host + "  :  " + port;
                
                appendServerLog("━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━");
                appendServerLog("  REMOTE ACCESS ENABLED!");
                appendServerLog("  Host : " + host);
                appendServerLog("  Port : " + port);
                appendServerLog("  Share these with your friend for CLIENT MODE");
                appendServerLog("━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━");
                
                final String finalAddr = publicAddr;
                SwingUtilities.invokeLater(() -> {
                    ngrokAddressLabel.setText("🔗 " + displayAddr + "  (click to copy)");
                    ngrokAddressLabel.putClientProperty("fullAddr", finalAddr);
                    remoteAccessBtn.setText("🌐 Disable Remote Access");
                    remoteAccessBtn.setBackground(DANGER_COLOR);
                    remoteAccessBtn.setEnabled(true);
                });
                
            } catch (Exception e) {
                appendServerLog("ERROR: Unexpected error: " + e.getMessage());
                appendServerLog("ERROR starting remote access: " + e.getMessage());
                SwingUtilities.invokeLater(() -> {
                    remoteAccessBtn.setText("🌐 Enable Remote Access");
                    remoteAccessBtn.setEnabled(true);
                });
            }
        }).start();
    }
    
    private void stopRemoteAccess() {
        if (ngrokProcess != null && ngrokProcess.isAlive()) {
            ngrokProcess.destroy();
            ngrokProcess = null;
            appendServerLog("Remote access (ngrok) stopped.");
        }
        if (sshTunnelProcess != null && sshTunnelProcess.isAlive()) {
            sshTunnelProcess.destroy();
            sshTunnelProcess = null;
            appendServerLog("Remote access (serveo.net) stopped.");
        }
        SwingUtilities.invokeLater(() -> {
            ngrokAddressLabel.setText("");
            remoteAccessBtn.setText("🌐 Enable Remote Access");
            remoteAccessBtn.setBackground(new Color(0, 153, 76));
        });
    }
    
    /**
     * Opens a free TCP tunnel via serveo.net using SSH (no account or card needed).
     * SSH is built into Windows 10+, macOS, and all Linux distros.
     * Command: ssh -o StrictHostKeyChecking=no -R 0:localhost:5555 serveo.net
     * serveo prints: "Forwarding TCP connections from serveo.net:XXXXX"
     */
    private void enableServeoTunnel() {
        remoteAccessBtn.setEnabled(false);
        remoteAccessBtn.setText("🌐 Connecting (serveo.net)...");
        appendServerLog("Starting serveo.net SSH tunnel on port 5555...");

        new Thread(() -> {
            try {
                ProcessBuilder pb = new ProcessBuilder(
                    "ssh", "-o", "StrictHostKeyChecking=no",
                           "-o", "ServerAliveInterval=30",
                           "-R", "0:localhost:5555",
                    "serveo.net"
                );
                pb.redirectErrorStream(true);
                sshTunnelProcess = pb.start();

                final StringBuilder sshOutput = new StringBuilder();
                final Process captured = sshTunnelProcess;
                // Read SSH output line-by-line; serveo prints the tunnel address quickly
                try (BufferedReader br = new BufferedReader(
                        new InputStreamReader(captured.getInputStream()))) {
                    String line;
                    while ((line = br.readLine()) != null) {
                        sshOutput.append(line).append("\n");
                        appendServerLog("[serveo] " + line);

                        // serveo.net prints: "Forwarding TCP connections from serveo.net:PORT"
                        if (line.contains("Forwarding TCP connections from")) {
                            String addr = "";
                            int idx = line.indexOf("serveo.net:");
                            if (idx != -1) {
                                addr = line.substring(idx).trim();
                                // strip trailing dot/period if present
                                if (addr.endsWith(".")) addr = addr.substring(0, addr.length() - 1);
                            }
                            if (!addr.isEmpty()) {
                                final String finalAddr = addr;
                                final String displayAddr = finalAddr;
                                appendServerLog("✔ Tunnel active: " + finalAddr);
                                appendServerLog("  Share this address with remote clients.");
                                SwingUtilities.invokeLater(() -> {
                                    ngrokAddressLabel.setText("🔗 " + displayAddr + "  (click to copy)");
                                    ngrokAddressLabel.putClientProperty("fullAddr", finalAddr);
                                    remoteAccessBtn.setText("🌐 Disable Remote Access");
                                    remoteAccessBtn.setBackground(new Color(180, 0, 0));
                                    remoteAccessBtn.setEnabled(true);
                                });
                                // Keep draining output so the SSH process doesn't block
                                while ((line = br.readLine()) != null) {
                                    appendServerLog("[serveo] " + line);
                                }
                                return;
                            }
                        }
                        // Detect serveo errors
                        if (line.toLowerCase().contains("connection refused")
                                || line.toLowerCase().contains("permission denied")
                                || line.toLowerCase().contains("no route to host")) {
                            appendServerLog("ERROR: serveo.net rejected the connection: " + line);
                            break;
                        }
                    }
                }

                // If we get here the process ended without a tunnel address
                if (!captured.isAlive()) {
                    appendServerLog("ERROR: serveo.net SSH connection closed unexpectedly.");
                    appendServerLog("  • Make sure you are connected to the internet.");
                    appendServerLog("  • Try again in a few seconds (serveo.net is occasionally busy).");
                }
                SwingUtilities.invokeLater(() -> {
                    ngrokAddressLabel.setText("");
                    remoteAccessBtn.setText("🌐 Enable Remote Access");
                    remoteAccessBtn.setBackground(new Color(0, 153, 76));
                    remoteAccessBtn.setEnabled(true);
                });
            } catch (IOException e) {
                appendServerLog("ERROR: Could not launch SSH: " + e.getMessage());
                appendServerLog("  SSH is required for serveo.net tunnelling.");
                appendServerLog("  Windows 10+: SSH is built-in. Linux/macOS: install openssh-client.");
                SwingUtilities.invokeLater(() -> {
                    remoteAccessBtn.setText("🌐 Enable Remote Access");
                    remoteAccessBtn.setEnabled(true);
                });
            } catch (Exception e) {
                appendServerLog("ERROR: Unexpected error starting serveo tunnel: " + e.getMessage());
                SwingUtilities.invokeLater(() -> {
                    remoteAccessBtn.setText("🌐 Enable Remote Access");
                    remoteAccessBtn.setEnabled(true);
                });
            }
        }).start();
    }

    /**
     * "ngrok config add-authtoken <token>", then retries enableRemoteAccess().
     */
    private void configureNgrokAuthToken() {
        JTextField tokenField = new JTextField(40);
        tokenField.setFont(new Font("Consolas", Font.PLAIN, 12));
        Object[] message = {
            "<html>Paste your ngrok auth token below.<br>"
            + "Get it free at: <tt>https://dashboard.ngrok.com/get-started/your-authtoken</tt></html>",
            tokenField
        };
        int result = JOptionPane.showConfirmDialog(
            this, message, "Configure ngrok Auth Token",
            JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE
        );
        if (result != JOptionPane.OK_OPTION) {
            remoteAccessBtn.setText("🌐 Enable Remote Access");
            remoteAccessBtn.setEnabled(true);
            return;
        }
        String token = tokenField.getText().trim();
        if (token.isEmpty()) {
            JOptionPane.showMessageDialog(this, "No token entered. Remote access cancelled.",
                "Cancelled", JOptionPane.WARNING_MESSAGE);
            remoteAccessBtn.setText("🌐 Enable Remote Access");
            remoteAccessBtn.setEnabled(true);
            return;
        }
        appendServerLog("Saving ngrok auth token...");
        new Thread(() -> {
            try {
                boolean isWindows = System.getProperty("os.name").toLowerCase().contains("win");
                String ngrokBin = isWindows ? "ngrok.exe" : "ngrok";
                File localNgrok = new File(System.getProperty("user.dir"), ngrokBin);
                String ngrokPath = localNgrok.exists() ? localNgrok.getAbsolutePath() : "ngrok";
                ProcessBuilder pb;
                if (isWindows) {
                    pb = new ProcessBuilder("cmd", "/c", ngrokPath, "config", "add-authtoken", token);
                } else {
                    pb = new ProcessBuilder(ngrokPath, "config", "add-authtoken", token);
                }
                pb.redirectErrorStream(true);
                Process p = pb.start();
                StringBuilder out = new StringBuilder();
                try (BufferedReader br = new BufferedReader(new InputStreamReader(p.getInputStream()))) {
                    String line;
                    while ((line = br.readLine()) != null) out.append(line).append("\n");
                }
                int exitCode = p.waitFor();
                String output = out.toString().trim();
                if (exitCode == 0) {
                    appendServerLog("✔ Auth token saved. Retrying remote access...");
                    if (!output.isEmpty()) appendServerLog("  " + output);
                    SwingUtilities.invokeLater(this::enableRemoteAccess);
                } else {
                    appendServerLog("ERROR: Failed to save auth token (exit code " + exitCode + ").");
                    if (!output.isEmpty()) appendServerLog("  " + output);
                    SwingUtilities.invokeLater(() -> {
                        remoteAccessBtn.setText("🌐 Enable Remote Access");
                        remoteAccessBtn.setEnabled(true);
                    });
                }
            } catch (Exception ex) {
                appendServerLog("ERROR: Could not run 'ngrok config add-authtoken': " + ex.getMessage());
                SwingUtilities.invokeLater(() -> {
                    remoteAccessBtn.setText("🌐 Enable Remote Access");
                    remoteAccessBtn.setEnabled(true);
                });
            }
        }).start();
    }

    private void appendServerLog(String message) {
        SwingUtilities.invokeLater(() -> {
            serverLogArea.append(message + "\n");
            serverLogArea.setCaretPosition(serverLogArea.getDocument().getLength());
        });
    }
    
    // CLIENT MODE METHODS
    
    private void startClientMode() {
        cardLayout.show(mainPanel, "CLIENT");
    }
    
    private void handleRegister() {
        String username = usernameField.getText().trim();
        String password = new String(passwordField.getPassword());
        
        if (username.isEmpty() || password.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please enter username and password", 
                "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }
        
        try {
            if (clientConnection == null || !clientConnection.isConnected()) {
                String[] serverParts = serverAddressField.getText().split(":");
                String host = serverParts[0];
                int port = Integer.parseInt(serverParts[1]);
                clientConnection = new client.Client(host, port);
                if (!clientConnection.connect()) {
                    JOptionPane.showMessageDialog(this, "Failed to connect to server", 
                        "Connection Error", JOptionPane.ERROR_MESSAGE);
                    return;
                }
            }
            
            Map<String, String> result = clientConnection.register(username, password);
            if (result != null) {
                String privKey = result.get("privateKey");
                String pubKey = result.get("publicKey");
                
                JTextArea keyArea = new JTextArea(10, 50);
                keyArea.setText("PRIVATE KEY (Save this securely!):\n" + privKey + "\n\n" +
                              "PUBLIC KEY:\n" + pubKey);
                keyArea.setEditable(false);
                keyArea.setLineWrap(true);
                
                JScrollPane scrollPane = new JScrollPane(keyArea);
                scrollPane.setPreferredSize(new Dimension(500, 250));
                
                int option = JOptionPane.showConfirmDialog(this, scrollPane, 
                    "Registration Successful - SAVE YOUR PRIVATE KEY!", 
                    JOptionPane.OK_CANCEL_OPTION, JOptionPane.INFORMATION_MESSAGE);
                
                if (option == JOptionPane.OK_OPTION) {
                    // Ask to save to file
                    JFileChooser fileChooser = new JFileChooser();
                    fileChooser.setSelectedFile(new File(username + "_private.key"));
                    if (fileChooser.showSaveDialog(this) == JFileChooser.APPROVE_OPTION) {
                        File file = fileChooser.getSelectedFile();
                        try (FileWriter writer = new FileWriter(file)) {
                            writer.write(privKey);
                            JOptionPane.showMessageDialog(this, 
                                "Private key saved to: " + file.getAbsolutePath(),
                                "Success", JOptionPane.INFORMATION_MESSAGE);
                        }
                    }
                }
                
                // Clear fields
                usernameField.setText("");
                passwordField.setText("");
            } else {
                JOptionPane.showMessageDialog(this, "Registration failed. Username may already exist.", 
                    "Error", JOptionPane.ERROR_MESSAGE);
            }
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Error: " + e.getMessage(), 
                "Error", JOptionPane.ERROR_MESSAGE);
            e.printStackTrace();
        }
    }
    
    private void handleLogin() {
        String username = usernameField.getText().trim();
        String password = new String(passwordField.getPassword());
        String privKey = privateKeyArea.getText().trim();
        
        if (username.isEmpty() || password.isEmpty() || privKey.isEmpty()) {
            JOptionPane.showMessageDialog(this, 
                "Please enter username, password, and private key", 
                "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }
        
        try {
            if (clientConnection == null || !clientConnection.isConnected()) {
                String[] serverParts = serverAddressField.getText().split(":");
                String host = serverParts[0];
                int port = Integer.parseInt(serverParts[1]);
                clientConnection = new client.Client(host, port);
                if (!clientConnection.connect()) {
                    JOptionPane.showMessageDialog(this, "Failed to connect to server", 
                        "Connection Error", JOptionPane.ERROR_MESSAGE);
                    return;
                }
            }
            
            User user = clientConnection.login(username, password, privKey);
            if (user != null) {
                currentUser = user;
                privateKey = privKey;
                
                // Enable all tabs
                for (int i = 1; i < clientTabs.getTabCount(); i++) {
                    clientTabs.setEnabledAt(i, true);
                }
                
                // Update welcome message
                welcomeLabel.setText("<html><h1>Welcome, " + currentUser.getUsername() + "!</h1>" +
                    "<p>Use the tabs above to upload, download, and manage your files.</p></html>");
                
                // Switch to dashboard
                clientTabs.setSelectedIndex(1);
                
                JOptionPane.showMessageDialog(this, "Login successful!", 
                    "Success", JOptionPane.INFORMATION_MESSAGE);
                
                // Load files
                refreshFileList();
            } else {
                JOptionPane.showMessageDialog(this, "Login failed. Check your credentials.", 
                    "Error", JOptionPane.ERROR_MESSAGE);
            }
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Error: " + e.getMessage(), 
                "Error", JOptionPane.ERROR_MESSAGE);
            e.printStackTrace();
        }
    }
    
    private void handleLogout() {
        try {
            if (clientConnection != null) {
                clientConnection.logout();
                clientConnection.disconnect();
            }
        } catch (Exception e) {}
        
        currentUser = null;
        privateKey = null;
        clientConnection = null;
        
        // Disable tabs
        for (int i = 1; i < clientTabs.getTabCount(); i++) {
            clientTabs.setEnabledAt(i, false);
        }
        
        // Clear fields
        usernameField.setText("");
        passwordField.setText("");
        privateKeyArea.setText("");
        
        // Go back to login
        clientTabs.setSelectedIndex(0);
        
        JOptionPane.showMessageDialog(this, "Logged out successfully", 
            "Success", JOptionPane.INFORMATION_MESSAGE);
    }
    
    private void browseFile() {
        JFileChooser fileChooser = new JFileChooser();
        if (fileChooser.showOpenDialog(this) == JFileChooser.APPROVE_OPTION) {
            uploadFileField.setText(fileChooser.getSelectedFile().getAbsolutePath());
        }
    }
    
    private void browseDownloadPath() {
        JFileChooser fileChooser = new JFileChooser();
        fileChooser.setFileSelectionMode(JFileChooser.DIRECTORIES_ONLY);
        if (fileChooser.showOpenDialog(this) == JFileChooser.APPROVE_OPTION) {
            downloadPathField.setText(fileChooser.getSelectedFile().getAbsolutePath());
        }
    }
    
    private void handleUpload() {
        String filePath = uploadFileField.getText().trim();
        if (filePath.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please select a file to upload", 
                "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }
        
        File file = new File(filePath);
        if (!file.exists()) {
            JOptionPane.showMessageDialog(this, "File not found", 
                "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }
        
        int expiryHours = (int) expiryHoursSpinner.getValue();
        int maxDownloads = (int) maxDownloadsSpinner.getValue();
        
        uploadLogArea.append("Uploading file...\n");
        
        // Upload in background thread
        new Thread(() -> {
            try {
                FileMetadata metadata = clientConnection.uploadFile(
                    file, expiryHours, maxDownloads, currentUser, privateKey);
                
                if (metadata != null) {
                    SwingUtilities.invokeLater(() -> {
                        uploadLogArea.append("✓ Upload successful!\n");
                        uploadLogArea.append("  File ID: " + metadata.getFileId() + "\n");
                        if (metadata.getExpiryTime() != null) {
                            uploadLogArea.append("  Expires at: " + 
                                metadata.getExpiryTime().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm")) + "\n");
                        }
                        if (metadata.getMaxDownloads() != -1) {
                            uploadLogArea.append("  Max downloads: " + metadata.getMaxDownloads() + "\n");
                        }
                        uploadLogArea.append("\n");
                        uploadLogArea.append("🔑 ACCESS KEY (save this — required to download):\n");
                        uploadLogArea.append("   " + metadata.getOwnerAccessKey() + "\n\n");
                        
                        uploadFileField.setText("");
                        refreshFileList();
                    });
                } else {
                    SwingUtilities.invokeLater(() -> {
                        uploadLogArea.append("✗ Upload failed\n\n");
                    });
                }
            } catch (Exception e) {
                SwingUtilities.invokeLater(() -> {
                    uploadLogArea.append("✗ Error: " + e.getMessage() + "\n\n");
                });
                e.printStackTrace();
            }
        }).start();
    }
    
    private void handleDownload() {
        String accessKey = accessKeyField.getText().trim();
        if (accessKey.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please enter your access key",
                "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        String downloadPath = downloadPathField.getText().trim();
        if (downloadPath.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please select download location",
                "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        downloadLogArea.append("Downloading...\n");

        new Thread(() -> {
            try {
                String savedPath = clientConnection.downloadFile(accessKey, downloadPath, privateKey);

                if (savedPath != null) {
                    SwingUtilities.invokeLater(() -> {
                        downloadLogArea.append("✓ Download successful!\n");
                        downloadLogArea.append("  Saved to: " + savedPath + "\n\n");
                        accessKeyField.setText("");
                        refreshFileList();
                    });
                } else {
                    SwingUtilities.invokeLater(() -> {
                        downloadLogArea.append("✗ Download failed\n\n");
                    });
                }
            } catch (Exception e) {
                SwingUtilities.invokeLater(() -> {
                    String msg = e.getMessage();
                    if (msg != null && msg.contains("FILE_EXPIRED")) {
                        downloadLogArea.append("✗ File has expired and been deleted\n\n");
                    } else if (msg != null && msg.contains("DOWNLOAD_LIMIT_REACHED")) {
                        downloadLogArea.append("✗ File reached download limit and been deleted\n\n");
                    } else {
                        downloadLogArea.append("✗ Error: " + msg + "\n\n");
                    }
                });
                e.printStackTrace();
            }
        }).start();
    }
    
    private void refreshFileList() {
        if (clientConnection == null || currentUser == null) {
            return;
        }
        
        new Thread(() -> {
            try {
                List<FileMetadata> files = clientConnection.listFiles();
                
                SwingUtilities.invokeLater(() -> {
                    fileTableModel.setRowCount(0);
                    
                    if (files != null) {
                        for (FileMetadata file : files) {
                            String downloads = file.getMaxDownloads() == -1 ? 
                                file.getDownloadCount() + "/∞" : 
                                file.getDownloadCount() + "/" + file.getMaxDownloads();
                            
                            String expiry = file.getExpiryTime() != null ? 
                                file.getExpiryTime().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm")) : 
                                "Never";
                            
                            String status = "Active";
                            if (file.getExpiryTime() != null && 
                                LocalDateTime.now().isAfter(file.getExpiryTime())) {
                                status = "Expired";
                            } else if (file.getMaxDownloads() != -1 && 
                                      file.getDownloadCount() >= file.getMaxDownloads()) {
                                status = "Limit Reached";
                            }
                            
                            fileTableModel.addRow(new Object[]{
                                file.getFileId(),
                                ClientHandler.maskFileName(file.getFileName()),
                                downloads,
                                expiry,
                                status
                            });
                        }
                    }
                });
            } catch (Exception e) {
                e.printStackTrace();
            }
        }).start();
    }
    
    private void handleDeleteFile() {
        int selectedRow = fileTable.getSelectedRow();
        if (selectedRow < 0) {
            JOptionPane.showMessageDialog(this, "Please select a file to delete", 
                "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }
        
        int fileId = (int) fileTableModel.getValueAt(selectedRow, 0);
        String fileName = (String) fileTableModel.getValueAt(selectedRow, 1);
        
        int confirm = JOptionPane.showConfirmDialog(this, 
            "Are you sure you want to delete: " + fileName + "?",
            "Confirm Delete", JOptionPane.YES_NO_OPTION);
        
        if (confirm == JOptionPane.YES_OPTION) {
            new Thread(() -> {
                try {
                    boolean success = clientConnection.deleteFile(fileId);
                    SwingUtilities.invokeLater(() -> {
                        if (success) {
                            JOptionPane.showMessageDialog(this, "File deleted successfully", 
                                "Success", JOptionPane.INFORMATION_MESSAGE);
                            refreshFileList();
                        } else {
                            JOptionPane.showMessageDialog(this, "Failed to delete file", 
                                "Error", JOptionPane.ERROR_MESSAGE);
                        }
                    });
                } catch (Exception e) {
                    SwingUtilities.invokeLater(() -> {
                        JOptionPane.showMessageDialog(this, "Error: " + e.getMessage(), 
                            "Error", JOptionPane.ERROR_MESSAGE);
                    });
                    e.printStackTrace();
                }
            }).start();
        }
    }
    
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            SecureFileSharingGUI gui = new SecureFileSharingGUI();
            gui.setVisible(true);
        });
    }
}
