package com.flairstech.service;

import org.springframework.stereotype.Service;

import com.flairstech.integration.ValidationClient;

@Service
public class EmployeeService {
    
    public String handleSalaryChange(String id, double salary) {
        // High-level business rule
        System.out.println("Initiating salary update for Employee: " + id);
        
        // This is the semantic edge connecting Core to Integration
        return ValidationClient.verify(salary);
    }
}