package com.mm7.simulator.model;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class ReceivedMessage {
    private String messageId;
    private String transactionId;
    private String vaspId;
    private String vasId;
    private String serviceCode;
    private String subject;
    private String sender;
    private List<String> recipients;
    private String textContent;
    private List<MediaFile> mediaFiles;
    private Map<String, byte[]> mediaDataMap;
    private LocalDateTime timestamp;
    private String aggregatorIp;
    private String rawSoapMessage;
    
    public static class MediaFile {
        private String fileName;
        private String contentType;
        
        public MediaFile() {}
        
        public MediaFile(String fileName, String contentType) {
            this.fileName = fileName;
            this.contentType = contentType;
        }
        
        public String getFileName() { return fileName; }
        public void setFileName(String fileName) { this.fileName = fileName; }
        
        public String getContentType() { return contentType; }
        public void setContentType(String contentType) { this.contentType = contentType; }
    }
    
    public ReceivedMessage() {
        this.timestamp = LocalDateTime.now();
        this.mediaFiles = new ArrayList<>();
        this.mediaDataMap = new HashMap<>();
    }
    
    // Getters and Setters
    public String getMessageId() { return messageId; }
    public void setMessageId(String messageId) { this.messageId = messageId; }
    
    public String getTransactionId() { return transactionId; }
    public void setTransactionId(String transactionId) { this.transactionId = transactionId; }
    
    public String getVaspId() { return vaspId; }
    public void setVaspId(String vaspId) { this.vaspId = vaspId; }
    
    public String getVasId() { return vasId; }
    public void setVasId(String vasId) { this.vasId = vasId; }
    
    public String getServiceCode() { return serviceCode; }
    public void setServiceCode(String serviceCode) { this.serviceCode = serviceCode; }
    
    public String getSubject() { return subject; }
    public void setSubject(String subject) { this.subject = subject; }
    
    public String getSender() { return sender; }
    public void setSender(String sender) { this.sender = sender; }
    
    public List<String> getRecipients() { return recipients; }
    public void setRecipients(List<String> recipients) { this.recipients = recipients; }
    
    // Helper method for single recipient
    public String getRecipient() {
        return (recipients != null && !recipients.isEmpty()) ? recipients.get(0) : "";
    }
    
    public String getTextContent() { return textContent; }
    public void setTextContent(String textContent) { this.textContent = textContent; }
    
    public List<MediaFile> getMediaFiles() { return mediaFiles; }
    public void setMediaFiles(List<MediaFile> mediaFiles) { this.mediaFiles = mediaFiles; }
    
    public void addMediaFile(String fileName, String contentType, byte[] data) {
        mediaFiles.add(new MediaFile(fileName, contentType));
        mediaDataMap.put(fileName, data);
    }
    
    public byte[] getMediaData(String fileName) {
        return mediaDataMap.get(fileName);
    }
    
    public byte[] getMediaData() {
        // Return first media data for backward compatibility
        if (mediaDataMap.isEmpty()) return null;
        return mediaDataMap.values().iterator().next();
    }
    
    public LocalDateTime getTimestamp() { return timestamp; }
    public void setTimestamp(LocalDateTime timestamp) { this.timestamp = timestamp; }
    
    public String getAggregatorIp() { return aggregatorIp; }
    public void setAggregatorIp(String aggregatorIp) { this.aggregatorIp = aggregatorIp; }
    
    public String getRawSoapMessage() { return rawSoapMessage; }
    public void setRawSoapMessage(String rawSoapMessage) { this.rawSoapMessage = rawSoapMessage; }
    
    public boolean hasMedia() { 
        return mediaFiles != null && !mediaFiles.isEmpty(); 
    }
    
    public String getMediaSizeFormatted() {
        if (mediaDataMap.isEmpty()) return "0 KB";
        long totalSize = mediaDataMap.values().stream().mapToLong(data -> data.length).sum();
        return String.format("%.1f KB", totalSize / 1024.0);
    }
}
