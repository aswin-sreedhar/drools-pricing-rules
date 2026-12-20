package io.github.aswinsreedhar.pricing;

public class Customer {

    private final String id;
    private final boolean firstOrder;
    private String tier;

    public Customer(String id, boolean firstOrder) {
        this.id = id;
        this.firstOrder = firstOrder;
    }

    public String getId() {
        return id;
    }

    public boolean isFirstOrder() {
        return firstOrder;
    }

    public String getTier() {
        return tier;
    }

    public void setTier(String tier) {
        this.tier = tier;
    }
}
