public class Pastry extends BakeryItem{
    private String type;

    public Pastry(String itemId, String name, String description, double salesPrice, double cost, int quantityAvailable) {
        super(itemId, name, description, salesPrice, cost, quantityAvailable);
        this.type = "";
    }

    public Pastry(String itemId, String name, String description, double salesPrice, double cost, int quantityAvailable, String type) {
        super(itemId, name, description, salesPrice, cost, quantityAvailable);
        this.type = type;
    }
    
    public String getType() {
        return type;
    }

}