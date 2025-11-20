import java.util.*;

public class BakeryManager {
    List<BakeryItem> inventory;
    List<Order> orders;
    List<Customer> customers;
    private int orderCounter = 1;
    private int customerCounter = 1;
    private BakeryData bakeryData;

    public BakeryManager() {
        bakeryData = new BakeryData();
        bakeryData.getFileService().verifyDataFiles();
        bakeryData.loadAllData();
        
        inventory = bakeryData.getInventory();
        orders = bakeryData.getOrders();
        customers = bakeryData.getCustomers();
        
        // Update counters based on loaded data
        if (!customers.isEmpty()) {
            String lastCustomerId = customers.get(customers.size() - 1).getCustomerId();
            customerCounter = Integer.parseInt(lastCustomerId) + 1;
        }
        if (!orders.isEmpty()) {
            String lastOrderId = orders.get(orders.size() - 1).getOrderId();
            orderCounter = Integer.parseInt(lastOrderId) + 1;
        }
    }
    
    public void saveData() {
        bakeryData.setInventory(inventory);
        bakeryData.setCustomers(customers);
        bakeryData.setOrders(orders);
        bakeryData.saveAllData();
    }

    public void viewAllItems() {
        System.out.println("=== Bakery Menu ===");
        if(inventory.isEmpty()){
            System.out.println("No products available yet.");
            return;
        }
        for (BakeryItem item : inventory) {
            item.displayDetails();
            System.out.println("-------------------");
        }
    }

    public BakeryItem findBakeryItem(String itemId) {
        for (BakeryItem item : inventory) {
            if (item.itemId.equals(itemId)) {
                return item;
            }
        }
        return null;
    }

    public void viewOrderHistory(){
        if(orders.isEmpty()){
            System.out.println("No order have been placed yet");
            return;
        }

        System.out.println("==== Order History ====");
        for(Order order : orders){
            order.displayOrder();

            for(Customer customer : customers){
                if(customer.getCustomerId().equals(order.getCustomerId())){
                    System.out.println("Customer Name : " + customer.getName());
                    break;
                }
            }
            System.out.println("--------------------");
        }
    }

    public Customer findCustomer(String customerId){
        for(Customer customer : customers){
            if(customer.getCustomerId().equals(customerId)){
                return customer;
            }
        }
        return null;
    }

    public Order findOrder(String orderId){
        for(Order order : orders){
            if(order.getOrderId().equals(orderId)){
                return order;
            }
        }
        return null;
    }

    public void registerCustomer(Scanner scanner){
        String cid = String.format("%03d", customerCounter++);
        
        System.out.print("Enter Customer Name: ");
        String name = scanner.nextLine();
        System.out.print("Enter Phone Number : +60");
        String phone = scanner.nextLine();
        
        Customer newCustomer = new Customer(cid, name, phone);
        customers.add(newCustomer);
        System.out.println("Customer registered successfully! Your Customer ID is: " + cid);
        saveData();
    }

