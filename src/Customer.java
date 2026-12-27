public class Customer {
    private final String name;
    private final String phone;

    public Customer(String name, String phone) {
        this.name = name.trim();
        this.phone = phone.trim();
    }

    public String getName() { return name; }
    public String getPhone() { return phone; }
}
