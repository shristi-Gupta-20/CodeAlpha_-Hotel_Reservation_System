import java.io.*;
import java.nio.file.*;
import java.util.*;

/** Saves and loads rooms and bookings from CSV files. */
public class FileHandler {
    private static final String ROOMS_FILE = "rooms.csv";
    private static final String BOOKINGS_FILE = "bookings.csv";

    public List<Room> loadRooms() throws IOException {
        Path path = Paths.get(ROOMS_FILE);
        if (!Files.exists(path)) { // first run: create default rooms
            List<Room> defaults = new ArrayList<>();
            for (int i = 101; i <= 105; i++)
                defaults.add(new Room(i, RoomType.STANDARD));
            for (int i = 201; i <= 203; i++)
                defaults.add(new Room(i, RoomType.DELUXE));
            for (int i = 301; i <= 302; i++)
                defaults.add(new Room(i, RoomType.SUITE));
            saveRooms(defaults);
            return defaults;
        }
        List<Room> rooms = new ArrayList<>();
        for (String line : Files.readAllLines(path)) {
            if (line.isBlank())
                continue;
            String[] p = line.split(",");
            rooms.add(new Room(Integer.parseInt(p[0].trim()), RoomType.valueOf(p[1].trim())));
        }
        return rooms;
    }

    public void saveRooms(List<Room> rooms) throws IOException {
        try (PrintWriter pw = new PrintWriter(new FileWriter(ROOMS_FILE))) {
            for (Room r : rooms)
                pw.println(r.getRoomNumber() + "," + r.getType());
        }
    }

    public List<Reservation> loadReservations() throws IOException {
        List<Reservation> list = new ArrayList<>();
        Path path = Paths.get(BOOKINGS_FILE);
        if (!Files.exists(path))
            return list;
        for (String line : Files.readAllLines(path)) {
            if (line.isBlank())
                continue;
            list.add(Reservation.fromCSV(line));
        }
        return list;
    }

    public void saveReservations(List<Reservation> list) throws IOException {
        try (PrintWriter pw = new PrintWriter(new FileWriter(BOOKINGS_FILE))) {
            for (Reservation r : list)
                pw.println(r.toCSV());
        }
    }
}
