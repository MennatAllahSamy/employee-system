package com.flairstech.api;

import com.flairstech.service.EmployeeService;
import com.flairstech.service.PromotionService;

import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/employees")
public class EmployeeController {
    private final EmployeeService employeeService;
    private final PromotionService promotionService;

    public EmployeeController(EmployeeService employeeService, PromotionService promotionService) {
        this.employeeService = employeeService;
        this.promotionService = promotionService;
    }

    @PostMapping("/{id}/update-salary")
    public String updateSalary(@PathVariable String id, @RequestParam double amount) {
        return employeeService.handleSalaryChange(id, amount);
    }

    @PostMapping("/{id}/promote")
    public String promoteEmployee(@PathVariable String id, @RequestParam double newSalary) {
        // This is the "Root Node" of our AST
        return promotionService.applyPromotion(id, newSalary);
    }
}