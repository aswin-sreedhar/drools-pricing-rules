package io.github.aswinsreedhar.pricing;

import java.math.BigDecimal;
import java.util.stream.Collectors;
import org.kie.api.KieBase;
import org.kie.api.runtime.KieRuntimeFactory;
import org.kie.dmn.api.core.DMNContext;
import org.kie.dmn.api.core.DMNModel;
import org.kie.dmn.api.core.DMNResult;
import org.kie.dmn.api.core.DMNRuntime;

/** Runs the two DMN decision tables: loyalty tier and shipping fee. */
public class PricingDecisions {

    private static final String NS = "https://github.com/aswin-sreedhar/drools-pricing-rules/";

    private final DMNRuntime runtime;
    private final DMNModel tierModel;
    private final DMNModel shippingModel;

    public PricingDecisions(KieBase kieBase) {
        this.runtime = KieRuntimeFactory.of(kieBase).get(DMNRuntime.class);
        this.tierModel = model("loyalty-tier", "Loyalty Tier");
        this.shippingModel = model("shipping-fee", "Shipping Fee");
    }

    private DMNModel model(String path, String name) {
        DMNModel model = runtime.getModel(NS + path, name);
        if (model == null) {
            throw new IllegalStateException("DMN model not found: " + name);
        }
        return model;
    }

    public String loyaltyTier(BigDecimal annualSpend, int ordersLastYear) {
        DMNContext ctx = runtime.newContext();
        ctx.set("Annual Spend", annualSpend);
        ctx.set("Orders Last Year", ordersLastYear);
        return (String) evaluate(tierModel, ctx, "Loyalty Tier");
    }

    public BigDecimal shippingFee(String region, BigDecimal orderTotal, String tier) {
        DMNContext ctx = runtime.newContext();
        ctx.set("Region", region);
        ctx.set("Order Total", orderTotal);
        ctx.set("Loyalty Tier", tier);
        return Money.of(evaluate(shippingModel, ctx, "Shipping Fee"));
    }

    private Object evaluate(DMNModel model, DMNContext ctx, String decision) {
        DMNResult result = runtime.evaluateAll(model, ctx);
        if (result.hasErrors()) {
            String messages = result.getMessages().stream()
                    .map(Object::toString)
                    .collect(Collectors.joining("; "));
            throw new IllegalStateException("DMN " + decision + " failed: " + messages);
        }
        return result.getDecisionResultByName(decision).getResult();
    }
}
