import java.io.IOException;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.*;

/** Core logic: search, book, cancel, view. */
public class HotelManager {
    private final FileHandler fileHandler = new FileHandler();
    private List<Room> rooms;
    private List<Reservation> reservations;

    public HotelManager() throws IOException {
        rooms = fileHandler.loadRooms();
        reservations = fileHandler.loadReservations();
    }

    /** A room is free if no CONFIRMED booking overlaps the requested dates. */
    public boolean isAvailable(Room room, LocalDate in, LocalDate out) {
        for (Reservation r : reservations) {
            if (r.getRoomNumber() == room.getRoomNumber() && r.isConfirmed() && r.overlaps(in, out)) {
                return false;
            }
        }
        return true;
    }

    /** type == null means all types. */
    public List<Room> searchAvailable(LocalDate in, LocalDate out, RoomType type, int guests) {
        List<Room> result = new ArrayList<>();
        for (Room r : rooms) {
            if (type != null && r.getType() != type) continue;
            if (r.getCapacity() < guests) continue;
            if (isAvailable(r, in, out)) result.add(r);
        }
        return result;
    }

    public Room findRoom(int number) {
        for (Room r : rooms) if (r.getRoomNumber() == number) return r;
        return null;
    }

    public double calculateTotal(Room room, LocalDate in, LocalDate out) {
        return room.getPrice() * ChronoUnit.DAYS.between(in, out);
    }

    public Reservation createReservation(String name, String phone, Room room,
                                         LocalDate in, LocalDate out, Payment payment) throws IOException {
        if (!isAvailable(room, in, out)) {
            throw new IllegalStateException("Room is no longer available for these dates.");
        }
        Reservation res = new Reservation(nextBookingId(), name, phone, room.getRoomNumber(), in, out,
                payment.getAmount(), "CONFIRMED", payment.getMethod().toString(),
                payment.getStatus(), payment.getTransactionId(), 0);
        reservations.add(res);
        fileHandler.saveReservations(reservations);
        return res;
    }

    public Reservation findReservation(String bookingId) {
        for (Reservation r : reservations) {
            if (r.getBookingId().equalsIgnoreCase(bookingId)) return r;
        }
        return null;
    }

    /** Refund policy: 24+ hours (1 day) before check-in = full refund, otherwise no refund. */
    public Reservation cancelReservation(String bookingId) throws IOException {
        Reservation r = findReservation(bookingId);
        if (r == null) throw new NoSuchElementException("No booking found with ID " + bookingId);
        if (!r.isConfirmed()) throw new IllegalStateException("Booking is already cancelled.");

        long daysToCheckIn = ChronoUnit.DAYS.between(LocalDate.now(), r.getCheckIn());
        if (daysToCheckIn >= 1) r.cancel(r.getTotalAmount(), "REFUNDED");
        else                    r.cancel(0, "NO_REFUND");

        fileHandler.saveReservations(reservations);
        return r;
    }

    public List<Reservation> getAllReservations() { return reservations; }
    public List<Room> getRooms()                  { return rooms; }

    private String nextBookingId() {
        int max = 1000;
        for (Reservation r : reservations) {
            int n = Integer.parseInt(r.getBookingId().substring(2));
            if (n > max) max = n;
        }
        return "BK" + (max + 1);
    }
}
