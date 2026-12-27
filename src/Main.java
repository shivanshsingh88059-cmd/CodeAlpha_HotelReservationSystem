import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.List;
import java.util.Scanner;

public class Main {
    private static final Scanner scanner = new Scanner(System.in);
    private static final Hotel hotel = new Hotel("CodeAlpha Grand Hotel");

    public static void main(String[] args) {
        System.out.println("==============================================");
        System.out.println("       WELCOME TO " + hotel.getHotelName().toUpperCase());
        System.out.println("          HOTEL RESERVATION SYSTEM");
        System.out.println("==============================================");

        boolean running = true;
        while (running) {
            showMenu();
            System.out.print("Enter your choice: ");
            String choice = scanner.nextLine().trim();

            switch (choice) {
                case "1": hotel.displayAllRooms(); break;
                case "2": searchRooms(); break;
                case "3": bookRoom(); break;
                case "4": viewBooking(); break;
                case "5": cancelBooking(); break;
                case "6": hotel.displayAllReservations(); break;
                case "7": hotel.displayRevenueReport(); break;
                case "0":
                    running = false;
                    System.out.println("Thank you for using " + hotel.getHotelName() + "!");
                    break;
                default:
                    System.out.println("Invalid choice. Please select a menu option.");
            }
            if (running) pause();
        }
        scanner.close();
    }

    private static void showMenu() {
        System.out.println("\n=============== MAIN MENU ===============");
        System.out.println("1. View all rooms");
        System.out.println("2. Search available rooms");
        System.out.println("3. Book a room");
        System.out.println("4. View booking by ID");
        System.out.println("5. Cancel booking");
        System.out.println("6. View all booking records");
        System.out.println("7. Hotel booking report");
        System.out.println("0. Exit");
        System.out.println("=========================================");
    }

    private static void searchRooms() {
        DateRange dates = readDateRange();
        if (dates == null) return;
        String category = readCategory();
        List<Room> rooms = hotel.searchAvailableRooms(category, dates.checkIn, dates.checkOut);
        if (rooms.isEmpty()) {
            System.out.println("No rooms are available for the selected dates and category.");
            return;
        }
        System.out.println("\nAvailable rooms:");
        System.out.printf("%-10s %-15s %-15s%n", "Room No.", "Category", "Price/Night");
        for (Room room : rooms) room.display();
    }

    private static void bookRoom() {
        DateRange dates = readDateRange();
        if (dates == null) return;
        String category = readCategory();
        List<Room> available = hotel.searchAvailableRooms(category, dates.checkIn, dates.checkOut);
        if (available.isEmpty()) {
            System.out.println("Sorry, no rooms are available for those dates.");
            return;
        }

        System.out.println("\nAvailable rooms:");
        for (Room room : available) room.display();
        int roomNumber = readInt("Enter room number to book: ");
        Room selected = null;
        for (Room room : available) {
            if (room.getRoomNumber() == roomNumber) selected = room;
        }
        if (selected == null) {
            System.out.println("That room is not in the available room list.");
            return;
        }

        System.out.print("Enter customer full name: ");
        String name = scanner.nextLine().trim();
        if (name.isEmpty()) {
            System.out.println("Name cannot be empty.");
            return;
        }

        System.out.print("Enter phone number (10 digits): ");
        String phone = scanner.nextLine().trim();
        if (!phone.matches("\\d{10}")) {
            System.out.println("Please enter a valid 10-digit phone number.");
            return;
        }

        Customer customer = new Customer(name, phone);
        long nights = java.time.temporal.ChronoUnit.DAYS.between(dates.checkIn, dates.checkOut);
        double total = nights * selected.getPricePerNight();

        System.out.println("\n========== BOOKING SUMMARY ==========");
        System.out.println("Customer    : " + name);
        System.out.println("Room        : " + selected.getRoomNumber() + " - " + selected.getCategory());
        System.out.println("Check-in    : " + dates.checkIn);
        System.out.println("Check-out   : " + dates.checkOut);
        System.out.println("Nights      : " + nights);
        System.out.printf("Price/night : Rs. %.2f%n", selected.getPricePerNight());
        System.out.printf("Total       : Rs. %.2f%n", total);
        System.out.print("Continue to payment? (Y/N): ");
        if (!scanner.nextLine().trim().equalsIgnoreCase("Y")) {
            System.out.println("Booking process cancelled.");
            return;
        }

        String paymentMethod = Payment.processPayment(total, scanner);
        if (paymentMethod == null) return;

        Reservation reservation = hotel.createReservation(selected, customer,
                dates.checkIn, dates.checkOut, paymentMethod);
        if (reservation == null) {
            System.out.println("Booking could not be saved. No booking was confirmed.");
            return;
        }
        System.out.println("\nBOOKING CONFIRMED SUCCESSFULLY!");
        reservation.display();
    }

