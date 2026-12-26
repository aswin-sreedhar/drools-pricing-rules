package io.github.aswinsreedhar.pricing;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.math.BigDecimal;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

class PricingRulesTest {

    private static PricingService service;

    @BeforeAll
    static void setUp() {
        service = new PricingService();
    }

    /** Picks spend and order counts that land in each tier of the loyalty DMN table. */
    private static Customer customer(String tier, boolean firstOrder) {
        return switch (tier) {
            case "GOLD" -> new Customer("c-gold", firstOrder, "60000", 15);
            case "SILVER" -> new Customer("c-silver", firstOrder, "25000", 4);
            default -> new Customer("c-bronze", firstOrder, "1000", 1);
        };
    }

    private static BigDecimal amount(String value) {
        return Money.of(value);
    }

    @Test
    void noDiscountsForPlainCart() {
        Cart cart = new Cart(customer("BRONZE", false), "METRO")
                .add(new CartItem("BOOK-1", "BOOKS", "400", 2));

        PriceSummary result = service.price(cart);

        assertEquals(amount("800"), result.getSubtotal());
        assertEquals(amount("0"), result.getDiscountTotal());
        assertTrue(result.getDiscounts().isEmpty());
    }

    @Test
    void bulkDiscountOnLineOfFive() {
        Cart cart = new Cart(customer("BRONZE", false), "METRO")
                .add(new CartItem("PEN-1", "STATIONERY", "50", 5));

        PriceSummary result = service.price(cart);

        assertTrue(result.hasDiscount("BULK10"));
        assertEquals(amount("25"), result.getDiscountTotal());
    }

    @Test
    void higherSalienceLineDiscountWinsForSameLine() {
        // 6 phone cases qualify for both. Only the 15% accessories sale applies.
        Cart cart = new Cart(customer("BRONZE", false), "METRO")
                .add(new CartItem("CASE-1", "ACCESSORIES", "100", 6));

        PriceSummary result = service.price(cart);

        assertTrue(result.hasDiscount("ACC15"));
        assertFalse(result.hasDiscount("BULK10"));
        assertEquals(amount("90"), result.getDiscountTotal());
    }

    @Test
    void couponsDoNotStackAndBestOneWins() {
        // Subtotal 4000: SAVE20 = 800, WELCOME10 = 400, FLAT250 = 250.
        Cart cart = new Cart(customer("BRONZE", true), "METRO")
                .add(new CartItem("LAMP-1", "HOME", "2000", 2))
                .coupon("FLAT250").coupon("WELCOME10").coupon("SAVE20");

        PriceSummary result = service.price(cart);

        assertTrue(result.hasDiscount("SAVE20"));
        assertFalse(result.hasDiscount("FLAT250"));
        assertFalse(result.hasDiscount("WELCOME10"));
        assertEquals(amount("800"), result.getDiscountTotal());
        assertTrue(result.getNotes().contains("Coupon FLAT250 was not applied"));
        assertTrue(result.getNotes().contains("Coupon WELCOME10 was not applied"));
    }

    @Test
    void flatCouponBeatsPercentOnSmallerCart() {
        // Subtotal 2000: FLAT250 = 250 beats WELCOME10 = 200.
        Cart cart = new Cart(customer("BRONZE", true), "METRO")
                .add(new CartItem("LAMP-1", "HOME", "2000", 1))
                .coupon("WELCOME10").coupon("FLAT250");

        PriceSummary result = service.price(cart);

        assertTrue(result.hasDiscount("FLAT250"));
        assertEquals(amount("250"), result.getDiscountTotal());
    }

    @Test
    void welcomeCouponOnlyAppliesOnFirstOrder() {
        Cart first = new Cart(customer("BRONZE", true), "METRO")
                .add(new CartItem("LAMP-1", "HOME", "1000", 1))
                .coupon("WELCOME10");
        Cart later = new Cart(customer("BRONZE", false), "METRO")
                .add(new CartItem("LAMP-1", "HOME", "1000", 1))
                .coupon("WELCOME10");

        PriceSummary firstResult = service.price(first);
        PriceSummary laterResult = service.price(later);

        assertTrue(firstResult.hasDiscount("WELCOME10"));
        assertEquals(amount("100"), firstResult.getDiscountTotal());
        assertFalse(laterResult.hasDiscount("WELCOME10"));
        assertEquals(amount("0"), laterResult.getDiscountTotal());
        assertTrue(laterResult.getNotes().contains("Coupon WELCOME10 was not applied"));
    }

    @Test
    void couponBelowMinimumIsNoted() {
        Cart cart = new Cart(customer("BRONZE", false), "METRO")
                .add(new CartItem("BOOK-1", "BOOKS", "500", 1))
                .coupon("save20");

        PriceSummary result = service.price(cart);

        assertTrue(result.getDiscounts().isEmpty());
        assertEquals(1, result.getNotes().size());
        assertEquals("Coupon SAVE20 was not applied", result.getNotes().get(0));
    }

    @Test
    void goldMemberDiscountStacksWithCoupon() {
        // Subtotal 2000: FLAT250 + 5% gold (100).
        Cart cart = new Cart(customer("GOLD", false), "METRO")
                .add(new CartItem("LAMP-1", "HOME", "2000", 1))
                .coupon("FLAT250");

        PriceSummary result = service.price(cart);

        assertTrue(result.hasDiscount("GOLD5"));
        assertTrue(result.hasDiscount("FLAT250"));
        assertEquals(amount("350"), result.getDiscountTotal());
        assertEquals(amount("1650"), result.getTotal());
    }

    @Test
    void totalDiscountIsCappedAtThirtyPercent() {
        // Accessories 15% + SAVE20 20% + gold 5% = 40% of 3000, capped at 900.
        Cart cart = new Cart(customer("GOLD", false), "METRO")
                .add(new CartItem("HEADSET-1", "ACCESSORIES", "3000", 1))
                .coupon("SAVE20");

        PriceSummary result = service.price(cart);

        assertEquals(3, result.getDiscounts().size());
        assertTrue(result.isCapped());
        assertEquals(amount("900"), result.getDiscountTotal());
        assertEquals(amount("2100"), result.getTotal());
    }
}