    public void placeOrder(Scanner scanner){
        System.out.print("Enter Customer ID: ");
        String customerId = scanner.nextLine();
        
        Customer customer = findCustomer(customerId);
        if(customer == null){
            System.out.println("Customer not found! Please register first.");
            return;
        }
        
        if(inventory.isEmpty()){
            System.out.println("No products available in the menu yet. Cannot place order.");
            return;
        }
        
        // Auto-generate order ID
        String orderId = String.format("%03d", orderCounter++);
        
        java.time.LocalDate currentDate = java.time.LocalDate.now();
        String orderDate = currentDate.toString();
        
        List<OrderItem> orderItems = new ArrayList<>();
        Order newOrder = new Order(orderId, customerId, orderItems, orderDate);
        
        boolean addingItems = true;
        while(addingItems){
            System.out.println("\n--- Add Items to Order ---");
            viewAllItems();
            System.out.print("Enter Item ID (or 'done' to finish): ");
            String itemId = scanner.nextLine();
            
            if(itemId.equalsIgnoreCase("done")){
                if(orderItems.isEmpty()){
                    System.out.println("Order must have at least one item!");
                    continue;
                }
                addingItems = false;
                continue;
            }
            
            BakeryItem item = findBakeryItem(itemId);
            if(item == null){
                System.out.println("Item not found!");
                continue;
            }
            
            System.out.print("Enter Quantity: ");
            try{
                int quantity = Integer.parseInt(scanner.nextLine());
                newOrder.addOrderItem(item, quantity);
            } catch(NumberFormatException e){
                System.out.println("Invalid quantity!");
            }
        }

        System.out.println("\n================================");
        System.out.println("========= Order Summary ========");
        System.out.println("================================");
        newOrder.displayOrder();
        System.out.println("Total: RM" + String.format("%.2f", newOrder.calculateSales()));
        
        System.out.print("\nProceed to payment? (yes/no): ");
        String proceed = scanner.nextLine();
        
        if(proceed.equalsIgnoreCase("yes")){
            System.out.print("Enter Payment Method (Cash/Card/Online): ");
            String paymentMethod = scanner.nextLine();
            
            if(newOrder.processPayment(paymentMethod)){
                orders.add(newOrder);
                newOrder.generateInvoice();
                
                SalesReport report = new SalesReport("SRPT" + orderId, this);
                newOrder.sendReport(report);
                
                saveData();
                System.out.println("Order placed successfully!");
            }
        } else {
            System.out.println("Order cancelled.");
        }
    }

    public void addProduct(Scanner scanner){
        System.out.println("\n================================");
        System.out.println("======== Add New Product =======");
        System.out.println("================================");
        System.out.println("Select Product Type:");
        System.out.println("1. Bread");
        System.out.println("2. Cake");
        System.out.println("3. Pastry");
        System.out.print("Option: ");
        
        String type = scanner.nextLine();
        
        System.out.print("Enter Item ID: ");
        String itemId = scanner.nextLine();
        
        if(findBakeryItem(itemId) != null){
            System.out.println("Item ID already exists!");
            return;
        }
        
        System.out.print("Enter Product Name: ");
        String name = scanner.nextLine();
        
        System.out.print("Enter Description: ");
        String description = scanner.nextLine();
        
        double salesPrice = 0;
        double cost = 0;
        int quantity = 0;
        
        try {
            System.out.print("Enter Sales Price (RM): ");
            String priceInput = scanner.nextLine().trim();
            if(priceInput.isEmpty()){
                System.out.println("Error: Price cannot be empty! Please enter a valid number.");
                return;
            }
            salesPrice = Double.parseDouble(priceInput);
            if(salesPrice < 0){
                System.out.println("Error: Price cannot be negative! Please enter a positive number.");
                return;
            }
            
            System.out.print("Enter Cost (RM): ");
            String costInput = scanner.nextLine().trim();
            if(costInput.isEmpty()){
                System.out.println("Error: Cost cannot be empty! Please enter a valid number.");
                return;
            }
            cost = Double.parseDouble(costInput);
            if(cost < 0){
                System.out.println("Error: Cost cannot be negative! Please enter a positive number.");
                return;
            }
            
            System.out.print("Enter Quantity Available: ");
            String quantityInput = scanner.nextLine().trim();
            if(quantityInput.isEmpty()){
                System.out.println("Error: Quantity cannot be empty! Please enter a valid number.");
                return;
            }
            quantity = Integer.parseInt(quantityInput);
            if(quantity < 0){
                System.out.println("Error: Quantity cannot be negative! Please enter a positive number.");
                return;
            }
        } catch(NumberFormatException e){
            System.out.println("Error: Invalid input! Please enter valid numbers.");
            return;
        }
        
        BakeryItem newItem = null;
        
        switch(type){
            case "1":
                System.out.print("Is Gluten Free? (true/false) : ");
                boolean isGlutenFree = Boolean.parseBoolean(scanner.nextLine());
                newItem = new Bread(itemId, name, description, salesPrice, cost, quantity, isGlutenFree);
                break;
            case "2":
                System.out.print("Enter Flavour : ");
                String flavour = scanner.nextLine();
                System.out.print("Enter Size in kg : ");
                double sizeInPounds = Double.parseDouble(scanner.nextLine());
                newItem = new Cake(itemId, name, description, salesPrice, cost, quantity, flavour, sizeInPounds);
                break;
            case "3":
                System.out.print("Enter Type : ");
                String pastryType = scanner.nextLine();
                newItem = new Pastry(itemId, name, description, salesPrice, cost, quantity, pastryType);
                break;
            default:
                System.out.println("Invalid product type!");
                return;
        }
        
        inventory.add(newItem);
        System.out.println("Product added successfully!");
        saveData();
    }
    
