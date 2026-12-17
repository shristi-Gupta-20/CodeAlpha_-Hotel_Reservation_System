/** Simulated payment. No real gateway is used. */
public class Payment {
    public enum Method { CARD, UPI, CASH }

    private final Method method;
    private final double amount;
    private String status = "PENDING";
    private final String transactionId;

    public Payment(Method method, double amount) {
        this.method = method;
        this.amount = amount;
        this.transactionId = "TXN" + System.currentTimeMillis();
    }

    /** Simulates processing. detail = card number (16 digits) / UPI id / ignored for cash. */
    public boolean process(String detail) {
        boolean ok = false;
        switch (method) {
            case CARD: ok = detail != null && detail.matches("\\d{16}"); break;
            case UPI:  ok = detail != null && detail.matches("[\\w.\\-]+@[\\w]+"); break;
            case CASH: ok = true; break;
        }
        status = ok ? "PAID" : "FAILED";
        return ok;
    }

    public Method getMethod()        { return method; }
    public double getAmount()        { return amount; }
    public String getStatus()        { return status; }
    public String getTransactionId() { return transactionId; }
}
