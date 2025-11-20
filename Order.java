import java.util.*;

public class Order{
    private String orderId;
    private String orderDate;
    private String customerId;
    private List<OrderItem> items;
    private String status;
    private boolean isPaid;
    private OrderStatus orderStatus;

    public Order(String oid, String cid, List<OrderItem> items, String od){
        orderId = oid;
        orderDate = od;
        customerId = cid;
        this.items = items;
        this.status = "Pending";
        this.isPaid = false;
        this.orderStatus = new OrderStatus(oid);
    }

    public void displayOrder(){
        System.out.println("Order ID : " +orderId);
        System.out.println("Customer ID : " +customerId);
        System.out.println("Order Date : " +orderDate);
        System.out.println("Status: " + status);
        System.out.println("Payment Status: " + (isPaid ? "Paid" : "Unpaid"));
        System.out.println("Items : ");
        for(OrderItem orderItem : items){
            orderItem.displayOrderItem();
        }
    }

    public void generateInvoice(){
        System.out.println("================================"); 
        System.out.println("======= TA BAKERY RECEIPT ======");
        System.out.println("================================"); 
        System.out.println("Order ID: " + orderId);
        System.out.println("Customer ID: " + customerId);
        System.out.println("Order Date: " + orderDate);
        System.out.println("Order Status: " + orderStatus.getStatus());
        System.out.println("-----------------------------");
        System.out.println("Items:");
        
        double totalSales = 0.0;
        double totalCost = 0.0;
        
        for(OrderItem item : items){
            System.out.printf("  %-20s x%-3d  RM%-6.2f  RM%-6.2f%n", 
                item.getItemName(), 
                item.getQuantity(), 
                item.getItemPrice(),
                item.getSubtotal());
            totalSales += item.getSubtotal();
            totalCost += item.getItemCost() * item.getQuantity();
        }
        
        System.out.println("-----------------------------");
        System.out.printf("Total Amount: RM%.2f%n", totalSales);
        System.out.println("Payment Status: " + (isPaid ? "PAID" : "UNPAID"));
        System.out.println("=============================\n");
    }

    public void addOrderItem(BakeryItem item, int quantity){
        if(item == null){
            System.out.println("Invalid item!");
            return;
        }
        if(quantity <= 0){
            System.out.println("Quantity must be positive");
            return;
        }
        if(item.quantityAvailable < quantity){
            System.out.println("Insufficient stock for " + item.name);
            return;
        }
        
        OrderItem newItem = new OrderItem(item, quantity);
        items.add(newItem);
        item.updateQuantity(item.quantityAvailable - quantity);
        System.out.println("Added " + quantity + " x " + item.name + " to order.");
    }

    public void removeOrderItem(String itemName){
        Iterator<OrderItem> iterator = items.iterator();
        boolean found = false;
        
        while(iterator.hasNext()){
            OrderItem orderItem = iterator.next();
            if(orderItem.getItemName().equalsIgnoreCase(itemName)){
                iterator.remove();
                found = true;
                System.out.println("Removed " + itemName + " from order.");
                break;
            }
        }
        
        if(!found){
            System.out.println("Item " + itemName + " not found in order.");
        }
    }

    public void updateOrderStatus(String newStatus){
        this.status = newStatus;
        System.out.println("Order status updated to : " + newStatus);
    }

    public boolean processPayment(String paymentMethod){
        if(isPaid){
            System.out.println("Order has already been paid!");
            return false;
        }
        
        double totalAmount = calculateSales();
        System.out.println("\n================================"); 
        System.out.println("====== Processing Payment ======");
        System.out.println("================================"); 
        System.out.println("Payment Method: " + paymentMethod);
        System.out.println("Total Amount: RM" + String.format("%.2f", totalAmount));
        System.out.println("Payment successful!");
        System.out.println("================================"); 
        
        this.isPaid = true;
        updateOrderStatus("Paid");
        orderStatus.updateStatus("Pending");
        return true;
    }

    public double calculateSales(){
        double totalSales = 0.0;
        for(OrderItem item : items){
            totalSales += item.getSubtotal();
        }
        return totalSales;
    }

    public double calculateCost(){
        double totalCost = 0.0;
        for(OrderItem item : items){
            totalCost += item.getItemCost() * item.getQuantity();
        }
        return totalCost;
    }

    public void sendReport(Report report){
        System.out.println("\nSending order data to report system...");
        System.out.println("Order ID: " + orderId);
        System.out.println("Sales Amount: RM" + String.format("%.2f", calculateSales()));
        System.out.println("Cost Amount: RM" + String.format("%.2f", calculateCost()));
        System.out.println("Profit: RM" + String.format("%.2f", (calculateSales() - calculateCost())));
        System.out.println("Report updated successfully.\n");
    }
    
    public String getCustomerId(){
        return customerId;
    }
    
    public List<OrderItem> getItems(){
        return items;
    }
    
    public String getOrderDate(){
        return orderDate;
    }
    
    public String getOrderId(){
        return orderId;
    }
    
    public String getStatus(){
        return status;
    }
    
    public boolean isPaid(){
        return isPaid;
    }
    
    public OrderStatus getOrderStatus(){
        return orderStatus;
    }
}