import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.List;
import java.util.Scanner;

/** Console menu for the Hotel Reservation System. */
public class Main {
    private static final Scanner sc = new Scanner(System.in);
    private static HotelManager hotel;

    public static void main(String[] args) {
        try {
            hotel = new HotelManager();
        } catch (Exception e) {
            System.out.println("Could not load data: " + e.getMessage());
            return;
        }

        System.out.println("=== WELCOME TO JAVA GRAND HOTEL ===");
        boolean running = true;
        while (running) {
            System.out.println("\n1. View Room Categories");
            System.out.println("2. Search Available Rooms");
            System.out.println("3. Book a Room");
            System.out.println("4. View Booking Details");
            System.out.println("5. Cancel Booking");
            System.out.println("6. View All Bookings");
            System.out.println("0. Exit");
            System.out.print("Choose: ");
            String choice = sc.nextLine().trim();
            try {
                switch (choice) {
                    case "1":
                        showCategories();
                        break;
                    case "2":
                        searchRooms();
                        break;
                    case "3":
                        bookRoom();
                        break;
                    case "4":
                        viewBooking();
                        break;
                    case "5":
                        cancelBooking();
                        break;
                    case "6":
                        viewAll();
                        break;
                    case "0":
                        running = false;
                        break;
                    default:
                        System.out.println("Invalid choice.");
                }
            } catch (Exception e) {
                System.out.println("Error: " + e.getMessage());
            }
        }
        System.out.println("Thank you! Goodbye.");
    }

    private static void showCategories() {
        System.out.println("\n--- Room Categories ---");
        for (RoomType t : RoomType.values()) {
            System.out.printf("%-8s Rs.%.0f/night | Max %d guests | %s%n",
                    t, t.getPricePerNight(), t.getCapacity(), t.getAmenities());
        }
    }

    private static LocalDate readDate(String label) {
        while (true) {
            System.out.print(label + " (yyyy-MM-dd): ");
            try {
                return LocalDate.parse(sc.nextLine().trim());
            } catch (DateTimeParseException e) {
                System.out.println("Invalid date format, try again.");
            }
        }
    }

    private static int readInt(String label) {
        while (true) {
            System.out.print(label);
            try {
                return Integer.parseInt(sc.nextLine().trim());
            } catch (NumberFormatException e) {
                System.out.println("Please enter a number.");
            }
        }
    }

    private static RoomType readType() {
        System.out.println("Room type: 0.Any  1.Standard  2.Deluxe  3.Suite");
        int c = readInt("Choice: ");
        switch (c) {
            case 1:
                return RoomType.STANDARD;
            case 2:
                return RoomType.DELUXE;
            case 3:
                return RoomType.SUITE;
            default:
                return null;
        }
    }

    private static LocalDate[] readDateRange() {
        LocalDate in = readDate("Check-in");
        LocalDate out = readDate("Check-out");
        if (in.isBefore(LocalDate.now()))
            throw new IllegalArgumentException("Check-in cannot be in the past.");
        if (!out.isAfter(in))
            throw new IllegalArgumentException("Check-out must be after check-in.");
        return new LocalDate[] { in, out };
    }

    private static void searchRooms() {
        LocalDate[] d = readDateRange();
        int guests = readInt("Number of guests: ");
        RoomType type = readType();
        List<Room> list = hotel.searchAvailable(d[0], d[1], type, guests);
        if (list.isEmpty()) {
            System.out.println("No rooms available.");
            return;
        }
        System.out.println("\nAvailable rooms:");
        for (Room r : list)
            System.out.println(r);
    }

    private static void bookRoom() throws Exception {
        LocalDate[] d = readDateRange();
        int guests = readInt("Number of guests: ");
        RoomType type = readType();

        List<Room> list = hotel.searchAvailable(d[0], d[1], type, guests);
        if (list.isEmpty()) {
            System.out.println("No rooms available for these choices.");
            return;
        }
        System.out.println("\nAvailable rooms:");
        for (Room r : list)
            System.out.println(r);

        Room room = hotel.findRoom(readInt("\nEnter room number to book: "));
        if (room == null || !list.contains(room)) {
            System.out.println("Invalid room selection.");
            return;
        }

        System.out.print("Guest name: ");
        String name = sc.nextLine().trim();
        System.out.print("Phone: ");
        String phone = sc.nextLine().trim();
        if (name.isEmpty() || phone.isEmpty()) {
            System.out.println("Name and phone are required.");
            return;
        }

        double total = hotel.calculateTotal(room, d[0], d[1]);
        System.out.printf("%nTotal amount: Rs.%.2f%n", total);

        System.out.println("Payment method: 1.Card  2.UPI  3.Cash");
        int m = readInt("Choice: ");
        Payment.Method method;
        String detail = "";
        if (m == 1) {
            method = Payment.Method.CARD;
            System.out.print("Enter 16-digit card number: ");
            detail = sc.nextLine().trim();
        } else if (m == 2) {
            method = Payment.Method.UPI;
            System.out.print("Enter UPI ID (e.g. name@upi): ");
            detail = sc.nextLine().trim();
        } else if (m == 3) {
            method = Payment.Method.CASH;
        } else {
            System.out.println("Invalid payment method.");
            return;
        }

        Payment payment = new Payment(method, total);
        System.out.println("Processing payment...");
        if (!payment.process(detail)) {
            System.out.println("Payment FAILED. Booking not created.");
            return;
        }
        System.out.println("Payment successful!");

        Reservation res = hotel.createReservation(name, phone, room, d[0], d[1], payment);
        System.out.println("\nBooking confirmed!\n" + res.details());
    }

    private static void viewBooking() {
        System.out.print("Enter Booking ID: ");
        Reservation r = hotel.findReservation(sc.nextLine().trim());
        System.out.println(r == null ? "Booking not found." : r.details());
    }

    private static void cancelBooking() throws Exception {
        System.out.print("Enter Booking ID to cancel: ");
        Reservation r = hotel.cancelReservation(sc.nextLine().trim());
        System.out.println("Booking cancelled.\n" + r.details());
    }

    private static void viewAll() {
        List<Reservation> all = hotel.getAllReservations();
        if (all.isEmpty()) {
            System.out.println("No bookings yet.");
            return;
        }
        System.out.println("\nID      | Guest        | Room | Check-in   | Check-out  | Status");
        for (Reservation r : all) {
            System.out.printf("%-7s | %-12s | %-4d | %s | %s | %s%n", r.getBookingId(), r.getGuestName(),
                    r.getRoomNumber(), r.getCheckIn(), r.getCheckOut(), r.getStatus());
        }
    }
}
