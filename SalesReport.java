public class SalesReport extends Report {
    
    public SalesReport(String rid, BakeryManager mgr) {
        super(rid, "Sales", mgr);
    }
    
    @Override
    public void generate() {
        generateSalesReport();
    }
}
