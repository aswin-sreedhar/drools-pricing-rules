package io.github.aswinsreedhar.pricing;

import org.kie.api.KieServices;
import org.kie.api.runtime.KieContainer;
import org.kie.api.runtime.KieSession;

/** Prices a cart by running the DRL rules. */
public class PricingService {

    private final KieContainer container;

    public PricingService() {
        this.container = KieServices.get().getKieClasspathContainer();
    }

    public PriceSummary price(Cart cart) {
        PriceSummary summary = new PriceSummary();
        summary.setSubtotal(cart.getSubtotal());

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
        return summary;
    }
}
