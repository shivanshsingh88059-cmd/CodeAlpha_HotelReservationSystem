import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public class Hotel {
    private final String hotelName;
    private final List<Room> rooms;
    private final List<Reservation> reservations;

    public Hotel(String hotelName) {
        this.hotelName = hotelName;
        this.rooms = new ArrayList<>();
        this.reservations = FileManager.loadReservations();
        initializeRooms();
    }

    private void initializeRooms() {
        for (int i = 101; i <= 110; i++) rooms.add(new Room(i, "Standard", 1500));
        for (int i = 201; i <= 208; i++) rooms.add(new Room(i, "Deluxe", 2500));
        for (int i = 301; i <= 305; i++) rooms.add(new Room(i, "Suite", 4000));
    }

    public String getHotelName() { return hotelName; }

    public void displayAllRooms() {
        System.out.println("\nROOM CATALOGUE");
        System.out.printf("%-10s %-15s %-15s%n", "Room No.", "Category", "Price/Night");
        System.out.println("------------------------------------------");
        for (Room room : rooms) room.display();
    }

    public List<Room> searchAvailableRooms(String category, LocalDate checkIn, LocalDate checkOut) {
        List<Room> available = new ArrayList<>();
        for (Room room : rooms) {
            if (!category.equalsIgnoreCase("All") &&
                    !room.getCategory().equalsIgnoreCase(category)) continue;
            boolean occupied = false;
            for (Reservation reservation : reservations) {
                if (reservation.getRoomNumber() == room.getRoomNumber()
                        && reservation.overlaps(checkIn, checkOut)) {
                    occupied = true;
                    break;
                }
            }
            if (!occupied) available.add(room);
        }
        return available;
    }

    public Reservation findReservation(String bookingId) {
        for (Reservation r : reservations) {
            if (r.getBookingId().equalsIgnoreCase(bookingId)) return r;
        }
        return null;
    }

    public boolean isRoomAvailable(int roomNumber, LocalDate checkIn, LocalDate checkOut) {
        for (Room room : rooms) {
            if (room.getRoomNumber() == roomNumber) {
                for (Reservation r : reservations) {
                    if (r.getRoomNumber() == roomNumber && r.overlaps(checkIn, checkOut)) return false;
                }
                return true;
            }
        }
        return false;
    }

    public Reservation createReservation(Room room, Customer customer,
                                         LocalDate checkIn, LocalDate checkOut,
                                         String paymentMethod) {
        long nights = java.time.temporal.ChronoUnit.DAYS.between(checkIn, checkOut);
        double total = nights * room.getPricePerNight();
        String id = "CA-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
        Reservation reservation = new Reservation(id, room.getRoomNumber(),
                room.getCategory(), room.getPricePerNight(), customer,
                checkIn, checkOut, total, paymentMethod, "CONFIRMED");
        reservations.add(reservation);
        if (!FileManager.saveReservations(reservations)) {
            reservations.remove(reservation);
            return null;
        }
        return reservation;
    }

    public boolean cancelReservation(String bookingId) {
        Reservation reservation = findReservation(bookingId);
        if (reservation == null || !reservation.getStatus().equals("CONFIRMED")) return false;
        reservation.cancel();
        if (!FileManager.saveReservations(reservations)) return false;
        return true;
    }

    public List<Reservation> getReservations() { return reservations; }

    public void displayAllReservations() {
        if (reservations.isEmpty()) {
            System.out.println("No bookings found.");
            return;
        }
        for (Reservation r : reservations) r.display();
    }

    public void displayRevenueReport() {
        double revenue = 0;
        int confirmed = 0;
        int cancelled = 0;
        for (Reservation r : reservations) {
            if (r.getStatus().equals("CONFIRMED")) {
                revenue += r.getTotalAmount();
                confirmed++;
            } else {
                cancelled++;
            }
        }
        System.out.println("\n========== HOTEL REPORT ==========");
        System.out.println("Total booking records : " + reservations.size());
        System.out.println("Confirmed bookings    : " + confirmed);
        System.out.println("Cancelled bookings    : " + cancelled);
        System.out.printf("Confirmed booking value: Rs. %.2f%n", revenue);
        System.out.println("Note: This is simulated booking revenue, not a real payment settlement.");
    }
}
