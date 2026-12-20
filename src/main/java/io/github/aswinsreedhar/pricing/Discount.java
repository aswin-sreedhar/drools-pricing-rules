package io.github.aswinsreedhar.pricing;

import java.math.BigDecimal;

/** A discount that a rule decided to give. Rules insert these as facts. */
public class Discount {

    public enum Kind { LINE, COUPON, LOYALTY }

    private final Kind kind;
    private final String code;
    private final String description;
    private final BigDecimal amount;
    private final CartItem item;

    private Discount(Kind kind, String code, String description, BigDecimal amount, CartItem item) {
        this.kind = kind;
        this.code = code;
        this.description = description;
        this.amount = Money.of(amount);
        this.item = item;
    }

    public static Discount line(String code, String description, CartItem item, BigDecimal amount) {
        return new Discount(Kind.LINE, code, description, amount, item);
    }

    public static Discount coupon(String code, String description, BigDecimal amount) {
        return new Discount(Kind.COUPON, code, description, amount, null);
    }

    public static Discount loyalty(String code, String description, BigDecimal amount) {
        return new Discount(Kind.LOYALTY, code, description, amount, null);
    }

    public Kind getKind() {
        return kind;
    }

    public String getCode() {
        return code;
    }

    public String getDescription() {
        return description;
    }

    public BigDecimal getAmount() {
        return amount;
    }

    public CartItem getItem() {
        return item;
    }

    @Override
    public String toString() {
        return code + " -" + amount + (item != null ? " (" + item + ")" : "");
    }
}
