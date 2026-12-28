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

    public List<Inventory> findAll(Long userId) {
        return inventoryRepository.findAll(userId);
    }

    public Inventory findById(Long id, Long userId) {
        return inventoryRepository.findById(id, userId)
                .orElseThrow(() -> new IllegalArgumentException("Inventory not found: " + id));
    }

    @Transactional
    public Inventory save(Inventory inventory, Long userId) {
        return inventoryRepository.save(inventory, userId);
    }

    @Transactional
    public void delete(Long id, Long userId) {
        inventoryRepository.delete(id, userId);
    }

    public long count(Long userId) {
        return inventoryRepository.count(userId);
    }

    public BigDecimal totalSales(Long userId) {
        return inventoryRepository.totalSales(userId);
    }

    public BigDecimal totalValue(Long userId) {
        return inventoryRepository.totalSales(userId);
    }

    public long itemTypes(Long userId) {
        return inventoryRepository.itemTypes(userId);
    }

    public long categoryCount(Long userId) {
        return inventoryRepository.categoryCount(userId);
    }

    public long lowStockCount(Long userId) {
        return inventoryRepository.lowStockCount(userId);
    }

    public List<String> categories(Long userId) {
        return inventoryRepository.categories(userId);
    }

    public BigDecimal salesPerMonth(Long userId) {
        return inventoryRepository.salesPerMonth(userId);
    }
}
