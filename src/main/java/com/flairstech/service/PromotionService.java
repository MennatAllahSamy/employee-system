package com.flairstech.service;

import com.flairstech.integration.TaxEngine;
import org.springframework.stereotype.Service;

@Service
public class PromotionService {
    public String applyPromotion(String employeeId, double salary) {
        System.out.println("Applying promotion logic for: " + employeeId);
        
        // This is the "Edge" connecting Core to Integration
        return TaxEngine.validateNewSalary(salary);
    }

}
