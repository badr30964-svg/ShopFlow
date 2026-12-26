package com.example.shopflow.desktop;

import com.example.shopflow.features.inventory.application.InventoryService;
import com.example.shopflow.features.inventory.domain.MovementType;
import com.example.shopflow.features.inventory.domain.Warehouse;
import com.example.shopflow.features.inventory.infrastructure.WarehouseRepository;
import com.example.shopflow.features.inventory.presentation.dto.StockMovementRequest;
import com.example.shopflow.features.product.domain.Category;
import com.example.shopflow.features.product.domain.Product;
import com.example.shopflow.features.product.infrastructure.CategoryRepository;
import com.example.shopflow.features.product.infrastructure.ProductRepository;
import com.example.shopflow.features.user.domain.AppUser;
import com.example.shopflow.features.user.domain.Role;
import com.example.shopflow.features.user.infrastructure.AppUserRepository;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;

@Component
@Profile("desktop")
public class DesktopDataSeeder implements ApplicationRunner {

    private static final String MANAGER_EMAIL = "manager@shopflow.local";
    private static final String CASHIER_EMAIL = "cashier@shopflow.local";
    private static final String DEFAULT_PASSWORD = "ShopFlow123!";

    private final AppUserRepository userRepository;
    private final WarehouseRepository warehouseRepository;
    private final CategoryRepository categoryRepository;
    private final ProductRepository productRepository;
    private final InventoryService inventoryService;
    private final PasswordEncoder passwordEncoder;

    public DesktopDataSeeder(
            AppUserRepository userRepository,
            WarehouseRepository warehouseRepository,
            CategoryRepository categoryRepository,
            ProductRepository productRepository,
            InventoryService inventoryService,
            PasswordEncoder passwordEncoder
    ) {
        this.userRepository = userRepository;
        this.warehouseRepository = warehouseRepository;
        this.categoryRepository = categoryRepository;
        this.productRepository = productRepository;
        this.inventoryService = inventoryService;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    @Transactional
    public void run(ApplicationArguments args) {
        if (userRepository.count() > 0) {
            return;
        }
        AppUser manager = userRepository.save(new AppUser(
                "ShopFlow Manager",
                MANAGER_EMAIL,
                passwordEncoder.encode(DEFAULT_PASSWORD),
                Role.MANAGER
        ));
        userRepository.save(new AppUser(
                "ShopFlow Cashier",
                CASHIER_EMAIL,
                passwordEncoder.encode(DEFAULT_PASSWORD),
                Role.CASHIER
        ));
        Warehouse warehouse = warehouseRepository.save(new Warehouse("Main Store", "Shop floor"));
        Category beverages = categoryRepository.save(new Category("Beverages", "Cold drinks"));
        Category snacks = categoryRepository.save(new Category("Snacks", "Chips and biscuits"));
        Category household = categoryRepository.save(new Category("Household", "Cleaning and home"));
        List<Product> products = List.of(
                productRepository.save(new Product(beverages, "BEV-100", "Pepsi 1L", null,
                        new BigDecimal("15.00"), new BigDecimal("11.00"), new BigDecimal("10"))),
                productRepository.save(new Product(beverages, "BEV-101", "Water 600ml", null,
                        new BigDecimal("5.00"), new BigDecimal("3.00"), new BigDecimal("12"))),
                productRepository.save(new Product(snacks, "SNK-100", "Chips Salt", null,
                        new BigDecimal("10.00"), new BigDecimal("7.00"), new BigDecimal("8"))),
                productRepository.save(new Product(snacks, "SNK-101", "Chocolate Bar", null,
                        new BigDecimal("12.00"), new BigDecimal("8.50"), new BigDecimal("6"))),
                productRepository.save(new Product(household, "HOM-100", "Dish Soap 500ml", null,
                        new BigDecimal("25.00"), new BigDecimal("18.00"), new BigDecimal("5")))
        );
        for (Product product : products) {
            inventoryService.recordMovement(new StockMovementRequest(
                    product.getId(),
                    warehouse.getId(),
                    MovementType.IN,
                    new BigDecimal("50"),
                    "Opening stock",
                    Boolean.FALSE
            ), manager);
        }
    }
}
