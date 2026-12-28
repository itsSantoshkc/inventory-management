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
                user_id INTEGER NOT NULL,
                name VARCHAR(255) NOT NULL,
                category VARCHAR(255) NOT NULL,
                quantity INTEGER NOT NULL,
                unit_price DECIMAL(19,2) NOT NULL,
                total_price DECIMAL(19,2) NOT NULL,
                description TEXT,
                created_at DATETIME DEFAULT CURRENT_TIMESTAMP
            )
            """);
        // Add user_id column if the table already exists without it
        try {
            jdbc.execute("ALTER TABLE inventories ADD COLUMN user_id INTEGER NOT NULL DEFAULT 1");
        } catch (Exception e) {
            // Column already exists — safe to ignore
        }
    }

    public List<Inventory> findAll(Long userId) {
        return jdbc.query(
            "SELECT id, user_id, name, category, quantity, unit_price, total_price, description, created_at FROM inventories WHERE user_id = ? ORDER BY id DESC",
            (rs, rowNum) -> mapRow(rs),
            userId
        );
    }

    public Optional<Inventory> findById(Long id, Long userId) {
        List<Inventory> list = jdbc.query(
            "SELECT id, user_id, name, category, quantity, unit_price, total_price, description, created_at FROM inventories WHERE id = ? AND user_id = ?",
            (rs, rowNum) -> mapRow(rs),
            id, userId
        );
        return list.isEmpty() ? Optional.empty() : Optional.of(list.get(0));
    }

    public Inventory save(Inventory inventory, Long userId) {
        inventory.setUserId(userId);
        inventory.calculateTotalPrice();
        if (inventory.getId() == null) {
            KeyHolder keyHolder = new GeneratedKeyHolder();
            jdbc.update(connection -> {
                PreparedStatement ps = connection.prepareStatement(
                    "INSERT INTO inventories (user_id, name, category, quantity, unit_price, total_price, description, created_at) VALUES (?, ?, ?, ?, ?, ?, ?, ?)",
                    Statement.RETURN_GENERATED_KEYS
                );
                ps.setLong(1, inventory.getUserId());
                ps.setString(2, inventory.getName());
                ps.setString(3, inventory.getCategory());
                ps.setInt(4, inventory.getQuantity() != null ? inventory.getQuantity() : 0);
                ps.setBigDecimal(5, inventory.getUnitPrice());
                ps.setBigDecimal(6, inventory.getTotalPrice());
                ps.setString(7, inventory.getDescription());
                ps.setTimestamp(8, java.sql.Timestamp.valueOf(LocalDateTime.now()));
                return ps;
            }, keyHolder);
            Number key = keyHolder.getKey();
            if (key != null) {
                inventory.setId(key.longValue());
            }
        } else {
            // Only allow updating if the item belongs to this user
            jdbc.update(
                "UPDATE inventories SET name = ?, category = ?, quantity = ?, unit_price = ?, total_price = ?, description = ? WHERE id = ? AND user_id = ?",
                inventory.getName(), inventory.getCategory(),
                inventory.getQuantity() != null ? inventory.getQuantity() : 0,
                inventory.getUnitPrice(), inventory.getTotalPrice(), inventory.getDescription(),
                inventory.getId(), userId
            );
        }
        return inventory;
    }

    public void delete(Long id, Long userId) {
        jdbc.update("DELETE FROM inventories WHERE id = ? AND user_id = ?", id, userId);
    }

    public long count(Long userId) {
        return jdbc.queryForObject("SELECT COUNT(*) FROM inventories WHERE user_id = ?", Long.class, userId);
    }

    public BigDecimal totalSales(Long userId) {
        return jdbc.queryForObject("SELECT COALESCE(SUM(total_price), 0) FROM inventories WHERE user_id = ?", BigDecimal.class, userId);
    }

    public long itemTypes(Long userId) {
        return jdbc.queryForObject("SELECT COUNT(DISTINCT category) FROM inventories WHERE user_id = ?", Long.class, userId);
    }

    public long categoryCount(Long userId) {
        return jdbc.queryForObject("SELECT COUNT(DISTINCT category) FROM inventories WHERE user_id = ?", Long.class, userId);
    }

    public long lowStockCount(Long userId) {
        return jdbc.queryForObject("SELECT COUNT(*) FROM inventories WHERE user_id = ? AND quantity < 10", Long.class, userId);
    }

    public List<String> categories(Long userId) {
        return jdbc.queryForList("SELECT DISTINCT category FROM inventories WHERE user_id = ? ORDER BY category", String.class, userId);
    }

    public BigDecimal salesPerMonth(Long userId) {
        return jdbc.queryForObject(
            "SELECT COALESCE(SUM(total_price), 0) FROM inventories WHERE user_id = ? AND strftime('%Y-%m', created_at) = strftime('%Y-%m', 'now')",
            BigDecimal.class, userId);
    }

    private Inventory mapRow(java.sql.ResultSet rs) throws java.sql.SQLException {
        Inventory inv = new Inventory();
        inv.setId(rs.getLong("id"));
        inv.setUserId(rs.getLong("user_id"));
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
