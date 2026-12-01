public class OrderService {

    private final MemoryOrderRepository repository;
    private final DiscountCalculator discounts;
    private final InvoiceGenerator invoices;
    private final OrderConfirmationService confirmationService;

    public OrderService() {
        this(
            new MemoryOrderRepository(),
            new DiscountCalculator(),
            new InvoiceGenerator(),
            new OrderConfirmationService()
        );
    }

    public OrderService(
            MemoryOrderRepository repository,
            DiscountCalculator discounts,
            InvoiceGenerator invoices,
            OrderConfirmationService confirmationService) {
        this.repository = repository;
        this.discounts = discounts;
        this.invoices = invoices;
        this.confirmationService = confirmationService;
    }

    public long processOrder(Order order, Payment payment) {
        long amount = discounts.finalAmount(order);
        long collected;
        if (payment instanceof DeferredPayment) {
            collected = 0; // Current business rule: deferred payment is allowed.
        } else {
            collected = payment.pay(amount);
        }
        repository.save(order);
        System.out.println(invoices.generateInvoice(order, amount, collected));
        confirmationService.sendConfirmation(order);
        return collected;
    }

    public Order findOrder(String id) {
        return repository.find(id);
    }
}