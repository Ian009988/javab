public class Cake extends BakeryItem{
    private String flavour;
    private double sizeInPounds;

   public Cake(String itemId, String name, String description, double salesPrice, double cost, int quantityAvailable) {
        super(itemId, name, description, salesPrice, cost, quantityAvailable);
        this.flavour = "";
        this.sizeInPounds = 0.0;
    }

    public Cake(String itemId, String name, String description, double salesPrice, double cost, int quantityAvailable, String flavour, double sizeInPounds) {
        super(itemId, name, description, salesPrice, cost, quantityAvailable);
        this.flavour = flavour;
        this.sizeInPounds = sizeInPounds;
    }
    
    @Override
    public void displayDetails() {
        super.displayDetails();
        System.out.println("Flavour: " + flavour);
        System.out.println("Size: " + sizeInPounds + " kg");
    }
    
    public String getFlavour() {
        return flavour;
    }
    
    public double getSizeInPounds() {
        return sizeInPounds;
    }

}