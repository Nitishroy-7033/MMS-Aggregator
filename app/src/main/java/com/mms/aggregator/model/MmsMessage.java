package com.mms.aggregator.model;

import java.time.LocalDateTime;

public class MmsMessage {
    private String id;
    private String to;
    private String from;
    private String subject;
    private String textContent;
    private String mediaFileName;
    private String mediaContentType;
    private byte[] mediaData;
    private String carrierUsed;
    private MessageStatus status;
    private LocalDateTime sentAt;
    private String errorMessage;
    
    public enum MessageStatus {
        PENDING, SENT, DELIVERED, FAILED
    }
    
    public MmsMessage() {
        this.sentAt = LocalDateTime.now();
        this.status = MessageStatus.PENDING;
    }
    
    // Getters and Setters
    public String getId() { return id; }
    public void setId(String id) { this.id = id; }
    
    public String getTo() { return to; }
    public void setTo(String to) { this.to = to; }
    
    public String getFrom() { return from; }
    public void setFrom(String from) { this.from = from; }
    
    public String getSubject() { return subject; }
    public void setSubject(String subject) { this.subject = subject; }
    
    public String getTextContent() { return textContent; }
    public void setTextContent(String textContent) { this.textContent = textContent; }
    
    public String getCarrierUsed() { return carrierUsed; }
    public void setCarrierUsed(String carrierUsed) { this.carrierUsed = carrierUsed; }
    
    public MessageStatus getStatus() { return status; }
    public void setStatus(MessageStatus status) { this.status = status; }
    
    public LocalDateTime getSentAt() { return sentAt; }
    public void setSentAt(LocalDateTime sentAt) { this.sentAt = sentAt; }
    
    public String getErrorMessage() { return errorMessage; }
    public void setErrorMessage(String errorMessage) { this.errorMessage = errorMessage; }
    
    public String getMediaFileName() { return mediaFileName; }
    public void setMediaFileName(String mediaFileName) { this.mediaFileName = mediaFileName; }
    
    public String getMediaContentType() { return mediaContentType; }
    public void setMediaContentType(String mediaContentType) { this.mediaContentType = mediaContentType; }
    
    public byte[] getMediaData() { return mediaData; }
    public void setMediaData(byte[] mediaData) { this.mediaData = mediaData; }
    
    public boolean hasMedia() { return mediaData != null && mediaData.length > 0; }
}
