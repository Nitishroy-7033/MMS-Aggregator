package com.mms.aggregator.controller;

import com.mms.aggregator.model.Carrier;
import com.mms.aggregator.model.MmsMessage;
import com.mms.aggregator.service.CarrierService;
import com.mms.aggregator.service.MmsService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

@Controller
public class WebController {
    
    @Autowired
    private MmsService mmsService;
    
    @Autowired
    private CarrierService carrierService;
    
    @GetMapping("/")
    public String dashboard(Model model) {
        model.addAttribute("totalSent", mmsService.getTotalMessagesSent());
        model.addAttribute("totalFailed", mmsService.getTotalMessagesFailed());
        model.addAttribute("totalMessages", mmsService.getMessageHistory().size());
        model.addAttribute("activeCarriers", carrierService.getActiveCarriers().size());
        return "dashboard";
    }
    
    @GetMapping("/send")
    public String sendMmsForm(Model model) {
        model.addAttribute("carriers", carrierService.getActiveCarriers());
        return "send-mms";
    }
    
    @PostMapping("/send")
    public String sendMms(@RequestParam String to,
                         @RequestParam(defaultValue = "AGGREGATOR") String from,
                         @RequestParam(defaultValue = "MMS Message") String subject,
                         @RequestParam String content,
                         @RequestParam(value = "mediaFile", required = false) MultipartFile mediaFile,
                         Model model) {
        try {
            MmsMessage message = mmsService.sendMms(to, from, subject, content, mediaFile);
            if (message.getStatus() == MmsMessage.MessageStatus.FAILED) {
                model.addAttribute("error", message.getErrorMessage());
            } else {
                String successMsg = "Message sent successfully! ID: " + message.getId();
                if (message.hasMedia()) {
                    successMsg += " (with media: " + message.getMediaFileName() + ")";
                }
                model.addAttribute("success", successMsg);
                model.addAttribute("message", message);
            }
        } catch (Exception e) {
            model.addAttribute("error", "Failed to send message: " + e.getMessage());
        }
        
        model.addAttribute("carriers", carrierService.getActiveCarriers());
        return "send-mms";
    }
    
    @GetMapping("/messages")
    public String messageHistory(Model model) {
        model.addAttribute("messages", mmsService.getMessageHistory());
        return "message-history";
    }
    
    @GetMapping("/carriers")
    public String carriers(Model model) {
        model.addAttribute("carriers", carrierService.getAllCarriers());
        return "carriers";
    }
}