    public void removeProduct(Scanner scanner){
        if(inventory.isEmpty()){
            System.out.println("No products listed yet.");
            return;
        }
        
        System.out.print("Enter Item ID to remove: ");
        String itemId = scanner.nextLine().trim();
        
        if(itemId.isEmpty()){
            System.out.println("Error: Item ID cannot be empty!");
            return;
        }
        
        BakeryItem item = findBakeryItem(itemId);
        if(item == null){
            System.out.println("Item not found! Please check the Item ID and try again.");
            return;
        }
        
        inventory.remove(item);
        System.out.println("Product removed successfully!");
        saveData();
    }
    
    public void updateProduct(Scanner scanner){
        if(inventory.isEmpty()){
            System.out.println("No products listed yet.");
            return;
        }
        
        System.out.print("Enter Item ID to update: ");
        String itemId = scanner.nextLine().trim();
        
        if(itemId.isEmpty()){
            System.out.println("Error: Item ID cannot be empty!");
            return;
        }
        
        BakeryItem item = findBakeryItem(itemId);
        if(item == null){
            System.out.println("Item not found! Please check the Item ID and try again.");
            return;
        }

        System.out.println("\n================================");
        System.out.println("======== Update Product ========");
        System.out.println("================================");
        System.out.println("1. Update Sales Price");
        System.out.println("2. Update Cost");
        System.out.println("3. Update Quantity");
        System.out.println("4. Back");
        System.out.print("Option: ");
        
        String choice = scanner.nextLine();
        
        switch(choice){
            case "1":
                try {
                    System.out.print("Enter New Sales Price (RM): ");
                    double newPrice = Double.parseDouble(scanner.nextLine());
                    if(newPrice < 0){
                        System.out.println("Error: Price cannot be negative!");
                        break;
                    }
                    item.salesPrice = newPrice;
                    System.out.println("Sales price updated successfully!");
                } catch(NumberFormatException e){
                    System.out.println("Error: Invalid input!");
                }
                break;
            case "2":
                try {
                    System.out.print("Enter New Cost (RM): ");
                    double newCost = Double.parseDouble(scanner.nextLine());
                    if(newCost < 0){
                        System.out.println("Error: Cost cannot be negative!");
                        break;
                    }
                    item.cost = newCost;
                    System.out.println("Cost updated successfully!");
                } catch(NumberFormatException e){
                    System.out.println("Error: Invalid input!");
                }
                break;
            case "3":
                try {
                    System.out.print("Enter New Quantity: ");
                    int newQuantity = Integer.parseInt(scanner.nextLine());
                    if(newQuantity < 0){
                        System.out.println("Error: Quantity cannot be negative!");
                        break;
                    }
                    item.updateQuantity(newQuantity);
                    System.out.println("Quantity updated successfully!");
                } catch(NumberFormatException e){
                    System.out.println("Error: Invalid input!");
                }
                break;
            case "4":
                return;
            default:
                System.out.println("Invalid choice.");
        }
    }
    
