package Entity;

// Class thanh toán
public class Payment {
    private int paymentID;
    private double amount;
    private String status; // Trạng thái thanh toán gồm "Pending" và "Complete"

    public Payment(int paymentID, double amount) {
        this.paymentID = paymentID;
        this.amount = amount;
        this.status = "Pending"; // Mặc định là chưa thanh toán
    }

    // Thanh toán đơn hàng -> "Completed"
    public void processPayment() {
        this.status = "Completed";
    }

    public int getPaymentID() {
        return paymentID;
    }
    public double getAmount() {
        return amount;
    }
    public String getStatus() {
        return status;
    }
}