import java.util.ArrayList;
import java.util.List;

public class Order {
    private static final int MAX_QUANTITY = 50;

    private final String orderId;
    private final String customerName;
    private final List<OrderItem> items = new ArrayList<>();
    private OrderStatus status = OrderStatus.PENDING;
    private String paymentMethodName = "";
    private double paymentFee = 0;
    private double amountPaid = 0;

    public Order(String orderId, String customerName) {
        if (customerName == null || customerName.isBlank()) {
            throw new IllegalArgumentException("Customer name cannot be empty.");
        }
        this.orderId = orderId;
        this.customerName = customerName.trim();
    }

    public String getOrderId() {
        return orderId;
    }

    public String getCustomerName() {
        return customerName;
    }

    public OrderStatus getStatus() {
        return status;
    }

    public String getPaymentMethodName() {
        return paymentMethodName;
    }

    public double getPaymentFee() {
        return paymentFee;
    }

    public double getAmountPaid() {
        return amountPaid;
    }

    public List<OrderItem> getItems() {
        return List.copyOf(items);
    }

    private void requirePending() {
        if (status != OrderStatus.PENDING) {
            throw new IllegalStateException(
                    "Items can only be changed while the order is PENDING. Current status: " + status);
        }
    }

    private void requireMoveTo(OrderStatus next) {
        if (!status.canMoveTo(next)) {
            throw new IllegalStateException(
                    "Cannot move order " + orderId + " from " + status + " to " + next + ".");
        }
    }

    private OrderItem findItem(String productId) {
        for (OrderItem item : items) {
            if (item.getProduct().getId().equalsIgnoreCase(productId.trim())) {
                return item;
            }
        }
        return null;
    }

    public OrderItem addItem(Product product, int quantity) {
        requirePending();
        if (product == null) {
            throw new IllegalArgumentException("Product cannot be null.");
        }
        if (quantity < 1 || quantity > MAX_QUANTITY) {
            throw new IllegalArgumentException("Quantity must be between 1 and " + MAX_QUANTITY + ".");
        }
        OrderItem existing = findItem(product.getId());
        if (existing != null) {
            existing.increaseQuantity(quantity);
            return existing;
        }
        OrderItem item = new OrderItem(product, quantity);
        items.add(item);
        return item;
    }

    public void removeItem(String productId) {
        requirePending();
        OrderItem item = (productId == null) ? null : findItem(productId);
        if (item == null) {
            throw new IllegalArgumentException(
                    "Product " + (productId == null ? "" : productId.trim().toUpperCase())
                            + " is not in order " + orderId + ".");
        }
        items.remove(item);
    }

    public double calculateTotal() {
        double total = 0;
        for (OrderItem item : items) {
            total += item.getTotal();
        }
        return total;
    }

    public boolean pay(PaymentMethod method) {
        if (method == null) {
            throw new IllegalArgumentException("Payment method cannot be null.");
        }
        requireMoveTo(OrderStatus.PAID);
        if (items.isEmpty()) {
            throw new IllegalStateException("Cannot pay for an empty order.");
        }
        double total = calculateTotal();
        double fee = method.calculateFee(total);
        double amount = total + fee;
        if (method.pay(amount)) {
            paymentMethodName = method.getName();
            paymentFee = fee;
            amountPaid = amount;
            status = OrderStatus.PAID;
            return true;
        }
        return false;
    }

    public void ship() {
        requireMoveTo(OrderStatus.SHIPPED);
        status = OrderStatus.SHIPPED;
    }

    public void deliver() {
        requireMoveTo(OrderStatus.DELIVERED);
        status = OrderStatus.DELIVERED;
    }

    public double cancel() {
        requireMoveTo(OrderStatus.CANCELLED);
        double refund = (status == OrderStatus.PAID) ? calculateTotal() : 0.00;
        status = OrderStatus.CANCELLED;
        return refund;
    }
}
