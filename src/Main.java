public class Main {
    public static void main(String[] args) {
        // Composition root: concrete implementations are chosen only here.
        OrderService service = new OrderService(
                new MemoryOrderRepository(),
                new DiscountCalculator(DiscountPolicies.standard()),
                new InvoiceGenerator(),
                new OrderConfirmationNotifier(new EmailNotification()));
        service.processOrder(new Order("A01", 10000, "REGULAR"), new CreditCardPayment());
        service.processOrder(new Order("A02", 20000, "PREMIUM"), new DeferredPayment());
    }
}
