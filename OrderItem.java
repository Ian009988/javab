public class OrderItem{
    private BakeryItem item;
    private int quantity;

    public OrderItem(BakeryItem item, int q){
        this.item = item;
        quantity = q;
    }

    public void displayOrderItem(){
        System.out.print("- " + item.getName() + " x" + quantity + " RM" + item.getSalesPrice() + " each");
        
        if(item instanceof Bread){
            Bread bread = (Bread) item;
            System.out.print(" (Bread)");
        } else if(item instanceof Cake){
            Cake cake = (Cake) item;
            System.out.print(" (Cake)");
        } else if(item instanceof Pastry){
            Pastry pastry = (Pastry) item;
            System.out.print(" (Pastry)");
        }
        
        System.out.println();
    }

    public double getSubtotal(){
        return item.getSalesPrice() * quantity;
    }
    
    public String getItemName(){
        return item.name;
    }
    
    public int getQuantity(){
        return quantity;
    }
    
    public double getItemPrice(){
        return item.getSalesPrice();
    }
    
    public double getItemCost(){
        return item.getCost();
    }
}
