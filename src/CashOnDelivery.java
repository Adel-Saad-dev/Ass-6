public class CashOnDelivery implements PaymentMethod {
    private static final double FEE = 25.00;
    private static final double MAX_CASH = 5000.00;

    public CashOnDelivery() {
    }

    @Override
    public String getName() {
        return "Cash on Delivery";
    }

    @Override
    public double calculateFee(double orderTotal) {
        return FEE;
    }

    @Override
    public boolean pay(double amount) {
        return amount <= MAX_CASH;
    }
}
