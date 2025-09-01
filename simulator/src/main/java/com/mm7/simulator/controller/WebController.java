package com.mm7.simulator.controller;

import com.mm7.simulator.model.AggregatorConnection;
import com.mm7.simulator.model.CarrierConfig;
import com.mm7.simulator.model.ReceivedMessage;
import com.mm7.simulator.service.SimulatorService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Controller
public class WebController {
    
    @Autowired
    private SimulatorService simulatorService;
    
    @Value("${server.port:8080}")
    private int serverPort;
    
    @Value("${carrier.id:CARRIER001}")
    private String carrierId;
    
    @Value("${carrier.name:Test Carrier}")
    private String carrierName;
    
    @Value("${carrier.description:MM7 Carrier Simulator}")
    private String carrierDescription;
    
    @GetMapping("/")
    public String dashboard(Model model) {
        // Get messages and connections
        List<ReceivedMessage> messages = simulatorService.getMessages();
        List<AggregatorConnection> connections = simulatorService.getActiveConnections();
        
        // Carrier configuration
        CarrierConfig config = new CarrierConfig();
        config.setCarrierId(carrierId);
        config.setCarrierName(carrierName);
        config.setDescription(carrierDescription);
        config.setPort(serverPort);
        config.setEndpoint("http://localhost:" + serverPort + "/mm7");
        
        // Statistics
        int totalMessages = messages.size();
        int activeConnections = connections.size();
        long messagesWithMedia = messages.stream().mapToLong(m -> m.getMediaFiles().size()).sum();
        
        model.addAttribute("config", config);
        model.addAttribute("messages", messages);
        model.addAttribute("connections", connections);
        model.addAttribute("totalMessages", totalMessages);
        model.addAttribute("activeConnections", activeConnections);
        model.addAttribute("messagesWithMedia", messagesWithMedia);
        
        return "dashboard";
    }
    
    @GetMapping("/messages")
    public String messages(Model model) {
        List<ReceivedMessage> messages = simulatorService.getMessages();
        model.addAttribute("messages", messages);
        return "messages";
    }
    
    @GetMapping("/api/messages")
    @ResponseBody
    public List<ReceivedMessage> getMessagesApi() {
        return simulatorService.getMessages();
    }
    
    @GetMapping("/api/connections")
    @ResponseBody
    public List<AggregatorConnection> getConnectionsApi() {
        return simulatorService.getActiveConnections();
    }
    
    @GetMapping("/api/stats")
    @ResponseBody
    public ResponseEntity<?> getStats() {
        List<ReceivedMessage> messages = simulatorService.getMessages();
        List<AggregatorConnection> connections = simulatorService.getActiveConnections();
        
        // Create stats response
        java.util.Map<String, Object> stats = new java.util.HashMap<>();
        stats.put("totalMessages", messages.size());
        stats.put("activeConnections", connections.size());
        stats.put("messagesWithMedia", messages.stream().mapToLong(m -> m.getMediaFiles().size()).sum());
        stats.put("uniqueSenders", messages.stream().map(m -> m.getSender()).distinct().count());
        stats.put("uniqueRecipients", messages.stream().map(m -> m.getRecipient()).distinct().count());
        
        return ResponseEntity.ok(stats);
    }
    
    @GetMapping("/media/{messageId}/{fileName}")
    public ResponseEntity<byte[]> getMedia(@PathVariable String messageId, @PathVariable String fileName) {
        try {
            ReceivedMessage message = simulatorService.getMessageById(messageId);
            if (message != null) {
                byte[] mediaData = message.getMediaData(fileName);
                if (mediaData != null) {
                    String contentType = getContentTypeFromFileName(fileName);
                    return ResponseEntity.ok()
                        .contentType(MediaType.parseMediaType(contentType))
                        .body(mediaData);
                }
            }
            return ResponseEntity.notFound().build();
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.internalServerError().build();
        }
    }
    
    @PostMapping("/api/clear-messages")
    @ResponseBody
    public ResponseEntity<String> clearMessages() {
        try {
            simulatorService.clearMessages();
            return ResponseEntity.ok("Messages cleared successfully");
        } catch (Exception e) {
            return ResponseEntity.internalServerError().body("Error clearing messages: " + e.getMessage());
        }
    }
    
    private String getContentTypeFromFileName(String fileName) {
        String lowerName = fileName.toLowerCase();
        if (lowerName.endsWith(".jpg") || lowerName.endsWith(".jpeg")) {
            return "image/jpeg";
        } else if (lowerName.endsWith(".png")) {
            return "image/png";
        } else if (lowerName.endsWith(".gif")) {
            return "image/gif";
        } else if (lowerName.endsWith(".mp4")) {
            return "video/mp4";
        } else if (lowerName.endsWith(".mp3")) {
            return "audio/mpeg";
        } else if (lowerName.endsWith(".wav")) {
            return "audio/wav";
        }
        return "application/octet-stream";
    }
}
