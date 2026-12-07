/**
 * Customer
 * Purpose: a simple "box" that holds the details of one customer.
 * This kind of class (only fields, a constructor and getters) is called a model class.
 */
public class Customer {

    private String name;
    private String email;
    private String phone;
    private String city;

    // Constructor: runs when we write  new Customer(...)  and fills the fields
    public Customer(String name, String email, String phone, String city) {
        this.name = name;
        this.email = email;
        this.phone = phone;
        this.city = city;
    }

    // Getters: let other classes read the private fields
    public String getName() {
        return name;
    }

    public String getEmail() {
        return email;
    }

    public String getPhone() {
        return phone;
    }

    public String getCity() {
        return city;
    }
}
