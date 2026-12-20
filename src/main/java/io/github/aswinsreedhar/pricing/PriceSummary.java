package io.github.aswinsreedhar.pricing;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

/** The result of pricing one cart. */
public class PriceSummary {

    private BigDecimal subtotal = Money.of(0);
    private BigDecimal discountTotal = Money.of(0);
    private boolean capped;
    private BigDecimal shippingFee = Money.of(0);
    private final List<Discount> discounts = new ArrayList<>();
    private final List<String> notes = new ArrayList<>();

    public BigDecimal getSubtotal() {
        return subtotal;
    }

    public void setSubtotal(BigDecimal subtotal) {
        this.subtotal = Money.of(subtotal);
    }

    public BigDecimal getDiscountTotal() {
        return discountTotal;
    }

    public void setDiscountTotal(BigDecimal discountTotal) {
        this.discountTotal = Money.of(discountTotal);
    }

    public boolean isCapped() {
        return capped;
    }

    public void setCapped(boolean capped) {
        this.capped = capped;
    }

    public BigDecimal getShippingFee() {
        return shippingFee;
    }

    public void setShippingFee(BigDecimal shippingFee) {
        this.shippingFee = Money.of(shippingFee);
    }

    public List<Discount> getDiscounts() {
        return discounts;
    }

    public List<String> getNotes() {
        return notes;
    }

    public void addNote(String note) {
        notes.add(note);
    }

    public BigDecimal getTotal() {
        return Money.of(subtotal.subtract(discountTotal).add(shippingFee));
    }

    public boolean hasDiscount(String code) {
        return discounts.stream().anyMatch(d -> d.getCode().equals(code));
    }
}