    public void manageInventory(Scanner scanner){
        System.out.println("\n================================");
        System.out.println("==== Inventory Management =====");
        System.out.println("================================");
        System.out.println("1. Add New Product");
        System.out.println("2. Remove Product");
        System.out.println("3. Update Product");
        System.out.println("4. View All Products");
        System.out.println("5. Back to Main Menu");
        System.out.print("Option: ");
        
        String choice = scanner.nextLine();
        switch(choice){
            case "1":
                addProduct(scanner);
                break;
            case "2":
                removeProduct(scanner);
                break;
            case "3":
                updateProduct(scanner);
                break;
            case "4":
                viewAllItems();
                break;
            case "5":
                return;
            default:
                System.out.println("Invalid choice.");
        }
    }

    public void manageCustomers(Scanner scanner){
        System.out.println("\n--- Customer Management ---");
        System.out.println("1. Register New Customer");
        System.out.println("2. View All Customers");
        System.out.println("3. Back to Main Menu");
        System.out.print("Option: ");
        
        String choice = scanner.nextLine();
        switch(choice){
            case "1":
                registerCustomer(scanner);
                break;
            case "2":
                if(customers.isEmpty()){
                    System.out.println("No customers registered yet.");
                } else {
                    System.out.println("\n=== Customer List ===");
                    for(Customer customer : customers){
                        customer.displayCustomerInfo();
                        System.out.println("-------------------");
                    }
                }
                break;
            case "3":
                return;
            default:
                System.out.println("Invalid choice.");
        }
    }

    public void manageOrderStatus(Scanner scanner){
        if(orders.isEmpty()){
            System.out.println("No orders available.");
            return;
        }
        
        System.out.println("\n=== Manage Order Status ===");
        System.out.println("All Orders:");
        for(Order order : orders){
            System.out.println("Order ID: " + order.getOrderId() + 
                             " | Customer ID: " + order.getCustomerId() +
                             " | Current Status: " + order.getOrderStatus().getStatus());
        }
        
        System.out.print("\nEnter Order ID to update status: ");
        String orderId = scanner.nextLine().trim();
        
        Order order = findOrder(orderId);
        if(order == null){
            System.out.println("Order not found!");
            return;
        }

        System.out.println("\n================================");
        System.out.println("===== Update Order Status ======");
        System.out.println("================================");
        System.out.println("1. Pending");
        System.out.println("2. In Progress");
        System.out.println("3. Complete");
        System.out.println("4. Cancel");
        System.out.print("Select new status: ");
        
        String choice = scanner.nextLine();
        String newStatus = "";
        
        switch(choice){
            case "1":
                newStatus = "Pending";
                break;
            case "2":
                newStatus = "In Progress";
                break;
            case "3":
                newStatus = "Complete";
                break;
            case "4":
                return;
            default:
                System.out.println("Invalid choice.");
                return;
        }
        
        order.getOrderStatus().updateStatus(newStatus);
        System.out.println("Order status updated successfully!");
    }
    
    public void checkCustomerOrder(Scanner scanner){
        if(orders.isEmpty()){
            System.out.println("No orders found.");
            return;
        }
        
        System.out.print("Enter your Order ID: ");
        String orderId = scanner.nextLine().trim();
        
        Order order = findOrder(orderId);
        if(order == null){
            System.out.println("Order not found! Please check your Order ID.");
            return;
        }
        
        // Display order status
        order.getOrderStatus().displayStatus();
        
        // Display invoice/receipt
        order.generateInvoice();
    }
    
    public void reportMenu(Scanner scanner){
        System.out.println("\n================================"); 
        System.out.println("========= Reports Menu =========");
        System.out.println("================================"); 
        System.out.println("1. Sales Report");
        System.out.println("2. Inventory Report");
        System.out.println("3. Customer Orders Report");
        System.out.println("4. View Order History");
        System.out.println("5. Find Order by ID");
        System.out.println("6. Back to Main Menu");
        System.out.println("================================");
        System.out.print("Option: ");
        
        String choice = scanner.nextLine();
        
        switch(choice){
            case "1":
                SalesReport salesReport = new SalesReport("SRPT001", this);
                salesReport.generate();
                break;
            case "2":
                InventoryReport inventoryReport = new InventoryReport("IRPT001", this);
                inventoryReport.generate();
                break;
            case "3":
                CustomerOrdersReport customerReport = new CustomerOrdersReport("CRPT001", this);
                customerReport.generate();
                break;
            case "4":
                viewOrderHistory();
                break;
            case "5":
                System.out.print("Enter Order ID: ");
                String orderId = scanner.nextLine();
                Report baseReport = new SalesReport("SRPT002", this);
                baseReport.findOrderById(orderId);
                break;
            case "6":
                return;
            default:
                System.out.println("Invalid choice.");
        }
    }

