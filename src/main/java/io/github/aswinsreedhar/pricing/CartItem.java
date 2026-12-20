package io.github.aswinsreedhar.pricing;

import java.math.BigDecimal;

public class CartItem {

    private final String sku;
    private final String category;
    private final BigDecimal unitPrice;
    private final int quantity;

    public CartItem(String sku, String category, String unitPrice, int quantity) {
        this.sku = sku;
        this.category = category;
        this.unitPrice = Money.of(unitPrice);
        this.quantity = quantity;
    }

    public String getSku() {
        return sku;
    }

    public String getCategory() {
        return category;
    }

    public BigDecimal getUnitPrice() {
        return unitPrice;
    }

    public int getQuantity() {
        return quantity;
    }

    public BigDecimal getLineTotal() {
        return Money.of(unitPrice.multiply(BigDecimal.valueOf(quantity)));
    }

    @Override
    public String toString() {
        return quantity + " x " + sku;
    }
}
