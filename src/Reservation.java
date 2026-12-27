import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

public class Reservation {
    private final String bookingId;
    private final int roomNumber;
    private final String category;
    private final double pricePerNight;
    private final Customer customer;
    private final LocalDate checkIn;
    private final LocalDate checkOut;
    private final double totalAmount;
    private final String paymentMethod;
    private String status;

    public Reservation(String bookingId, int roomNumber, String category,
                       double pricePerNight, Customer customer,
                       LocalDate checkIn, LocalDate checkOut,
                       double totalAmount, String paymentMethod, String status) {
        this.bookingId = bookingId;
        this.roomNumber = roomNumber;
        this.category = category;
        this.pricePerNight = pricePerNight;
        this.customer = customer;
        this.checkIn = checkIn;
        this.checkOut = checkOut;
        this.totalAmount = totalAmount;
        this.paymentMethod = paymentMethod;
        this.status = status;
    }

    public String getBookingId() { return bookingId; }
    public int getRoomNumber() { return roomNumber; }
    public String getCategory() { return category; }
    public double getPricePerNight() { return pricePerNight; }
    public Customer getCustomer() { return customer; }
    public LocalDate getCheckIn() { return checkIn; }
    public LocalDate getCheckOut() { return checkOut; }
    public double getTotalAmount() { return totalAmount; }
    public String getPaymentMethod() { return paymentMethod; }
    public String getStatus() { return status; }
    public long getNights() { return ChronoUnit.DAYS.between(checkIn, checkOut); }
    public void cancel() { status = "CANCELLED"; }

    public boolean overlaps(LocalDate start, LocalDate end) {
        return status.equals("CONFIRMED") && start.isBefore(checkOut) && end.isAfter(checkIn);
    }

    public void display() {
        System.out.println("-----------------------------------------------");
        System.out.println("Booking ID     : " + bookingId);
        System.out.println("Customer       : " + customer.getName());
        System.out.println("Phone          : " + customer.getPhone());
        System.out.println("Room           : " + roomNumber + " (" + category + ")");
        System.out.println("Check-in       : " + checkIn);
        System.out.println("Check-out      : " + checkOut);
        System.out.println("Nights         : " + getNights());
        System.out.printf("Price/night    : Rs. %.2f%n", pricePerNight);
        System.out.printf("Total amount   : Rs. %.2f%n", totalAmount);
        System.out.println("Payment        : " + paymentMethod);
        System.out.println("Status         : " + status);
        System.out.println("-----------------------------------------------");
    }
}
