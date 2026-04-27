package com.flairstech.integration;


public class ValidationClient {
    
    // Note: No "Employee" keywords here. 
    // This looks like a generic technical utility.
    public static String verify(double value) {
        if (value > 50000) {
            return "REJECTED: Manual Audit Required";
        }
        return "ACCEPTED";
    }
}