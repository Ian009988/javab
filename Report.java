
import java.util.*;

public abstract class Report{
    protected String reportId;
    protected String reportType;
    protected BakeryManager manager;

    public Report(String rid, String rt, BakeryManager mgr){
        reportId = rid;
        reportType = rt;
        manager = mgr;
    }
    
    // Abstract method to be implemented by subclasses
    public abstract void generate();

    public void generateSalesReport() {
        System.out.println("\n=== Sales Report ===");
        System.out.println("Report ID: " + reportId);
        
        if(manager.orders.isEmpty()){
            System.out.println("No sales recorded yet.");
            return;
        }
        
        double totalSales = 0.0;
        for(Order order : manager.orders){
            for(OrderItem orderItem : order.getItems()){
                totalSales += orderItem.getSubtotal();
            }
        }
        
        System.out.println("Total Number of Orders: " + manager.orders.size());
        System.out.println("Total Sales: RM" + String.format("%.2f", totalSales));
        System.out.println("====================\n");
    }

    public void generateInventoryReport() {
        System.out.println("\n=== Inventory Report ===");
        System.out.println("Report ID: " + reportId);
        
        if(manager.inventory.isEmpty()){
            System.out.println("No inventory available.");
            return;
        }
        
        System.out.println("\nProduct ID | Product Name        | Quantity Available");
        System.out.println("--------------------------------------------------------");
        for(BakeryItem item : manager.inventory){
            System.out.printf("%-10s | %-19s | %d%n", 
                item.itemId, 
                item.name, 
                item.quantityAvailable);
        }
        System.out.println("========================\n");
    }

    public void generateCustomerOrdersReport() {
        System.out.println("\n=== Customer Orders Report ===");
        System.out.println("Report ID: " + reportId);
        
        if(manager.orders.isEmpty()){
            System.out.println("No customer orders found.");
            return;
        }
        
        for(Order order : manager.orders){
            String customerId = order.getCustomerId();
            String customerName = "Unknown";
            
            // Find customer name
            for(Customer customer : manager.customers){
                if(customer.getCustomerId().equals(customerId)){
                    customerName = customer.getName();
                    break;
                }
            }
            
            System.out.println("\nCustomer ID: " + customerId);
            System.out.println("Customer Name: " + customerName);
            System.out.println("Order Date: " + order.getOrderDate());
            System.out.println("Products Purchased:");
            
            for(OrderItem orderItem : order.getItems()){
                System.out.println("  - " + orderItem.getItemName() + 
                    " (Quantity: " + orderItem.getQuantity() + ")");
            }
            System.out.println("-----------------------------------");
        }
        System.out.println("===============================\n");
    }
    
    public void findOrderById(String orderId) {
        System.out.println("\n=== Search Order by ID ===");
        System.out.println("Searching for Order ID: " + orderId);
        
        Order order = manager.findOrder(orderId);
        
        if(order == null){
            System.out.println("Order not found!");
            return;
        }
        
        String customerName = "Unknown";
        for(Customer customer : manager.customers){
            if(customer.getCustomerId().equals(order.getCustomerId())){
                customerName = customer.getName();
                break;
            }
        }
        
        System.out.println("\n--- Order Details ---");
        System.out.println("Customer Name: " + customerName);
        order.displayOrder();
        System.out.println("Total Amount: RM" + String.format("%.2f", order.calculateSales()));
        System.out.println("==========================\n");
    }
}
