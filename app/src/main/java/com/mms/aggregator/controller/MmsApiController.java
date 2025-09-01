package com.mms.aggregator.controller;

import com.mms.aggregator.model.MmsMessage;
import com.mms.aggregator.service.MmsService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/mms")
public class MmsApiController {
    
    @Autowired
    private MmsService mmsService;
    
    @PostMapping("/send")
    public ResponseEntity<MmsMessage> sendMms(@RequestBody Map<String, String> request) {
        try {
            String to = request.get("to");
            String from = request.getOrDefault("from", "AGGREGATOR");
            String subject = request.getOrDefault("subject", "MMS Message");
            String textContent = request.getOrDefault("content", "");
            
            if (to == null || to.trim().isEmpty()) {
                return ResponseEntity.badRequest().build();
            }
            
            MmsMessage message = mmsService.sendMms(to, from, subject, textContent);
            return ResponseEntity.ok(message);
            
        } catch (Exception e) {
            return ResponseEntity.internalServerError().build();
        }
    }
    
    @PostMapping("/send-with-media")
    public ResponseEntity<MmsMessage> sendMmsWithMedia(
            @RequestParam String to,
            @RequestParam(defaultValue = "AGGREGATOR") String from,
            @RequestParam(defaultValue = "MMS Message") String subject,
            @RequestParam(defaultValue = "") String content,
            @RequestParam(value = "mediaFile", required = false) MultipartFile mediaFile) {
        try {
            if (to == null || to.trim().isEmpty()) {
                return ResponseEntity.badRequest().build();
            }
            
            MmsMessage message = mmsService.sendMms(to, from, subject, content, mediaFile);
            return ResponseEntity.ok(message);
            
        } catch (Exception e) {
            return ResponseEntity.internalServerError().build();
        }
    }
    
    @GetMapping("/messages")
    public ResponseEntity<List<MmsMessage>> getMessages() {
        List<MmsMessage> messages = mmsService.getMessageHistory();
        return ResponseEntity.ok(messages);
    }
    
    @GetMapping("/messages/{id}")
    public ResponseEntity<MmsMessage> getMessage(@PathVariable String id) {
        MmsMessage message = mmsService.getMessageById(id);
        if (message != null) {
            return ResponseEntity.ok(message);
        }
        return ResponseEntity.notFound().build();
    }
    
    @GetMapping("/stats")
    public ResponseEntity<Map<String, Object>> getStats() {
        Map<String, Object> stats = new HashMap<>();
        stats.put("totalSent", mmsService.getTotalMessagesSent());
        stats.put("totalFailed", mmsService.getTotalMessagesFailed());
        stats.put("totalMessages", mmsService.getMessageHistory().size());
        return ResponseEntity.ok(stats);
    }
}
