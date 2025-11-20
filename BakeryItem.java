import java.util.ArrayList;
import java.util.List;

public class BakeryItem {
    protected String itemId;
    protected String name;
    protected String description;
    protected double salesPrice;
    protected double cost;
    protected int quantityAvailable;

    protected static List<BakeryItem> inventory = new ArrayList<>();

    public BakeryItem() {
        description = null;
        itemId = null;
        salesPrice = 0.00;
        quantityAvailable = 0;
    }

    public BakeryItem(String id, String n, String d, double p, double c, int q) {
        itemId = id;
        name = n;
        description = d;
        salesPrice = p;
        cost = c;
        quantityAvailable = q;
    }

    public double getCost() {
        return cost;
    }

    public double calculateCost() {
        return cost * quantityAvailable;
    }

    public double getSalesPrice() {
        return salesPrice;
    }

    public void displayDetails() {
        System.out.println("Item ID : " + itemId);
        System.out.println("Name: " + name);
        System.out.println("Description : " + description);
        System.out.println("Sales Price: RM" + salesPrice);
        System.out.println("Cost : RM" + cost);
        System.out.println("Stocks Available : " + quantityAvailable);
    }

    public void updateQuantity(int newQuantity) {
        quantityAvailable = newQuantity;
    }
    
    public String getName() {
        return name;
    }
    
    public String getItemId() {
        return itemId;
    }
}
