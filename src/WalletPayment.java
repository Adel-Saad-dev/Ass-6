public class WalletPayment implements PaymentMethod {
    private final String phoneNumber;
    private double balance;

    public WalletPayment(String phoneNumber, double balance) {
        if (phoneNumber == null || phoneNumber.length() != 11 || !phoneNumber.startsWith("01")
                || !allDigits(phoneNumber)) {
            throw new IllegalArgumentException("Phone number must be exactly 11 digits and start with 01.");
        }
        if (!(balance >= 0)) {
            throw new IllegalArgumentException("Balance must be 0 or more.");
        }
        this.phoneNumber = phoneNumber;
        this.balance = balance;
    }

    private static boolean allDigits(String s) {
        for (int i = 0; i < s.length(); i++) {
            char c = s.charAt(i);
            if (c < '0' || c > '9') {
                return false;
            }
        }
        return true;
    }

    @Override
    public String getName() {
        return "Wallet " + phoneNumber;
    }

    @Override
    public double calculateFee(double orderTotal) {
        return 0.00;
    }

    @Override
    public boolean pay(double amount) {
        if (balance >= amount) {
            balance -= amount;
            return true;
        }
        return false;
    }
}
