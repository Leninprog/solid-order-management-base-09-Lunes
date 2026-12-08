import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public class SolidScenariosTest {
    private static int passed;
    private static void check(String name, boolean condition) {
        if (!condition) throw new AssertionError(name);
        passed++;
        System.out.println("PASS: " + name);
    }

    public static void main(String[] args) {
        discountScenarios();
        paymentScenarios();
        notificationScenarios();
        repositoryScenarios(new MemoryOrderRepository());
        repositoryScenarios(new ListOrderRepository());
        System.out.println("Passed: " + passed);
    }

    private static void paymentScenarios() {
        Payment[] payments = { new CreditCardPayment(), new DeferredPayment() };
        for (Payment payment : payments) {
            long collected = payment.pay(8000);
            check("Payment contract: " + payment.getClass().getSimpleName(),
                    collected >= 0 && collected <= 8000);
        }
        check("Immediate collects in full", new CreditCardPayment().pay(8000) == 8000);
        check("Deferred collects nothing today", new DeferredPayment().pay(8000) == 0);
    }

    private static void notificationScenarios() {
        List<String> sent = new ArrayList<>();
        new OrderConfirmationNotifier(sent::add)
                .notifyOrderConfirmed(new Order("N1", 10000, "REGULAR"));
        check("Email confirmation message",
                sent.size() == 1 && sent.get(0).equals("Order confirmed: N1"));
        check("Invoice format",
                new InvoiceGenerator().generateInvoice(new Order("N1", 10000, "REGULAR"), 9500, 9500)
                        .equals("INVOICE N1 | total cents=9500 | collected cents=9500"));
    }

    // Same processing logic, different storage.
    private static void repositoryScenarios(OrderRepository repository) {
        String name = repository.getClass().getSimpleName();
        List<String> sent = new ArrayList<>();
        OrderService service = new OrderService(
                repository,
                new DiscountCalculator(DiscountPolicies.standard()),
                new InvoiceGenerator(),
                new OrderConfirmationNotifier(sent::add));
        Order order = new Order("R1", 10000, "VIP");

        PrintStream console = System.out;
        ByteArrayOutputStream output = new ByteArrayOutputStream();
        long collected;
        System.setOut(new PrintStream(output));
        try {
            collected = service.processOrder(order, new CreditCardPayment());
        } finally {
            System.setOut(console);
        }

        check(name + ": VIP order collected", collected == 8000);
        check(name + ": invoice printed", output.toString().trim()
                .equals("INVOICE R1 | total cents=8000 | collected cents=8000"));
        check(name + ": confirmation sent",
                sent.size() == 1 && sent.get(0).equals("Order confirmed: R1"));
        check(name + ": stored order found", service.findOrder("R1") == order);
        check(name + ": unknown order is null", service.findOrder("missing") == null);

        Order replacement = new Order("R1", 500, "REGULAR");
        repository.save(replacement);
        check(name + ": same id replaces order", repository.find("R1") == replacement);
    }

    private static void discountScenarios() {
        DiscountCalculator calculator = new DiscountCalculator(DiscountPolicies.standard());
        check("VIP discount 20%", calculator.finalAmount(new Order("V1", 10000, "VIP")) == 8000);

        // A new policy is added without modifying DiscountCalculator.
        Map<String, DiscountPolicy> policies = DiscountPolicies.standard();
        policies.put("STUDENT", total -> total - 1000);
        check("New policy without changing calculator",
                new DiscountCalculator(policies).finalAmount(new Order("S1", 10000, "STUDENT")) == 9000);
    }
}
