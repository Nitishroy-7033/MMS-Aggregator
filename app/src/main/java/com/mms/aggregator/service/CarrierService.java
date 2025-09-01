package com.mms.aggregator.service;

import com.mms.aggregator.model.Carrier;
import org.springframework.stereotype.Service;
import java.util.*;

@Service
public class CarrierService {
    
    private final Map<String, Carrier> carriers = new HashMap<>();
    
    public CarrierService() {
        initializeCarriers();
    }
    
    private void initializeCarriers() {
        // Carrier configurations pointing to local MM7 simulators
        carriers.put("att", new Carrier(
            "att", 
            "AT&T Mobility", 
            "http://att-carrier:8085/mm7", 
            new String[]{"1214", "1469", "1972", "1713", "1832"}, 
            true
        ));
        
        carriers.put("verizon", new Carrier(
            "verizon", 
            "Verizon Wireless", 
            "http://verizon-carrier:8086/mm7", 
            new String[]{"1201", "1202", "1203", "1551", "1732"}, 
            true
        ));
        
        carriers.put("tmobile", new Carrier(
            "tmobile", 
            "T-Mobile USA", 
            "http://tmobile-carrier:8087/mm7", 
            new String[]{"1206", "1253", "1425", "1509", "1564"}, 
            true
        ));
        
        carriers.put("sprint", new Carrier(
            "sprint", 
            "Sprint Corporation", 
            "http://sprint-carrier:8088/mm7", 
            new String[]{"1316", "1620", "1785", "1913", "1715"}, 
            false  // Inactive as shown in your aggregator
        ));
    }
    
    public List<Carrier> getAllCarriers() {
        return new ArrayList<>(carriers.values());
    }
    
    public List<Carrier> getActiveCarriers() {
        List<Carrier> activeCarriers = new ArrayList<>();
        for (Carrier carrier : carriers.values()) {
            if (carrier.isActive()) {
                activeCarriers.add(carrier);
            }
        }
        return activeCarriers;
    }
    
    public Carrier findCarrierByPhoneNumber(String phoneNumber) {
        // Remove non-digits and get first 4 digits for area code matching
        String cleanNumber = phoneNumber.replaceAll("\\D", "");
        if (cleanNumber.length() >= 4) {
            String prefix = cleanNumber.substring(0, 4);
            
            for (Carrier carrier : getActiveCarriers()) {
                for (String carrierPrefix : carrier.getPrefixes()) {
                    if (prefix.startsWith(carrierPrefix)) {
                        return carrier;
                    }
                }
            }
        }
        
        // Default to first active carrier if no match
        List<Carrier> activeCarriers = getActiveCarriers();
        return activeCarriers.isEmpty() ? null : activeCarriers.get(0);
    }
    
    public Carrier getCarrierById(String id) {
        return carriers.get(id);
    }
}
