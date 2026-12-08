public class OrderConfirmationNotifier {

    private final EmailSender emailSender;

    public OrderConfirmationNotifier(EmailSender emailSender) {
        this.emailSender = emailSender;
    }

    public void notifyOrderConfirmed(Order order) {
        emailSender.sendEmail("Order confirmed: " + order.getId());
    }
}