    public void displayAdminMenu() {
        System.out.println("\n================================");     
        System.out.println("=== Bakery Management System ===");
        System.out.println("================================");
        System.out.println("1. Inventory Management");
        System.out.println("2. Customer Management");
        System.out.println("3. Bakery Menu");
        System.out.println("4. Place Order");
        System.out.println("5. Reports");
        System.out.println("6. Manage Order Status");
        System.out.println("7. Logout");
        System.out.println("================================");
        System.out.print("Option: ");
    }
    
    public void displayCustomerMenu() {
        System.out.println("\n================================");     
        System.out.println("=== Bakery Management System ===");
        System.out.println("================================");
        System.out.println("1. View Menu");
        System.out.println("2. Place Order");
        System.out.println("3. Check My Order");
        System.out.println("4. Logout");
        System.out.println("================================");
        System.out.print("Option: ");
    }

    // === Main Method ===
    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        BakeryManager manager = new BakeryManager();

        boolean running = true;
        while (running) {
            System.out.println("\n================================");
            System.out.println("=== Bakery Management System ===");
            System.out.println("================================");
            System.out.println("1. Login as Admin");
            System.out.println("2. Login as Customer");
            System.out.println("3. Exit");
            System.out.println("================================");
            System.out.print("Option: ");
            
            String loginChoice = scanner.nextLine();
            
            switch(loginChoice){
                case "1":
                    // Admin login
                    System.out.print("Enter Admin Password: ");
                    String adminPassword = scanner.nextLine();
                    if(adminPassword.equals("123")){
                        System.out.println("Login successful! Welcome Admin.");
                        boolean adminSession = true;
                        while(adminSession){
                            manager.displayAdminMenu();
                            String choice = scanner.nextLine();
                            
                            switch (choice) {
                                case "1":
                                    manager.manageInventory(scanner);
                                    manager.saveData();
                                    break;
                                case "2":
                                    manager.manageCustomers(scanner);
                                    manager.saveData();
                                    break;
                                case "3":
                                    manager.viewAllItems();
                                    break;
                                case "4":
                                    manager.placeOrder(scanner);
                                    break;
                                case "5":
                                    manager.reportMenu(scanner);
                                    break;
                                case "6":
                                    manager.manageOrderStatus(scanner);
                                    break;
                                case "7":
                                    System.out.println("Logging out...");
                                    adminSession = false;
                                    break;
                                default:
                                    System.out.println("Invalid choice. Please try again.");
                            }
                        }
                    } else {
                        System.out.println("Incorrect password! Access denied.");
                    }
                    break;
                    
                case "2":
                    // Customer login
                    boolean customerSession = true;
                    while(customerSession){
                        manager.displayCustomerMenu();
                        String choice = scanner.nextLine();
                        
                        switch (choice) {
                            case "1":
                                manager.viewAllItems();
                                break;
                            case "2":
                                manager.placeOrder(scanner);
                                break;
                            case "3":
                                manager.checkCustomerOrder(scanner);
                                break;
                            case "4":
                                System.out.println("Logging out...");
                                customerSession = false;
                                break;
                            default:
                                System.out.println("Invalid choice. Please try again.");
                        }
                    }
                    break;
                    
                case "3":
                    System.out.println("Saving all data before exit...");
                    manager.saveData();
                    System.out.println("Thank you for using the Bakery Management System!");
                    running = false;
                    break;
                    
                default:
                    System.out.println("Invalid choice. Please try again.");
            }
        }

        scanner.close();
    }
}
