package com.mm7.simulator.controller;

import com.mm7.simulator.model.ReceivedMessage;
import com.mm7.simulator.service.MM7ParserService;
import com.mm7.simulator.service.SimulatorService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletRequest;
import java.io.BufferedReader;
import java.io.IOException;

@RestController
@RequestMapping("/mm7")
public class MM7Controller {
    
    @Autowired
    private MM7ParserService parserService;
    
    @Autowired
    private SimulatorService simulatorService;
    
    @PostMapping(consumes = MediaType.ALL_VALUE)
    public ResponseEntity<String> handleSubmitReq(HttpServletRequest request) {
        try {
            // Read the request body
            String soapBody = readRequestBody(request);
            
            // Log the request for debugging
            System.out.println("=== MM7 Request Received ===");
            System.out.println("Content-Type: " + request.getContentType());
            System.out.println("Content-Length: " + request.getContentLength());
            System.out.println("Remote Address: " + request.getRemoteAddr());
            System.out.println("User-Agent: " + request.getHeader("User-Agent"));
            System.out.println("SOAP Body: " + soapBody);
            System.out.println("============================");
            
            // Parse the MM7 message
            ReceivedMessage message = parserService.parseSubmitReq(request, soapBody);
            
            // Store the message
            simulatorService.storeMessage(message);
            
            // Generate response
            String response = parserService.generateSubmitRsp(
                message.getMessageId(), 
                message.getTransactionId()
            );
            
            // Return MM7 response
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.TEXT_XML);
            headers.add("SOAPAction", "");
            
            return new ResponseEntity<>(response, headers, HttpStatus.OK);
            
        } catch (Exception e) {
            e.printStackTrace();
            
            // Return error response
            String errorResponse = generateErrorResponse(e.getMessage());
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.TEXT_XML);
            
            return new ResponseEntity<>(errorResponse, headers, HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }
    
    @GetMapping("/status")
    public ResponseEntity<String> getStatus() {
        return ResponseEntity.ok("MM7 Carrier Simulator is running");
    }
    
    private String readRequestBody(HttpServletRequest request) throws IOException {
        StringBuilder sb = new StringBuilder();
        String line;
        try (BufferedReader reader = request.getReader()) {
            while ((line = reader.readLine()) != null) {
                sb.append(line).append("\n");
            }
        }
        return sb.toString();
    }
    
    private String generateErrorResponse(String errorMessage) {
        StringBuilder sb = new StringBuilder();
        sb.append("<?xml version=\"1.0\" encoding=\"UTF-8\"?>");
        sb.append("<soap:Envelope xmlns:soap=\"http://schemas.xmlsoap.org/soap/envelope/\">");
        sb.append("<soap:Body>");
        sb.append("<soap:Fault>");
        sb.append("<faultcode>Server</faultcode>");
        sb.append("<faultstring>").append(errorMessage).append("</faultstring>");
        sb.append("</soap:Fault>");
        sb.append("</soap:Body>");
        sb.append("</soap:Envelope>");
        return sb.toString();
    }
}
