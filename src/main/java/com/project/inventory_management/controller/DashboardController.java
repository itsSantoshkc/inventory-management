package com.project.inventory_management.controller;

import com.project.inventory_management.entity.Inventory;
import com.project.inventory_management.service.InventoryService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import java.math.BigDecimal;
import java.util.List;

@Controller
public class DashboardController {

    private final InventoryService inventoryService;

    public DashboardController(InventoryService inventoryService) {
        this.inventoryService = inventoryService;
    }

    @GetMapping("/dashboard")
    public String dashboard(Model model) {
        model.addAttribute("totalSales", inventoryService.totalSales());
        model.addAttribute("itemTypes", inventoryService.itemTypes());
        model.addAttribute("totalItems", inventoryService.count());
        model.addAttribute("salesPerMonth", inventoryService.salesPerMonth());
        model.addAttribute("totalValue", inventoryService.totalValue());
        model.addAttribute("categoryCount", inventoryService.categoryCount());
        model.addAttribute("lowStockCount", inventoryService.lowStockCount());
        model.addAttribute("recentInventories", inventoryService.findAll());
        return "dashboard";
    }
}
