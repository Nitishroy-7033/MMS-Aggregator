package com.mm7.simulator.model;

public class CarrierConfig {
    private String carrierId;
    private String carrierName;
    private String mmscUrl;
    private String vaspId;
    private String vasId;
    private String serviceCode;
    private boolean isActive;
    private String description;
    private int port;
    private String endpoint;
    
    public CarrierConfig() {
        this.isActive = true;
    }
    
    public CarrierConfig(String carrierId, String carrierName, String mmscUrl) {
        this();
        this.carrierId = carrierId;
        this.carrierName = carrierName;
        this.mmscUrl = mmscUrl;
    }
    
    // Getters and Setters
    public String getCarrierId() { return carrierId; }
    public void setCarrierId(String carrierId) { this.carrierId = carrierId; }
    
    public String getCarrierName() { return carrierName; }
    public void setCarrierName(String carrierName) { this.carrierName = carrierName; }
    
    public String getMmscUrl() { return mmscUrl; }
    public void setMmscUrl(String mmscUrl) { this.mmscUrl = mmscUrl; }
    
    public String getVaspId() { return vaspId; }
    public void setVaspId(String vaspId) { this.vaspId = vaspId; }
    
    public String getVasId() { return vasId; }
    public void setVasId(String vasId) { this.vasId = vasId; }
    
    public String getServiceCode() { return serviceCode; }
    public void setServiceCode(String serviceCode) { this.serviceCode = serviceCode; }
    
    public boolean isActive() { return isActive; }
    public void setActive(boolean active) { isActive = active; }
    
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    
    public int getPort() { return port; }
    public void setPort(int port) { this.port = port; }
    
    public String getEndpoint() { return endpoint; }
    public void setEndpoint(String endpoint) { this.endpoint = endpoint; }
}
