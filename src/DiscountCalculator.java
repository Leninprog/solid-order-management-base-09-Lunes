import java.util.HashMap;
import java.util.Map;

public class DiscountCalculator {
    private static final DiscountPolicy NO_DISCOUNT = new PercentageDiscount(0);
    private final Map<String, DiscountPolicy> policies;

    public DiscountCalculator(Map<String, DiscountPolicy> policies) {
        this.policies = new HashMap<>(policies);
    }

    public long finalAmount(Order order) {
        return policies.getOrDefault(order.getCustomerType(), NO_DISCOUNT)
                .finalAmount(order.getTotalCents());
    }
}
