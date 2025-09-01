package com.mm7.simulator.model;

import java.time.LocalDateTime;

public class AggregatorConnection {
    private String ipAddress;
    private String userAgent;
    private LocalDateTime firstConnection;
    private LocalDateTime lastConnection;
    private int messageCount;
    private boolean isActive;
    
    public AggregatorConnection() {
        this.firstConnection = LocalDateTime.now();
        this.lastConnection = LocalDateTime.now();
        this.messageCount = 0;
        this.isActive = true;
    }
    
    public AggregatorConnection(String ipAddress, String userAgent) {
        this();
        this.ipAddress = ipAddress;
        this.userAgent = userAgent;
    }
    
    // Getters and Setters
    public String getIpAddress() { return ipAddress; }
    public void setIpAddress(String ipAddress) { this.ipAddress = ipAddress; }
    
    public String getUserAgent() { return userAgent; }
    public void setUserAgent(String userAgent) { this.userAgent = userAgent; }
    
    public LocalDateTime getFirstConnection() { return firstConnection; }
    public void setFirstConnection(LocalDateTime firstConnection) { this.firstConnection = firstConnection; }
    
    public LocalDateTime getLastConnection() { return lastConnection; }
    public void setLastConnection(LocalDateTime lastConnection) { this.lastConnection = lastConnection; }
    
    public int getMessageCount() { return messageCount; }
    public void setMessageCount(int messageCount) { this.messageCount = messageCount; }
    
    public boolean isActive() { return isActive; }
    public void setActive(boolean active) { isActive = active; }
    
    public void incrementMessageCount() { 
        this.messageCount++; 
        this.lastConnection = LocalDateTime.now();
    }
}
