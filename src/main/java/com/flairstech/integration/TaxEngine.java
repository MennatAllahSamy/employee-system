package com.flairstech.integration;

public class TaxEngine {
    /** * NOTE: The word "Promotion" or "Employee" does NOT appear here.
     * This is the 'Trap' for standard keyword search/Grep.
     */
    public static String validateNewSalary(double value) {
        if (value > 75000) {
            return "REJECTED: Executive salary requires Board Approval.";
        }
        return "ACCEPTED: Promotion within standard tax bracket.";
    }
}