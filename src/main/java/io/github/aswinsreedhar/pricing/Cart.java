package io.github.aswinsreedhar.pricing;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

public class Cart {

    private final Customer customer;
    private final String region;
    private final List<CartItem> items = new ArrayList<>();
    private final Set<String> couponCodes = new LinkedHashSet<>();

    public Cart(Customer customer, String region) {
        this.customer = customer;
        this.region = region;
    }

    public Cart add(CartItem item) {
        items.add(item);
        return this;
    }

    public Cart coupon(String code) {
        couponCodes.add(code.trim().toUpperCase());
        return this;
    }

    public Customer getCustomer() {
        return customer;
    }

    public String getRegion() {
        return region;
    }

    public List<CartItem> getItems() {
        return items;
    }

    public Set<String> getCouponCodes() {
        return couponCodes;
    }

    public BigDecimal getSubtotal() {
        return Money.of(items.stream()
                .map(CartItem::getLineTotal)
                .reduce(BigDecimal.ZERO, BigDecimal::add));
    }
}
