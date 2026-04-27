package common;

import java.io.Serializable;

/**
 * Protocol class for client-server communication
 */
public class Protocol implements Serializable {
    private static final long serialVersionUID = 1L;
    
    // Commands
    public static final String REGISTER = "REGISTER";
    public static final String LOGIN = "LOGIN";
    public static final String UPLOAD = "UPLOAD";
    public static final String DOWNLOAD = "DOWNLOAD";
    public static final String LIST_FILES = "LIST_FILES";
    public static final String SHARE_FILE = "SHARE_FILE";
    public static final String DELETE_FILE = "DELETE_FILE";
    public static final String LOGOUT = "LOGOUT";
    
    // Responses
    public static final String SUCCESS = "SUCCESS";
    public static final String FAILURE = "FAILURE";
    public static final String FILE_EXPIRED = "FILE_EXPIRED";
    public static final String FILE_TAMPERED = "FILE_TAMPERED";
    public static final String DOWNLOAD_LIMIT_REACHED = "DOWNLOAD_LIMIT_REACHED";
    public static final String UNAUTHORIZED = "UNAUTHORIZED";
    
    private String command;
    private Object data;
    private String message;
    
    public Protocol() {}
    
    public Protocol(String command, Object data, String message) {
        this.command = command;
        this.data = data;
        this.message = message;
    }
    
    public String getCommand() { return command; }
    public void setCommand(String command) { this.command = command; }
    
    public Object getData() { return data; }
    public void setData(Object data) { this.data = data; }
    
    public String getMessage() { return message; }
    public void setMessage(String message) { this.message = message; }
    
    @Override
    public String toString() {
        return "Protocol{command='" + command + "', message='" + message + "'}";
    }
}
