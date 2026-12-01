public class OrderConfirmationNotifier {

    private final NotificationService notifications;

    public OrderConfirmationNotifier() {
        this(new EmailNotification());
    }

    public OrderConfirmationNotifier(NotificationService notifications) {
        this.notifications = notifications;
    }

    public void notifyOrderConfirmed(Order order) {
        notifications.sendEmail("Order confirmed: " + order.getId());
    }
}