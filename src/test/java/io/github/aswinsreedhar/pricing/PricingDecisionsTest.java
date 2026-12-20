package io.github.aswinsreedhar.pricing;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.kie.api.KieServices;

class PricingDecisionsTest {

    private static PricingDecisions decisions;

    @BeforeAll
    static void setUp() {
        decisions = new PricingDecisions(KieServices.get().getKieClasspathContainer().getKieBase("pricing"));
    }

    @ParameterizedTest(name = "spend {0}, {1} orders -> {2}")
    @CsvSource({
        "60000, 15, GOLD",
        "60000, 5,  SILVER",
        "25000, 2,  SILVER",
        "5000,  12, SILVER",
        "5000,  3,  BRONZE",
        "0,     0,  BRONZE"
    })
    void loyaltyTierTable(String spend, int orders, String expected) {
        assertEquals(expected, decisions.loyaltyTier(Money.of(spend), orders));
    }

    @ParameterizedTest(name = "{0}, total {1}, {2} -> {3}")
    @CsvSource({
        "METRO,    500,  GOLD,   0",
        "REMOTE,   500,  GOLD,   0",
        "METRO,    999,  BRONZE, 0",
        "METRO,    998,  BRONZE, 49",
        "REGIONAL, 2500, SILVER, 0",
        "REGIONAL, 1500, SILVER, 79",
        "REMOTE,   5000, SILVER, 149"
    })
    void shippingFeeTable(String region, String total, String tier, String expected) {
        assertEquals(Money.of(expected), decisions.shippingFee(region, Money.of(total), tier));
    }

    @Test
    void shippingUsesTotalAfterDiscounts() {
        // Subtotal 1050, FLAT250 is not allowed (under 1500), bulk 10% brings it to 945,
        // which is under the 999 free shipping line for metro.
        Cart cart = new Cart(new Customer("c-1", false, "1000", 1), "METRO")
                .add(new CartItem("MUG-1", "HOME", "210", 5));

        PriceSummary result = new PricingService().price(cart);

        assertEquals(Money.of("105"), result.getDiscountTotal());
        assertEquals(Money.of("49"), result.getShippingFee());
        assertEquals(Money.of("994"), result.getTotal());
    }
}
