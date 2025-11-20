
public class OrderStatus {
    private String orderId;
    private String status;
    private String lastUpdated;
    
    public OrderStatus(String orderId) {
        this.orderId = orderId;
        this.status = "Pending";
        this.lastUpdated = java.time.LocalDateTime.now().toString();
    }
    
    public void updateStatus(String newStatus) {
        this.status = newStatus;
        this.lastUpdated = java.time.LocalDateTime.now().toString();
        System.out.println("Order " + orderId + " status updated to: " + newStatus);
    }
    
    public void displayStatus() {
        System.out.println("\n=== Order Status ===");
        System.out.println("Order ID: " + orderId);
        System.out.println("Status: " + status);
        System.out.println("Last Updated: " + lastUpdated);
        System.out.println("====================\n");
    }
    
    public String getStatus() {
        return status;
    }
    
    public String getOrderId() {
        return orderId;
    }
}
