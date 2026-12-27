import java.util.Scanner;

public class Payment {
    public static String processPayment(double amount, Scanner scanner) {
        System.out.println("\n========== PAYMENT ==========");
        System.out.printf("Amount payable: Rs. %.2f%n", amount);
        System.out.println("1. Cash");
        System.out.println("2. UPI (simulation)");
        System.out.println("3. Card (simulation)");
        System.out.print("Choose payment method: ");

        String choice = scanner.nextLine().trim();
        switch (choice) {
            case "1": return "Cash";
            case "2": return "UPI";
            case "3": return "Card";
            default:
                System.out.println("Invalid payment method. Payment cancelled.");
                return null;
        }
    }
}
