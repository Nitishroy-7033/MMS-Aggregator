package com.mm7.simulator.service;

import com.mm7.simulator.model.AggregatorConnection;
import com.mm7.simulator.model.CarrierConfig;
import com.mm7.simulator.model.ReceivedMessage;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ConcurrentHashMap;

@Service
public class SimulatorService {
    
    @Value("${carrier.id:DEFAULT}")
    private String carrierId;
    
    @Value("${carrier.name:Default Carrier}")
    private String carrierName;
    
    @Value("${server.port:8082}")
    private int serverPort;
    
    private final ConcurrentHashMap<String, ReceivedMessage> messages = new ConcurrentHashMap<>();
    private final ConcurrentHashMap<String, AggregatorConnection> connections = new ConcurrentHashMap<>();
    private final CarrierConfig carrierConfig = new CarrierConfig();
    
    public SimulatorService() {
        initializeCarrierConfig();
    }
    
    private void initializeCarrierConfig() {
        carrierConfig.setCarrierId(carrierId);
        carrierConfig.setCarrierName(carrierName);
        carrierConfig.setMmscUrl("http://localhost:" + serverPort + "/mm7");
        carrierConfig.setVaspId("SIMULATOR_VASP");
        carrierConfig.setVasId("SIMULATOR_VAS");
        carrierConfig.setServiceCode("SIM001");
        carrierConfig.setDescription("MM7 Carrier Simulator for testing MMS aggregators");
        carrierConfig.setActive(true);
    }
    
    public void storeMessage(ReceivedMessage message) {
        messages.put(message.getMessageId(), message);
        
        // Track aggregator connection
        String ip = message.getAggregatorIp();
        AggregatorConnection connection = connections.get(ip);
        if (connection == null) {
            connection = new AggregatorConnection(ip, "MMS-Aggregator");
            connections.put(ip, connection);
        }
        connection.incrementMessageCount();
    }
    
    public List<ReceivedMessage> getMessages() {
        List<ReceivedMessage> messageList = new ArrayList<>(messages.values());
        messageList.sort((a, b) -> b.getTimestamp().compareTo(a.getTimestamp()));
        return messageList;
    }
    
    public ReceivedMessage getMessageById(String messageId) {
        return messages.get(messageId);
    }
    
    public List<AggregatorConnection> getActiveConnections() {
        // Mark connections as inactive if no activity in last 5 minutes
        LocalDateTime fiveMinutesAgo = LocalDateTime.now().minusMinutes(5);
        connections.values().forEach(conn -> {
            if (conn.getLastConnection().isBefore(fiveMinutesAgo)) {
                conn.setActive(false);
            }
        });
        
        List<AggregatorConnection> activeConnections = new ArrayList<>();
        for (AggregatorConnection conn : connections.values()) {
            if (conn.isActive()) {
                activeConnections.add(conn);
            }
        }
        return activeConnections;
    }
    
    public CarrierConfig getCarrierConfig() {
        return carrierConfig;
    }
    
    public long getTotalMessages() {
        return messages.size();
    }
    
    public long getMessagesWithMedia() {
        return messages.values().stream()
            .mapToLong(m -> m.hasMedia() ? 1 : 0)
            .sum();
    }
    
    public int getActiveConnectionsCount() {
        return (int) connections.values().stream()
            .mapToLong(c -> c.isActive() ? 1 : 0)
            .sum();
    }
    
    public void clearMessages() {
        messages.clear();
    }
    
    public void updateCarrierConfig(String carrierId, String carrierName, String description) {
        this.carrierConfig.setCarrierId(carrierId);
        this.carrierConfig.setCarrierName(carrierName);
        this.carrierConfig.setDescription(description);
    }
}
