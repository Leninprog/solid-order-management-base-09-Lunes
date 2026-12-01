public class OrderConfirmationService {

    private final OrderConfirmationNotifier confirmationNotifier;

    public OrderConfirmationService() {
        this(new OrderConfirmationNotifier());
    }

    public OrderConfirmationService(OrderConfirmationNotifier confirmationNotifier) {
        this.confirmationNotifier = confirmationNotifier;
    }

    public void sendConfirmation(Order order) {
        confirmationNotifier.notifyOrderConfirmed(order);
    }
}