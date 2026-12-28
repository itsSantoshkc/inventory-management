package com.project.inventory_management.repository;

import com.project.inventory_management.entity.Inventory;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;
import org.springframework.stereotype.Repository;
import java.sql.PreparedStatement;
import java.sql.Statement;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.math.BigDecimal;

@Repository
public class InventoryRepository {

    private final JdbcTemplate jdbc;

    public InventoryRepository(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    public void createTable() {
        jdbc.execute("""
            CREATE TABLE IF NOT EXISTS inventories (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                name VARCHAR(255) NOT NULL,
                category VARCHAR(255) NOT NULL,
                quantity INTEGER NOT NULL,
                unit_price DECIMAL(19,2) NOT NULL,
                total_price DECIMAL(19,2) NOT NULL,
                description TEXT,
                created_at DATETIME DEFAULT CURRENT_TIMESTAMP
            )
            """);
    }

    public List<Inventory> findAll() {
        return jdbc.query("SELECT id, name, category, quantity, unit_price, total_price, description, created_at FROM inventories ORDER BY id DESC",
            (rs, rowNum) -> mapRow(rs));
    }

    public Optional<Inventory> findById(Long id) {
        List<Inventory> list = jdbc.query(
            "SELECT id, name, category, quantity, unit_price, total_price, description, created_at FROM inventories WHERE id = ?",
            (rs, rowNum) -> mapRow(rs), id);
        return list.isEmpty() ? Optional.empty() : Optional.of(list.get(0));
    }

    public Inventory save(Inventory inventory) {
        inventory.calculateTotalPrice();
        if (inventory.getId() == null) {
            KeyHolder keyHolder = new GeneratedKeyHolder();
            jdbc.update(connection -> {
                PreparedStatement ps = connection.prepareStatement(
                    "INSERT INTO inventories (name, category, quantity, unit_price, total_price, description, created_at) VALUES (?, ?, ?, ?, ?, ?, ?)",
                    Statement.RETURN_GENERATED_KEYS
                );
                ps.setString(1, inventory.getName());
                ps.setString(2, inventory.getCategory());
                ps.setInt(3, inventory.getQuantity() != null ? inventory.getQuantity() : 0);
                ps.setBigDecimal(4, inventory.getUnitPrice());
                ps.setBigDecimal(5, inventory.getTotalPrice());
                ps.setString(6, inventory.getDescription());
                ps.setTimestamp(7, java.sql.Timestamp.valueOf(LocalDateTime.now()));
                return ps;
            }, keyHolder);
            Number key = keyHolder.getKey();
            if (key != null) {
                inventory.setId(key.longValue());
            }
        } else {
            jdbc.update(
                "UPDATE inventories SET name = ?, category = ?, quantity = ?, unit_price = ?, total_price = ?, description = ? WHERE id = ?",
                inventory.getName(), inventory.getCategory(),
                inventory.getQuantity() != null ? inventory.getQuantity() : 0,
                inventory.getUnitPrice(), inventory.getTotalPrice(), inventory.getDescription(),
                inventory.getId()
            );
        }
        return inventory;
    }

    public void delete(Long id) {
        jdbc.update("DELETE FROM inventories WHERE id = ?", id);
    }

    public long count() {
        return jdbc.queryForObject("SELECT COUNT(*) FROM inventories", Long.class);
    }

    public BigDecimal totalSales() {
        BigDecimal sum = jdbc.queryForObject("SELECT COALESCE(SUM(total_price), 0) FROM inventories", BigDecimal.class);
        return sum != null ? sum : BigDecimal.ZERO;
    }

    public List<String> getCategories() {
        return jdbc.queryForList("SELECT DISTINCT category FROM inventories ORDER BY category", String.class);
    }

    public long countLowStock() {
        return jdbc.queryForObject("SELECT COUNT(*) FROM inventories WHERE quantity < 10", Long.class);
    }

    public long itemTypes() {
        return jdbc.queryForObject("SELECT COUNT(DISTINCT category) FROM inventories", Long.class);
    }

    public BigDecimal salesPerMonth() {
        BigDecimal sum = jdbc.queryForObject(
            "SELECT COALESCE(SUM(total_price), 0) FROM inventories WHERE strftime('%Y-%m', created_at) = strftime('%Y-%m', 'now')",
            BigDecimal.class);
        return sum != null ? sum : BigDecimal.ZERO;
    }

    private Inventory mapRow(java.sql.ResultSet rs) throws java.sql.SQLException {
        Inventory inv = new Inventory();
        inv.setId(rs.getLong("id"));
        inv.setName(rs.getString("name"));
        inv.setCategory(rs.getString("category"));
        inv.setQuantity(rs.getInt("quantity"));
        inv.setUnitPrice(rs.getBigDecimal("unit_price"));
        inv.setTotalPrice(rs.getBigDecimal("total_price"));
        inv.setDescription(rs.getString("description"));
        java.sql.Timestamp ts = rs.getTimestamp("created_at");
        inv.setCreatedAt(ts != null ? ts.toLocalDateTime() : LocalDateTime.now());
        return inv;
    }
}
