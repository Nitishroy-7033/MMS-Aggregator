package com.mm7.simulator.service;

import com.mm7.simulator.model.ReceivedMessage;
import org.jdom2.Document;
import org.jdom2.Element;
import org.jdom2.input.SAXBuilder;
import org.jvnet.mimepull.MIMEMessage;
import org.jvnet.mimepull.MIMEPart;
import org.springframework.stereotype.Service;

import javax.servlet.http.HttpServletRequest;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.UUID;

@Service
public class MM7ParserService {
    
    public ReceivedMessage parseSubmitReq(HttpServletRequest request, String soapBody) {
        ReceivedMessage message = new ReceivedMessage();
        
        try {
            // Store raw SOAP message
            message.setRawSoapMessage(soapBody);
            
            // Parse client information
            message.setAggregatorIp(getClientIpAddress(request));
            
            // Parse SOAP XML
            SAXBuilder builder = new SAXBuilder();
            Document doc = builder.build(new ByteArrayInputStream(soapBody.getBytes()));
            Element root = doc.getRootElement();
            
            // Find SubmitReq element
            Element submitReq = findSubmitReqElement(root);
            if (submitReq != null) {
                parseSubmitReqElements(submitReq, message);
            }
            
            // Handle multipart content if present
            if (request.getContentType() != null && 
                request.getContentType().toLowerCase().contains("multipart")) {
                parseMultipartContent(request, message);
            }
            
            // Generate message ID if not present
            if (message.getMessageId() == null) {
                message.setMessageId(UUID.randomUUID().toString());
            }
            
        } catch (Exception e) {
            e.printStackTrace();
            message.setMessageId("ERROR-" + UUID.randomUUID().toString());
        }
        
        return message;
    }
    
    private Element findSubmitReqElement(Element root) {
        // Look for SubmitReq element recursively
        if ("SubmitReq".equals(root.getName())) {
            return root;
        }
        
        for (Element child : root.getChildren()) {
            Element result = findSubmitReqElement(child);
            if (result != null) {
                return result;
            }
        }
        
        return null;
    }
    
    private void parseSubmitReqElements(Element submitReq, ReceivedMessage message) {
        // Parse basic elements
        Element vaspIdEl = submitReq.getChild("VASPId");
        if (vaspIdEl != null) {
            message.setVaspId(vaspIdEl.getTextTrim());
        }
        
        Element vasIdEl = submitReq.getChild("VASId");
        if (vasIdEl != null) {
            message.setVasId(vasIdEl.getTextTrim());
        }
        
        Element serviceCodeEl = submitReq.getChild("ServiceCode");
        if (serviceCodeEl != null) {
            message.setServiceCode(serviceCodeEl.getTextTrim());
        }
        
        Element subjectEl = submitReq.getChild("Subject");
        if (subjectEl != null) {
            message.setSubject(subjectEl.getTextTrim());
        }
        
        // Parse recipients
        Element recipientsEl = submitReq.getChild("Recipients");
        if (recipientsEl != null) {
            List<String> recipients = new ArrayList<>();
            for (Element child : recipientsEl.getChildren()) {
                recipients.add(child.getTextTrim());
            }
            message.setRecipients(recipients);
        }
        
        // Parse content (for text-only messages)
        Element contentEl = submitReq.getChild("Content");
        if (contentEl != null) {
            message.setTextContent(contentEl.getTextTrim());
        }
    }
    
    private void parseMultipartContent(HttpServletRequest request, ReceivedMessage message) {
        try {
            MIMEMessage mimeMessage = new MIMEMessage(
                request.getInputStream(), 
                request.getContentType()
            );
            
            Iterator<MIMEPart> parts = mimeMessage.getAttachments().iterator();
            while (parts.hasNext()) {
                MIMEPart part = parts.next();
                String contentType = part.getContentType();
                
                if (contentType != null) {
                    if (contentType.startsWith("text/")) {
                        // Text content
                        message.setTextContent(readPartContent(part));
                    } else if (contentType.startsWith("image/") || 
                             contentType.startsWith("video/") || 
                             contentType.startsWith("audio/")) {
                        // Media content
                        byte[] mediaData = readPartBytes(part);
                        
                        // Try to get filename from Content-Disposition
                        String fileName = null;
                        List<String> dispositionHeaders = part.getHeader("Content-Disposition");
                        if (dispositionHeaders != null && !dispositionHeaders.isEmpty()) {
                            String disposition = dispositionHeaders.get(0);
                            fileName = extractFilename(disposition);
                        }
                        
                        if (fileName == null) {
                            // Generate filename based on content type
                            String extension = getExtensionFromContentType(contentType);
                            fileName = "media_" + System.currentTimeMillis() + extension;
                        }
                        
                        // Add media file to message
                        message.addMediaFile(fileName, contentType, mediaData);
                    }
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
    
    private String readPartContent(MIMEPart part) throws Exception {
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        InputStream is = part.readOnce();
        byte[] buffer = new byte[1024];
        int length;
        while ((length = is.read(buffer)) != -1) {
            baos.write(buffer, 0, length);
        }
        return baos.toString("UTF-8");
    }
    
    private byte[] readPartBytes(MIMEPart part) throws Exception {
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        InputStream is = part.readOnce();
        byte[] buffer = new byte[1024];
        int length;
        while ((length = is.read(buffer)) != -1) {
            baos.write(buffer, 0, length);
        }
        return baos.toByteArray();
    }
    
    private String extractFilename(String disposition) {
        if (disposition != null && disposition.contains("filename=")) {
            int start = disposition.indexOf("filename=") + 9;
            int end = disposition.indexOf(";", start);
            if (end == -1) end = disposition.length();
            String filename = disposition.substring(start, end);
            return filename.replaceAll("\"", "").trim();
        }
        return null;
    }
    
    private String getExtensionFromContentType(String contentType) {
        if (contentType.contains("jpeg")) return ".jpg";
        if (contentType.contains("png")) return ".png";
        if (contentType.contains("gif")) return ".gif";
        if (contentType.contains("mp4")) return ".mp4";
        if (contentType.contains("mp3")) return ".mp3";
        if (contentType.contains("wav")) return ".wav";
        return ".bin";
    }
    
    private String getClientIpAddress(HttpServletRequest request) {
        String xForwardedFor = request.getHeader("X-Forwarded-For");
        if (xForwardedFor != null && !xForwardedFor.isEmpty()) {
            return xForwardedFor.split(",")[0].trim();
        }
        
        String xRealIP = request.getHeader("X-Real-IP");
        if (xRealIP != null && !xRealIP.isEmpty()) {
            return xRealIP;
        }
        
        return request.getRemoteAddr();
    }
    
    public String generateSubmitRsp(String messageId, String transactionId) {
        StringBuilder sb = new StringBuilder();
        sb.append("<?xml version=\"1.0\" encoding=\"UTF-8\"?>");
        sb.append("<soap:Envelope xmlns:soap=\"http://schemas.xmlsoap.org/soap/envelope/\">");
        sb.append("<soap:Body>");
        sb.append("<SubmitRsp>");
        sb.append("<MessageID>").append(messageId).append("</MessageID>");
        if (transactionId != null) {
            sb.append("<TransactionID>").append(transactionId).append("</TransactionID>");
        }
        sb.append("<Status>1000</Status>");
        sb.append("<StatusText>Success</StatusText>");
        sb.append("</SubmitRsp>");
        sb.append("</soap:Body>");
        sb.append("</soap:Envelope>");
        return sb.toString();
    }
}
