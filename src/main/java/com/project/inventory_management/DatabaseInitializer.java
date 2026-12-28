package com.project.inventory_management;

import com.project.inventory_management.repository.InventoryRepository;
import com.project.inventory_management.repository.UserRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;

@Component
public class DatabaseInitializer implements CommandLineRunner {

    private final UserRepository userRepository;
    private final InventoryRepository inventoryRepository;
    private final JdbcTemplate jdbc;

    public DatabaseInitializer(UserRepository userRepository, InventoryRepository inventoryRepository,
                               JdbcTemplate jdbc) {
        this.userRepository = userRepository;
        this.inventoryRepository = inventoryRepository;
        this.jdbc = jdbc;
    }

    @Override
    public void run(String... args) throws Exception {
        userRepository.createTable();
        inventoryRepository.createTable();
        createSessionTable();
    }

    private void createSessionTable() {
        jdbc.execute("""
            CREATE TABLE IF NOT EXISTS SPRING_SESSION (
                PRIMARY_ID CHAR(36) NOT NULL,
                SESSION_ID CHAR(36) NOT NULL,
                CREATION_TIME BIGINT NOT NULL,
                LAST_ACCESS_TIME BIGINT NOT NULL,
                MAX_INACTIVE_INTERVAL INT NOT NULL,
                EXPIRY_TIME BIGINT NOT NULL,
                PRINCIPAL_NAME VARCHAR(100),
                CONSTRAINT SPRING_SESSION_PK PRIMARY KEY (PRIMARY_ID)
            )
            """);
        // Add EXPIRY_TIME column if the table already exists without it
        try {
            jdbc.execute("ALTER TABLE SPRING_SESSION ADD COLUMN EXPIRY_TIME BIGINT NOT NULL DEFAULT 0");
        } catch (Exception e) {
            // Column already exists — safe to ignore
        }
        jdbc.execute("CREATE UNIQUE INDEX IF NOT EXISTS SPRING_SESSION_IX1 ON SPRING_SESSION (SESSION_ID)");
        jdbc.execute("CREATE INDEX IF NOT EXISTS SPRING_SESSION_IX2 ON SPRING_SESSION (LAST_ACCESS_TIME)");
        jdbc.execute("CREATE INDEX IF NOT EXISTS SPRING_SESSION_IX3 ON SPRING_SESSION (EXPIRY_TIME)");
        jdbc.execute("CREATE INDEX IF NOT EXISTS SPRING_SESSION_IX4 ON SPRING_SESSION (PRINCIPAL_NAME)");
    }
}
