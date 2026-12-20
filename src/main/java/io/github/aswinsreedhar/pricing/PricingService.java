package io.github.aswinsreedhar.pricing;

import org.kie.api.KieServices;
import org.kie.api.runtime.KieContainer;
import org.kie.api.runtime.KieSession;

/**
 * Prices a cart in three steps:
 * 1. DMN works out the customer's loyalty tier.
 * 2. DRL rules work out the discounts.
 * 3. DMN works out the shipping fee on the discounted total.
 */
public class PricingService {

    private final KieContainer container;
    private final PricingDecisions decisions;

    public PricingService() {
        this.container = KieServices.get().getKieClasspathContainer();
        this.decisions = new PricingDecisions(container.getKieBase("pricing"));
    }

    public PriceSummary price(Cart cart) {
        Customer customer = cart.getCustomer();
        customer.setTier(decisions.loyaltyTier(customer.getAnnualSpend(), customer.getOrdersLastYear()));

        PriceSummary summary = new PriceSummary();
        summary.setSubtotal(cart.getSubtotal());
        runRules(cart, summary);

        summary.setShippingFee(decisions.shippingFee(
                cart.getRegion(),
                summary.getSubtotal().subtract(summary.getDiscountTotal()),
                customer.getTier()));
        return summary;
    }

    private void runRules(Cart cart, PriceSummary summary) {
        KieSession session = container.newKieSession("pricingSession");
        try {
            session.insert(cart);
            session.insert(cart.getCustomer());
            cart.getItems().forEach(session::insert);
            session.insert(summary);

            // The agenda is a stack, so push the last group first.
            session.getAgenda().getAgendaGroup("totals").setFocus();
            session.getAgenda().getAgendaGroup("loyalty").setFocus();
            session.getAgenda().getAgendaGroup("coupons").setFocus();
            session.getAgenda().getAgendaGroup("line-discounts").setFocus();
            session.fireAllRules();
        } finally {
            session.dispose();
        }
    }
}
