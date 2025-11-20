public class Customer{
    private String customerId;
    private String Cname;
    private String phoneNumber;

    public Customer(String c, String n, String pn){
        customerId = c;
        Cname = n;
        phoneNumber = pn;
    }

    public void viewOrderHistory(){
        
    }

    public String getCustomerId() {
        return customerId;
    }

    public String getName() {
        return Cname;
    }
    
    public String getPhoneNumber() {
        return phoneNumber;
    }

    public void displayCustomerInfo(){
        System.out.println("Customer ID : " + customerId);
        System.out.println("Customer Name : " + Cname);
        System.out.println("Customer Phone Number : +60" + phoneNumber);
    }
}