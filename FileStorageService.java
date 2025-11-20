
import java.io.*;
import java.util.*;

public class FileStorageService {
    private static final String DATA_DIR = "bakery_data/";
    
    public FileStorageService() {
        // Create data directory if it doesn't exist
        File dir = new File(DATA_DIR);
        if (!dir.exists()) {
            boolean created = dir.mkdirs();
            if (created) {
                System.out.println("Created data directory: " + DATA_DIR);
            } else {
                System.out.println("Warning: Could not create data directory!");
            }
        } else {
            System.out.println("Data directory already exists: " + DATA_DIR);
        }
    }
    
    // Verify if data files exist
    public void verifyDataFiles() {
        System.out.println("\n=== Verifying Data Files ===");
        File customersFile = new File(DATA_DIR + "customers.txt");
        File inventoryFile = new File(DATA_DIR + "inventory.txt");
        File ordersFile = new File(DATA_DIR + "orders.txt");
        
        System.out.println("Customers file exists: " + customersFile.exists() + " (" + customersFile.getAbsolutePath() + ")");
        System.out.println("Inventory file exists: " + inventoryFile.exists() + " (" + inventoryFile.getAbsolutePath() + ")");
        System.out.println("Orders file exists: " + ordersFile.exists() + " (" + ordersFile.getAbsolutePath() + ")");
        System.out.println("============================\n");
    }
    
    // Save customers to file
    public void saveCustomers(List<Customer> customers) {
        String filePath = DATA_DIR + "customers.txt";
        try (PrintWriter writer = new PrintWriter(new FileWriter(filePath))) {
            for (Customer customer : customers) {
                writer.println(customer.getCustomerId() + "|" + 
                             customer.getName() + "|" + 
                             customer.getPhoneNumber());
            }
            System.out.println("Customers saved successfully to: " + filePath);
        } catch (IOException e) {
            System.out.println("Error saving customers: " + e.getMessage());
            e.printStackTrace();
        }
    }
    
    // Load customers from file
    public List<Customer> loadCustomers() {
        List<Customer> customers = new ArrayList<>();
        File file = new File(DATA_DIR + "customers.txt");
        
        if (!file.exists()) {
            return customers;
        }
        
        try (BufferedReader reader = new BufferedReader(new FileReader(file))) {
            String line;
            while ((line = reader.readLine()) != null) {
                String[] parts = line.split("\\|");
                if (parts.length == 3) {
                    customers.add(new Customer(parts[0], parts[1], parts[2]));
                }
            }
            System.out.println("Customers loaded: " + customers.size());
        } catch (IOException e) {
            System.out.println("Error loading customers: " + e.getMessage());
        }
        
        return customers;
    }
    
    // Save inventory to file
    public void saveInventory(List<BakeryItem> inventory) {
        String filePath = DATA_DIR + "inventory.txt";
        try (PrintWriter writer = new PrintWriter(new FileWriter(filePath))) {
            for (BakeryItem item : inventory) {
                String itemType = "";
                String extraData = "";
                
                if (item instanceof Bread) {
                    itemType = "BREAD";
                    Bread bread = (Bread) item;
                    extraData = String.valueOf(bread.isGlutenFree());
                } else if (item instanceof Cake) {
                    itemType = "CAKE";
                    Cake cake = (Cake) item;
                    extraData = cake.getFlavour() + "," + cake.getSizeInPounds();
                } else if (item instanceof Pastry) {
                    itemType = "PASTRY";
                    Pastry pastry = (Pastry) item;
                    extraData = pastry.getType();
                }
                
                writer.println(itemType + "|" + 
                             item.getItemId() + "|" + 
                             item.getName() + "|" + 
                             item.description + "|" + 
                             item.getSalesPrice() + "|" + 
                             item.getCost() + "|" + 
                             item.quantityAvailable + "|" + 
                             extraData);
            }
            System.out.println("Inventory saved successfully to: " + filePath);
        } catch (IOException e) {
            System.out.println("Error saving inventory: " + e.getMessage());
            e.printStackTrace();
        }
    }
    
