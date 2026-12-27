public class Room {
    private final int roomNumber;
    private final String category;
    private final double pricePerNight;

    public Room(int roomNumber, String category, double pricePerNight) {
        this.roomNumber = roomNumber;
        this.category = category;
        this.pricePerNight = pricePerNight;
    }

    public int getRoomNumber() { return roomNumber; }
    public String getCategory() { return category; }
    public double getPricePerNight() { return pricePerNight; }

    public void display() {
        System.out.printf("%-10d %-15s Rs. %-12.2f%n",
                roomNumber, category, pricePerNight);
    }
}
