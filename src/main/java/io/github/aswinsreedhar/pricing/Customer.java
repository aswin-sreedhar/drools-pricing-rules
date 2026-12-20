package io.github.aswinsreedhar.pricing;

import java.math.BigDecimal;

public class Customer {

    private final String id;
    private final boolean firstOrder;
    private final BigDecimal annualSpend;
    private final int ordersLastYear;
    private String tier;

    public Customer(String id, boolean firstOrder, String annualSpend, int ordersLastYear) {
        this.id = id;
        this.firstOrder = firstOrder;
        this.annualSpend = Money.of(annualSpend);
        this.ordersLastYear = ordersLastYear;
    }

    public String getId() {
        return id;
    }

    public boolean isFirstOrder() {
        return firstOrder;
    }

    public BigDecimal getAnnualSpend() {
        return annualSpend;
    }

    public int getOrdersLastYear() {
        return ordersLastYear;
    }

    /** Set by the loyalty tier DMN table before the rules run. */
    public String getTier() {
        return tier;
    }

    public void setTier(String tier) {
        this.tier = tier;
    }
}
