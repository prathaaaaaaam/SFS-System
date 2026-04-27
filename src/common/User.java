package common;

import java.io.Serializable;

/**
 * User class representing a system user
 */
public class User implements Serializable {
    private static final long serialVersionUID = 1L;
    
    private int userId;
    private String username;
    private String passwordHash;
    private String publicKey;
    
    public User() {}
    
    public User(int userId, String username, String passwordHash, String publicKey) {
        this.userId = userId;
        this.username = username;
        this.passwordHash = passwordHash;
        this.publicKey = publicKey;
    }
    
    // Getters and Setters
    public int getUserId() { return userId; }
    public void setUserId(int userId) { this.userId = userId; }
    
    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }
    
    public String getPasswordHash() { return passwordHash; }
    public void setPasswordHash(String passwordHash) { this.passwordHash = passwordHash; }
    
    public String getPublicKey() { return publicKey; }
    public void setPublicKey(String publicKey) { this.publicKey = publicKey; }
    
    @Override
    public String toString() {
        return "User{userId=" + userId + ", username='" + username + "'}";
    }
}
