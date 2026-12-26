package com.example.shopflow.features.sales;

import com.example.shopflow.features.inventory.domain.Warehouse;
import com.example.shopflow.features.product.domain.Product;
import com.example.shopflow.features.sales.domain.Sale;
import com.example.shopflow.features.sales.domain.SaleItem;
import com.example.shopflow.features.sales.domain.SaleSource;
import com.example.shopflow.features.user.domain.AppUser;
import com.example.shopflow.features.user.domain.Role;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.assertEquals;

class SaleCalculationTest {

    private Product laptop;
    private Product mouse;
    private Sale sale;

    @BeforeEach
    void setUp() {
        laptop = new Product(
                null,
                "SKU-LAP",
                "Laptop",
                null,
                new BigDecimal("1500.00"),
                new BigDecimal("1200.00"),
                new BigDecimal("1.00")
        );
        mouse = new Product(
                null,
                "SKU-MOU",
                "Mouse",
                null,
                new BigDecimal("25.50"),
                new BigDecimal("15.00"),
                new BigDecimal("1.00")
        );
        sale = new Sale(
                "SL-20260101-0001",
                new AppUser("Cashier", "cashier@shopflow.test", "hash", Role.CASHIER),
                new Warehouse("Main", null),
                null,
                SaleSource.ONLINE,
                null,
                new BigDecimal("10.00")
        );
    }

    @Test
    void shouldCalculateLineSubtotalWithThreeDecimalQuantity() {
        SaleItem item = new SaleItem(sale, mouse, new BigDecimal("2.500"));

        assertEquals(0, new BigDecimal("63.75").compareTo(item.getSubtotal()));
    }

    @Test
    void shouldCalculateSaleTotalsFromItems() {
        sale.addItem(new SaleItem(sale, laptop, new BigDecimal("1.000")));
        sale.addItem(new SaleItem(sale, mouse, new BigDecimal("2.000")));

        assertEquals(0, new BigDecimal("1551.00").compareTo(sale.getSubtotal()));
        assertEquals(0, new BigDecimal("155.10").compareTo(sale.getTaxAmount()));
        assertEquals(0, new BigDecimal("1706.10").compareTo(sale.getTotalAmount()));
    }

    @Test
    void shouldApplyDiscountToTotal() {
        sale.addItem(new SaleItem(sale, laptop, new BigDecimal("1.000")));
        sale.applyDiscount(new BigDecimal("500.00"));

        assertEquals(0, new BigDecimal("1100.00").compareTo(sale.getTotalAmount()));
    }

    @Test
    void shouldNotAllowDiscountAboveSubtotal() {
        sale.addItem(new SaleItem(sale, mouse, new BigDecimal("1.000")));
        sale.applyDiscount(new BigDecimal("999.00"));

        assertEquals(0, new BigDecimal("0.00").compareTo(sale.getTotalAmount()));
        assertEquals(0, new BigDecimal("25.50").compareTo(sale.getDiscountAmount()));
        assertEquals(0, new BigDecimal("0.00").compareTo(sale.getTaxAmount()));
    }

    @Test
    void shouldRecalculateTotalsWhenItemRemoved() {
        SaleItem laptopItem = new SaleItem(sale, laptop, new BigDecimal("1.000"));
        sale.addItem(laptopItem);
        sale.addItem(new SaleItem(sale, mouse, new BigDecimal("1.000")));

        sale.removeItem(laptopItem);

        assertEquals(0, new BigDecimal("25.50").compareTo(sale.getSubtotal()));
    }

    @Test
    void shouldCalculateTaxOnDiscountedSubtotal() {
        sale.addItem(new SaleItem(sale, laptop, new BigDecimal("2.000")));
        sale.applyDiscount(new BigDecimal("300.00"));

        assertEquals(0, new BigDecimal("3000.00").compareTo(sale.getSubtotal()));
        assertEquals(0, new BigDecimal("270.00").compareTo(sale.getTaxAmount()));
        assertEquals(0, new BigDecimal("2970.00").compareTo(sale.getTotalAmount()));
    }

    @Test
    void shouldCalculateGrossProfitFromCostAtSale() {
        sale.addItem(new SaleItem(sale, laptop, new BigDecimal("1.000")));

        assertEquals(0, new BigDecimal("300.00").compareTo(sale.getGrossProfit()));
    }
}
