package com.mms.aggregator.model;

public class Carrier {
    private String id;
    private String name;
    private String mmscUrl;
    private String[] prefixes;
    private boolean active;
    
    public Carrier(String id, String name, String mmscUrl, String[] prefixes, boolean active) {
        this.id = id;
        this.name = name;
        this.mmscUrl = mmscUrl;
        this.prefixes = prefixes;
        this.active = active;
    }
    
    // Getters and Setters
    public String getId() { return id; }
    public void setId(String id) { this.id = id; }
    
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    
    public String getMmscUrl() { return mmscUrl; }
    public void setMmscUrl(String mmscUrl) { this.mmscUrl = mmscUrl; }
    
    public String[] getPrefixes() { return prefixes; }
    public void setPrefixes(String[] prefixes) { this.prefixes = prefixes; }
    
    public boolean isActive() { return active; }
    public void setActive(boolean active) { this.active = active; }
}
