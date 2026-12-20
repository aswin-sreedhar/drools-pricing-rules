# drools-pricing-rules

Cart pricing for an online store, written as business rules with
[Drools](https://www.drools.org/). It shows how DRL rules and DMN decision
tables can work together in one small, tested Java project.

## What it shows

| Feature | Where |
| --- | --- |
| DRL rules in agenda groups | `src/main/resources/rules/pricing.drl` |
| Salience to pick the bigger line discount | `Accessories sale` and `Bulk buy` rules |
| Activation group so coupons don't stack | `one-coupon` group |
| Dynamic salience so the best coupon wins | coupon rules |
| `accumulate` to cap the total discount | `Cap total discount at 30% of subtotal` |
| `from` and `not` to report unused coupons | `Note coupons that were not applied` |
| DMN decision tables with the FIRST hit policy | `src/main/resources/dmn/` |

## How a cart is priced

1. **Loyalty tier (DMN).** `loyalty-tier.dmn` turns annual spend and order
   count into GOLD, SILVER or BRONZE.
2. **Discounts (DRL).** The rules run in four agenda groups:
   - `line-discounts`: 15% off accessories, or 10% off a line of 5 or more.
     A line only gets one of these, and salience puts the bigger one first.
   - `coupons`: SAVE20, FLAT250 and WELCOME10. They share the activation
     group `one-coupon`, so only one fires. Each rule's salience is the amount
     it would save, so the best coupon for that cart wins.
   - `loyalty`: 5% off for gold, 2% off for silver. This stacks with the rest.
   - `totals`: sums the discounts with `accumulate`, caps them at 30% of the
     subtotal, and notes any coupon that was not applied.
3. **Shipping fee (DMN).** `shipping-fee.dmn` picks a fee from the region,
   the total after discounts and the loyalty tier.

## Example

```java
Customer customer = new Customer("c-42", false, "60000", 15); // GOLD
Cart cart = new Cart(customer, "METRO")
        .add(new CartItem("LAMP-1", "HOME", "2000", 1))
        .coupon("FLAT250");

PriceSummary summary = new PricingService().price(cart);
// subtotal 2000.00, discounts 350.00 (FLAT250 + GOLD5), shipping 0.00, total 1650.00
```

## Run it

Needs Java 17 or later and Maven.

```bash
mvn test
```

## Project layout

```
src/main/java/.../pricing   model, PricingService, PricingDecisions (DMN)
src/main/resources/rules    pricing.drl
src/main/resources/dmn      loyalty-tier.dmn, shipping-fee.dmn
src/test/java/.../pricing   rule tests and DMN table tests
```

The prices, coupons and tiers are made up for the example.
