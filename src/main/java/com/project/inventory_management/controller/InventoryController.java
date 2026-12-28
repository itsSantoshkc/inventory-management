package com.project.inventory_management.controller;

import com.project.inventory_management.entity.Inventory;
import com.project.inventory_management.repository.UserRepository;
import com.project.inventory_management.service.InventoryService;
import com.project.inventory_management.service.PdfService;
import org.springframework.http.ContentDisposition;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import java.util.List;

@Controller
@RequestMapping("/inventories")
public class InventoryController {

    private final InventoryService inventoryService;
    private final PdfService pdfService;
    private final UserRepository userRepository;

    public InventoryController(InventoryService inventoryService, PdfService pdfService,
                               UserRepository userRepository) {
        this.inventoryService = inventoryService;
        this.pdfService = pdfService;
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

    @GetMapping
    public String list(Model model) {
        Long userId = currentUserId();
        List<Inventory> inventories = inventoryService.findAll(userId);
        model.addAttribute("inventories", inventories);
        model.addAttribute("totalValue", inventoryService.totalValue(userId));
        model.addAttribute("categoryCount", inventoryService.categoryCount(userId));
        model.addAttribute("lowStockCount", inventoryService.lowStockCount(userId));
        model.addAttribute("categories", inventoryService.categories(userId));
        return "inventories";
    }

    @GetMapping("/new")
    public String newForm(Model model) {
        model.addAttribute("inventory", new Inventory());
        return "inventory-form";
    }

    @PostMapping("/save")
    public String save(@ModelAttribute Inventory inventory, RedirectAttributes redirectAttributes) {
        Long userId = currentUserId();
        inventoryService.save(inventory, userId);
        redirectAttributes.addFlashAttribute("message", "Inventory saved successfully");
        return "redirect:/inventories";
    }

    @GetMapping("/{id}")
    public String details(@PathVariable Long id, Model model) {
        Long userId = currentUserId();
        model.addAttribute("inventory", inventoryService.findById(id, userId));
        return "inventory-details";
    }

    @GetMapping("/edit/{id}")
    public String editForm(@PathVariable Long id, Model model) {
        Long userId = currentUserId();
        model.addAttribute("inventory", inventoryService.findById(id, userId));
        return "inventory-edit";
    }

    @PostMapping("/edit/{id}")
    public String update(@PathVariable Long id, @ModelAttribute Inventory inventory,
                         RedirectAttributes redirectAttributes) {
        Long userId = currentUserId();
        inventory.setId(id);
        inventoryService.save(inventory, userId);
        redirectAttributes.addFlashAttribute("message", "Inventory updated successfully");
        return "redirect:/inventories";
    }

    @GetMapping("/delete/{id}")
    public String delete(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        Long userId = currentUserId();
        inventoryService.delete(id, userId);
        redirectAttributes.addFlashAttribute("message", "Inventory deleted successfully");
        return "redirect:/inventories";
    }

    @GetMapping("/pdf")
    public ResponseEntity<byte[]> exportPdf() {
        Long userId = currentUserId();
        byte[] pdf = pdfService.generateInventoryPdf(userId);
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_PDF);
        headers.setContentDisposition(ContentDisposition.builder("attachment")
                .filename("inventories.pdf").build());
        return ResponseEntity.ok().headers(headers).body(pdf);
    }
}
