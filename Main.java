package railway;

import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.List;
import java.util.Scanner;

public class Main {
    private static final BookingService service = new BookingService();
    private static final Scanner in = new Scanner(System.in);

    public static void main(String[] args) {
        System.out.println("=== Railway Reservation System ===");
        boolean running = true;
        while (running) {
            System.out.println("\n1. View all trains");
            System.out.println("2. Search trains");
            System.out.println("3. Book ticket");
            System.out.println("4. Cancel ticket");
            System.out.println("5. View ticket (PNR status)");
            System.out.println("6. Check refund status");
            System.out.println("7. Process refund (Demo)");
            System.out.println("8. Exit");
            System.out.print("Choose: ");
            String choice = in.nextLine().trim();
            try {
                switch (choice) {
                    case "1" -> printTrains(service.allTrains());
                    case "2" -> search();
                    case "3" -> book();
                    case "4" -> cancel();
                    case "5" -> viewTicket();
                    case "6" -> checkRefund();
                    case "7" -> processRefund();
                    case "8" -> {
                        running = false;
                        System.out.println("Thank you. Happy journey!");
                    }
                    default -> System.out.println("Invalid option.");
                }
            } catch (BookingException e) {
                System.out.println("Error: " + e.getMessage());
            } catch (NumberFormatException e) {
                System.out.println("Error: please enter a valid number.");
            } catch (DateTimeParseException e) {
                System.out.println("Error: date must be in YYYY-MM-DD format.");
            }
        }
    }

    private static void search() throws BookingException {
        System.out.print("From: ");
        String from = in.nextLine().trim();
        System.out.print("To: ");
        String to = in.nextLine().trim();
        printTrains(service.searchTrains(from, to));
    }

    private static void book() throws BookingException {
        System.out.print("Train number: ");
        int trainNo = Integer.parseInt(in.nextLine().trim());
        System.out.print("Passenger name: ");
        String name = in.nextLine();
        System.out.print("Age: ");
        int age = Integer.parseInt(in.nextLine().trim());
        System.out.print("Gender (M/F/O): ");
        String gender = in.nextLine();
        System.out.print("Travel date (YYYY-MM-DD): ");
        LocalDate date = LocalDate.parse(in.nextLine().trim());

        Ticket t = service.book(trainNo, name, age, gender, date);
        System.out.println("\nBooking successful!");
        printTicket(t);
    }

    private static void cancel() throws BookingException {
        System.out.print("Enter PNR to cancel: ");
        long pnr = Long.parseLong(in.nextLine().trim());
        System.out.println(service.cancel(pnr));
    }

    private static void viewTicket() throws BookingException {
        System.out.print("Enter PNR: ");
        long pnr = Long.parseLong(in.nextLine().trim());
        printTicket(service.getTicket(pnr));
    }

    private static void checkRefund() throws BookingException {
        System.out.print("Enter PNR: ");
        long pnr = Long.parseLong(in.nextLine().trim());

        System.out.println("\n--- REFUND DETAILS ---");
        System.out.println(service.getRefundStatus(pnr));
    }

    private static void processRefund() throws BookingException {
        System.out.print("Enter PNR to process refund: ");
        long pnr = Long.parseLong(in.nextLine().trim());

        System.out.println(service.processRefund(pnr));
    }

    private static void printTrains(List<Train> trains) {
        if (trains.isEmpty()) { System.out.println("No trains found."); return; }
        System.out.printf("%-8s %-18s %-12s %-12s %-9s %-6s %-8s%n",
                "Train#", "Name", "From", "To", "Departs", "Seats", "Fare");
        for (Train t : trains) {
            System.out.printf("%-8d %-18s %-12s %-12s %-9s %-6d %-8.2f%n",
                    t.trainNo(), t.name(), t.source(), t.destination(),
                    t.departure().substring(0, 5), t.totalSeats(), t.fare());
        }
    }

    private static void printTicket(Ticket t) throws BookingException {
        Train train = service.getTrain(t.trainNo());
        System.out.println("-------------------------------------");
        System.out.println("PNR        : " + t.pnr());
        System.out.println("Train      : " + train.trainNo() + " " + train.name());
        System.out.println("Route      : " + train.source() + " -> " + train.destination());
        System.out.println("Date       : " + t.travelDate());
        System.out.println("Passenger  : " + t.passengerName() + " (" + t.age() + ", " + t.gender() + ")");
        System.out.println("Status     : " + t.status()
                + ("CONFIRMED".equals(t.status()) ? " - Seat " + t.seatNo() : "")
                + ("WAITING".equals(t.status()) ? " - WL " + service.waitingPosition(t) : ""));
        System.out.printf("Fare       : Rs. %.2f%n", train.fare());
        System.out.println("-------------------------------------");
    }
}
