package com.project.inventory_management.controller;

import com.project.inventory_management.entity.Inventory;
import com.project.inventory_management.repository.UserRepository;
import com.project.inventory_management.service.InventoryService;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import java.math.BigDecimal;
import java.util.List;

@Controller
public class DashboardController {

    private final InventoryService inventoryService;
    private final UserRepository userRepository;

    public DashboardController(InventoryService inventoryService, UserRepository userRepository) {
        this.inventoryService = inventoryService;
        this.userRepository = userRepository;
    }

    private Long currentUserId() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null || !auth.isAuthenticated()) {
            return null;
        }
        Object principal = auth.getPrincipal();
        String username;
        if (principal instanceof UserDetails) {
            username = ((UserDetails) principal).getUsername();
        } else {
            username = principal.toString();
        }
        return userRepository.findByUsername(username)
                .map(user -> user.getId())
                .orElse(null);
    }

    @GetMapping("/dashboard")
    public String dashboard(Model model) {
        Long userId = currentUserId();
        model.addAttribute("totalSales", inventoryService.totalSales(userId));
        model.addAttribute("itemTypes", inventoryService.itemTypes(userId));
        model.addAttribute("totalItems", inventoryService.count(userId));
        model.addAttribute("salesPerMonth", inventoryService.salesPerMonth(userId));
        model.addAttribute("totalValue", inventoryService.totalValue(userId));
        model.addAttribute("categoryCount", inventoryService.categoryCount(userId));
        model.addAttribute("lowStockCount", inventoryService.lowStockCount(userId));
        model.addAttribute("recentInventories", inventoryService.findAll(userId));
        return "dashboard";
    }
}
