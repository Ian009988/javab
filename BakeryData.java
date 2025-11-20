import java.util.*;

public class BakeryData {
    private FileStorageService fileService;
    private List<BakeryItem> inventory;
    private List<Customer> customers;
    private List<Order> orders;
    
    public BakeryData() {
        this.fileService = new FileStorageService();
        this.inventory = new ArrayList<>();
        this.customers = new ArrayList<>();
        this.orders = new ArrayList<>();
    }
    
    public void loadAllData() {
        System.out.println("\n=== Loading Bakery Data ===");
        this.customers = fileService.loadCustomers();
        this.inventory = fileService.loadInventory();
        this.orders = fileService.loadOrders(inventory);
        System.out.println("Data loaded successfully!\n");
    }
    
    public void saveAllData() {
        System.out.println("\n=== Saving Bakery Data ===");
        System.out.println("Saving " + customers.size() + " customers...");
        fileService.saveCustomers(customers);
        System.out.println("Saving " + inventory.size() + " inventory items...");
        fileService.saveInventory(inventory);
        System.out.println("Saving " + orders.size() + " orders...");
        fileService.saveOrders(orders);
        System.out.println("All data saved successfully!\n");
    }
    
    public List<BakeryItem> getInventory() {
        return inventory;
    }
    
    public List<Customer> getCustomers() {
        return customers;
    }
    
    public FileStorageService getFileService() {
        return fileService;
    }
    
    public List<Order> getOrders() {
        return orders;
    }

    public void setInventory(List<BakeryItem> inventory) {
        this.inventory = inventory;
    }
    
    public void setCustomers(List<Customer> customers) {
        this.customers = customers;
    }
    
    public void setOrders(List<Order> orders) {
        this.orders = orders;
    }
}