    // Load inventory from file
    public List<BakeryItem> loadInventory() {
        List<BakeryItem> inventory = new ArrayList<>();
        File file = new File(DATA_DIR + "inventory.txt");
        
        if (!file.exists()) {
            return inventory;
        }
        
        try (BufferedReader reader = new BufferedReader(new FileReader(file))) {
            String line;
            while ((line = reader.readLine()) != null) {
                String[] parts = line.split("\\|");
                if (parts.length >= 7) {
                    String itemType = parts[0];
                    String itemId = parts[1];
                    String name = parts[2];
                    String description = parts[3];
                    double salesPrice = Double.parseDouble(parts[4]);
                    double cost = Double.parseDouble(parts[5]);
                    int quantity = Integer.parseInt(parts[6]);
                    String extraData = parts.length > 7 ? parts[7] : "";
                    
                    BakeryItem item = null;
                    
                    switch (itemType) {
                        case "BREAD":
                            boolean isGlutenFree = Boolean.parseBoolean(extraData);
                            item = new Bread(itemId, name, description, salesPrice, cost, quantity, isGlutenFree);
                            break;
                        case "CAKE":
                            String[] cakeData = extraData.split(",");
                            if (cakeData.length == 2) {
                                String flavour = cakeData[0];
                                double size = Double.parseDouble(cakeData[1]);
                                item = new Cake(itemId, name, description, salesPrice, cost, quantity, flavour, size);
                            }
                            break;
                        case "PASTRY":
                            item = new Pastry(itemId, name, description, salesPrice, cost, quantity, extraData);
                            break;
                    }
                    
                    if (item != null) {
                        inventory.add(item);
                    }
                }
            }
            System.out.println("Inventory loaded: " + inventory.size() + " items");
        } catch (IOException e) {
            System.out.println("Error loading inventory: " + e.getMessage());
        }
        
        return inventory;
    }
    
    // Save orders to file
    public void saveOrders(List<Order> orders) {
        String filePath = DATA_DIR + "orders.txt";
        try (PrintWriter writer = new PrintWriter(new FileWriter(filePath))) {
            for (Order order : orders) {
                writer.println("ORDER|" + order.getOrderId() + "|" + 
                             order.getCustomerId() + "|" + 
                             order.getOrderDate() + "|" + 
                             order.getStatus() + "|" + 
                             order.isPaid() + "|" + 
                             order.getOrderStatus().getStatus());
                
                // Save order items
                for (OrderItem item : order.getItems()) {
                    writer.println("ITEM|" + 
                                 item.getItemName() + "|" + 
                                 item.getQuantity());
                }
            }
            System.out.println("Orders saved successfully to: " + filePath);
        } catch (IOException e) {
            System.out.println("Error saving orders: " + e.getMessage());
            e.printStackTrace();
        }
    }
    
    // Load orders from file
    public List<Order> loadOrders(List<BakeryItem> inventory) {
        List<Order> orders = new ArrayList<>();
        File file = new File(DATA_DIR + "orders.txt");
        
        if (!file.exists()) {
            return orders;
        }
        
        try (BufferedReader reader = new BufferedReader(new FileReader(file))) {
            String line;
            Order currentOrder = null;
            List<OrderItem> currentItems = new ArrayList<>();
            
            while ((line = reader.readLine()) != null) {
                String[] parts = line.split("\\|");
                
                if (parts[0].equals("ORDER")) {
                    // Save previous order if exists
                    if (currentOrder != null) {
                        orders.add(currentOrder);
                    }
                    
                    // Create new order
                    String orderId = parts[1];
                    String customerId = parts[2];
                    String orderDate = parts[3];
                    String status = parts[4];
                    boolean isPaid = Boolean.parseBoolean(parts[5]);
                    String orderStatus = parts.length > 6 ? parts[6] : "Pending";
                    
                    currentItems = new ArrayList<>();
                    currentOrder = new Order(orderId, customerId, currentItems, orderDate);
                    currentOrder.updateOrderStatus(status);
                    if (isPaid) {
                        currentOrder.processPayment("Loaded");
                    }
                    currentOrder.getOrderStatus().updateStatus(orderStatus);
                    
                } else if (parts[0].equals("ITEM") && currentOrder != null) {
                    // Add item to current order
                    String itemName = parts[1];
                    int quantity = Integer.parseInt(parts[2]);
                    
                    // Find the item in inventory
                    for (BakeryItem item : inventory) {
                        if (item.getName().equals(itemName)) {
                            OrderItem orderItem = new OrderItem(item, quantity);
                            currentItems.add(orderItem);
                            break;
                        }
                    }
                }
            }
            
            // Add the last order
            if (currentOrder != null) {
                orders.add(currentOrder);
            }
            
            System.out.println("Orders loaded: " + orders.size());
        } catch (IOException e) {
            System.out.println("Error loading orders: " + e.getMessage());
        }
        
        return orders;
    }
}
