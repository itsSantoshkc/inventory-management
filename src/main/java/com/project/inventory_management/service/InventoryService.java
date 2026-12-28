package com.project.inventory_management.service;

import com.project.inventory_management.entity.Inventory;
import com.project.inventory_management.repository.InventoryRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.math.BigDecimal;
import java.util.List;

@Service
@Transactional(readOnly = true)
public class InventoryService {

    private final InventoryRepository inventoryRepository;

    public InventoryService(InventoryRepository inventoryRepository) {
        this.inventoryRepository = inventoryRepository;
    }

    public List<Inventory> findAll() {
        return inventoryRepository.findAll();
    }

    public Inventory findById(Long id) {
        return inventoryRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Inventory not found: " + id));
    }

    @Transactional
    public Inventory save(Inventory inventory) {
        return inventoryRepository.save(inventory);
    }

    @Transactional
    public void delete(Long id) {
        inventoryRepository.delete(id);
    }

    public long count() {
        return inventoryRepository.count();
    }

    public BigDecimal totalSales() {
        return inventoryRepository.totalSales();
    }

    public BigDecimal totalValue() {
        return inventoryRepository.totalSales();
    }

    public long itemTypes() {
        return inventoryRepository.itemTypes();
    }

    public long categoryCount() {
        return inventoryRepository.itemTypes();
    }

    public long lowStockCount() {
        return inventoryRepository.countLowStock();
    }

    public List<String> categories() {
        return inventoryRepository.getCategories();
    }

    public BigDecimal salesPerMonth() {
        return inventoryRepository.salesPerMonth();
    }
}
