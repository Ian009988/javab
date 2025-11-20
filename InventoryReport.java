public class InventoryReport extends Report {
    
    public InventoryReport(String rid, BakeryManager mgr) {
        super(rid, "Inventory", mgr);
    }
    
    @Override
    public void generate() {
        generateInventoryReport();
    }
}
