package com.project.inventory_management.controller;

import com.project.inventory_management.entity.Inventory;
import com.project.inventory_management.service.InventoryService;
import com.project.inventory_management.service.PdfService;
import org.springframework.http.ContentDisposition;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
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

    public InventoryController(InventoryService inventoryService, PdfService pdfService) {
        this.inventoryService = inventoryService;
        this.pdfService = pdfService;
    }

    @GetMapping
    public String list(Model model) {
        List<Inventory> inventories = inventoryService.findAll();
        model.addAttribute("inventories", inventories);
        model.addAttribute("totalValue", inventoryService.totalValue());
        model.addAttribute("categoryCount", inventoryService.categoryCount());
        model.addAttribute("lowStockCount", inventoryService.lowStockCount());
        model.addAttribute("categories", inventoryService.categories());
        return "inventories";
    }

    @GetMapping("/new")
    public String newForm(Model model) {
        model.addAttribute("inventory", new Inventory());
        return "inventory-form";
    }

    @PostMapping("/save")
    public String save(@ModelAttribute Inventory inventory, RedirectAttributes redirectAttributes) {
        inventoryService.save(inventory);
        redirectAttributes.addFlashAttribute("message", "Inventory saved successfully");
        return "redirect:/inventories";
    }

    @GetMapping("/{id}")
    public String details(@PathVariable Long id, Model model) {
        model.addAttribute("inventory", inventoryService.findById(id));
        return "inventory-details";
    }

    @GetMapping("/edit/{id}")
    public String editForm(@PathVariable Long id, Model model) {
        model.addAttribute("inventory", inventoryService.findById(id));
        return "inventory-edit";
    }

    @PostMapping("/edit/{id}")
    public String update(@PathVariable Long id, @ModelAttribute Inventory inventory,
                         RedirectAttributes redirectAttributes) {
        inventory.setId(id);
        inventoryService.save(inventory);
        redirectAttributes.addFlashAttribute("message", "Inventory updated successfully");
        return "redirect:/inventories";
    }

    @GetMapping("/delete/{id}")
    public String delete(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        inventoryService.delete(id);
        redirectAttributes.addFlashAttribute("message", "Inventory deleted successfully");
        return "redirect:/inventories";
    }

    @GetMapping("/pdf")
    public ResponseEntity<byte[]> exportPdf() {
        byte[] pdf = pdfService.generateInventoryPdf();
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_PDF);
        headers.setContentDisposition(ContentDisposition.builder("attachment")
                .filename("inventories.pdf").build());
        return ResponseEntity.ok().headers(headers).body(pdf);
    }
}
