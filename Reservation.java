import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

/** A booking made by a guest for one room and a date range. */
public class Reservation {
    private final String bookingId;
    private final String guestName;
    private final String phone;
    private final int roomNumber;
    private final LocalDate checkIn;
    private final LocalDate checkOut;
    private final double totalAmount;
    private String status;          // CONFIRMED / CANCELLED
    private final String payMethod;
    private String payStatus;       // PAID / REFUNDED / PARTIAL_REFUND / NO_REFUND
    private final String transactionId;
    private double refundAmount;

    public Reservation(String bookingId, String guestName, String phone, int roomNumber,
                       LocalDate checkIn, LocalDate checkOut, double totalAmount,
                       String status, String payMethod, String payStatus,
                       String transactionId, double refundAmount) {
        this.bookingId = bookingId;
        this.guestName = guestName;
        this.phone = phone;
        this.roomNumber = roomNumber;
        this.checkIn = checkIn;
        this.checkOut = checkOut;
        this.totalAmount = totalAmount;
        this.status = status;
        this.payMethod = payMethod;
        this.payStatus = payStatus;
        this.transactionId = transactionId;
        this.refundAmount = refundAmount;
    }

    /** Two date ranges overlap if: newIn < existingOut AND newOut > existingIn. */
    public boolean overlaps(LocalDate in, LocalDate out) {
        return in.isBefore(checkOut) && out.isAfter(checkIn);
    }

    public boolean isConfirmed() { return "CONFIRMED".equals(status); }
    public long getNights()      { return ChronoUnit.DAYS.between(checkIn, checkOut); }

    public void cancel(double refund, String newPayStatus) {
        this.status = "CANCELLED";
        this.refundAmount = refund;
        this.payStatus = newPayStatus;
    }

    // ---------- CSV helpers ----------
    public String toCSV() {
        return String.join(",", bookingId, clean(guestName), clean(phone), String.valueOf(roomNumber),
                checkIn.toString(), checkOut.toString(), String.valueOf(totalAmount),
                status, payMethod, payStatus, transactionId, String.valueOf(refundAmount));
    }

    public static Reservation fromCSV(String line) {
        String[] p = line.split(",", -1);
        return new Reservation(p[0], p[1], p[2], Integer.parseInt(p[3]),
                LocalDate.parse(p[4]), LocalDate.parse(p[5]), Double.parseDouble(p[6]),
                p[7], p[8], p[9], p[10], Double.parseDouble(p[11]));
    }

    private static String clean(String s) { return s.replace(",", " ").trim(); }

    // ---------- Getters ----------
    public String getBookingId()   { return bookingId; }
    public String getGuestName()   { return guestName; }
    public String getPhone()       { return phone; }
    public int getRoomNumber()     { return roomNumber; }
    public LocalDate getCheckIn()  { return checkIn; }
    public LocalDate getCheckOut() { return checkOut; }
    public double getTotalAmount() { return totalAmount; }
    public String getStatus()      { return status; }

    public String details() {
        StringBuilder sb = new StringBuilder();
        sb.append("========== BOOKING DETAILS ==========\n");
        sb.append("Booking ID   : ").append(bookingId).append('\n');
        sb.append("Guest        : ").append(guestName).append(" (").append(phone).append(")\n");
        sb.append("Room No.     : ").append(roomNumber).append('\n');
        sb.append("Check-in     : ").append(checkIn).append('\n');
        sb.append("Check-out    : ").append(checkOut).append(" (").append(getNights()).append(" night(s))\n");
        sb.append(String.format("Total Amount : Rs.%.2f%n", totalAmount));
        sb.append("Payment      : ").append(payMethod).append(" | ").append(payStatus)
          .append(" | ").append(transactionId).append('\n');
        sb.append("Status       : ").append(status).append('\n');
        if ("CANCELLED".equals(status)) {
            sb.append(String.format("Refund       : Rs.%.2f%n", refundAmount));
        }
        sb.append("=====================================");
        return sb.toString();
    }
}