    private static void viewBooking() {
        System.out.print("Enter booking ID: ");
        String id = scanner.nextLine().trim();
        Reservation reservation = hotel.findReservation(id);
        if (reservation == null) System.out.println("Booking ID not found.");
        else reservation.display();
    }

    private static void cancelBooking() {
        System.out.print("Enter booking ID to cancel: ");
        String id = scanner.nextLine().trim();
        Reservation reservation = hotel.findReservation(id);
        if (reservation == null) {
            System.out.println("Booking ID not found.");
            return;
        }
        if (!reservation.getStatus().equals("CONFIRMED")) {
            System.out.println("This booking is already cancelled.");
            return;
        }
        reservation.display();
        System.out.print("Are you sure you want to cancel? (Y/N): ");
        if (!scanner.nextLine().trim().equalsIgnoreCase("Y")) {
            System.out.println("Cancellation aborted.");
            return;
        }
        if (hotel.cancelReservation(id)) {
            System.out.println("Booking cancelled successfully. The room is available again for those dates.");
            System.out.println("Note: Payment/refund is simulated; no real money was charged.");
        } else {
            System.out.println("Cancellation could not be saved. Please try again.");
        }
    }

    private static DateRange readDateRange() {
        try {
            System.out.println("Enter dates in YYYY-MM-DD format.");
            LocalDate checkIn = readDate("Check-in date: ");
            LocalDate checkOut = readDate("Check-out date: ");
            LocalDate today = LocalDate.now();
            if (checkIn.isBefore(today)) {
                System.out.println("Check-in cannot be in the past.");
                return null;
            }
            if (!checkOut.isAfter(checkIn)) {
                System.out.println("Check-out must be after check-in.");
                return null;
            }
            return new DateRange(checkIn, checkOut);
        } catch (DateTimeParseException e) {
            System.out.println("Invalid date. Please use YYYY-MM-DD.");
            return null;
        }
    }

    private static LocalDate readDate(String prompt) {
        System.out.print(prompt);
        return LocalDate.parse(scanner.nextLine().trim());
    }

    private static String readCategory() {
        System.out.println("\nRoom category: 1. Standard  2. Deluxe  3. Suite  4. All");
        System.out.print("Choose category: ");
        switch (scanner.nextLine().trim()) {
            case "1": return "Standard";
            case "2": return "Deluxe";
            case "3": return "Suite";
            case "4": return "All";
            default:
                System.out.println("Invalid category. Showing all categories.");
                return "All";
        }
    }

    private static int readInt(String prompt) {
        while (true) {
            System.out.print(prompt);
            try {
                return Integer.parseInt(scanner.nextLine().trim());
            } catch (NumberFormatException e) {
                System.out.println("Please enter a valid whole number.");
            }
        }
    }

    private static void pause() {
        System.out.print("\nPress Enter to return to the main menu...");
        scanner.nextLine();
    }

    private static class DateRange {
        private final LocalDate checkIn;
        private final LocalDate checkOut;
        private DateRange(LocalDate checkIn, LocalDate checkOut) {
            this.checkIn = checkIn;
            this.checkOut = checkOut;
        }
    }
}
