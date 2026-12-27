import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.Base64;
import java.util.List;

public class FileManager {
    private static final Path DATA_FILE = Paths.get("data", "bookings.txt");

    private static String encode(String value) {
        return Base64.getEncoder().encodeToString(value.getBytes(StandardCharsets.UTF_8));
    }

    private static String decode(String value) {
        return new String(Base64.getDecoder().decode(value), StandardCharsets.UTF_8);
    }

    public static List<Reservation> loadReservations() {
        List<Reservation> reservations = new ArrayList<>();
        try {
            Files.createDirectories(DATA_FILE.getParent());
            if (!Files.exists(DATA_FILE)) {
                Files.createFile(DATA_FILE);
                return reservations;
            }

            try (BufferedReader reader = Files.newBufferedReader(DATA_FILE, StandardCharsets.UTF_8)) {
                String line;
                while ((line = reader.readLine()) != null) {
                    if (line.trim().isEmpty()) continue;
                    try {
                        String[] p = line.split("\\|", -1);
                        if (p.length != 11) continue;
                        Customer customer = new Customer(decode(p[4]), decode(p[5]));
                        reservations.add(new Reservation(
                                p[0], Integer.parseInt(p[1]), decode(p[2]),
                                Double.parseDouble(p[3]), customer,
                                java.time.LocalDate.parse(p[6]),
                                java.time.LocalDate.parse(p[7]),
                                Double.parseDouble(p[8]), decode(p[9]), p[10]));
                    } catch (RuntimeException ignored) {
                        System.out.println("Warning: A damaged booking record was skipped.");
                    }
                }
            }
        } catch (IOException e) {
            System.out.println("Could not read booking file: " + e.getMessage());
        }
        return reservations;
    }

    public static boolean saveReservations(List<Reservation> reservations) {
        try {
            Files.createDirectories(DATA_FILE.getParent());
            try (BufferedWriter writer = Files.newBufferedWriter(DATA_FILE, StandardCharsets.UTF_8)) {
                for (Reservation r : reservations) {
                    String line = String.join("|",
                            r.getBookingId(),
                            String.valueOf(r.getRoomNumber()),
                            encode(r.getCategory()),
                            String.valueOf(r.getPricePerNight()),
                            encode(r.getCustomer().getName()),
                            encode(r.getCustomer().getPhone()),
                            r.getCheckIn().toString(),
                            r.getCheckOut().toString(),
                            String.valueOf(r.getTotalAmount()),
                            encode(r.getPaymentMethod()),
                            r.getStatus());
                    writer.write(line);
                    writer.newLine();
                }
            }
            return true;
        } catch (IOException e) {
            System.out.println("Could not save booking data: " + e.getMessage());
            return false;
        }
    }
}
