public class Bread extends BakeryItem{
    private boolean isGlutenFree;


    public Bread(String itemId, String name, String description, double salesPrice, double cost, int quantityAvailable, boolean isGlutenFree){
        super(itemId, name, description, salesPrice, cost, quantityAvailable);
        this.isGlutenFree = isGlutenFree;
    }
    
    @Override
    public void displayDetails() {
        super.displayDetails();
        System.out.println("Gluten: " + (isGlutenFree ? "Gluten Free" : "Contains Gluten"));
    }
    
    public boolean isGlutenFree() {
        return isGlutenFree;
    }

}
