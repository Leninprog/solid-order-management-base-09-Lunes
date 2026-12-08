import java.util.HashMap;
import java.util.Map;

public final class DiscountPolicies {
    private DiscountPolicies() { }

    public static Map<String, DiscountPolicy> standard() {
        Map<String, DiscountPolicy> policies = new HashMap<>();
        policies.put("REGULAR", new PercentageDiscount(5));
        policies.put("PREMIUM", new PercentageDiscount(10));
        policies.put("VIP", new PercentageDiscount(20));
        return policies;
    }
}
