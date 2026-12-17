/** A single hotel room. */
public class Room {
    private final int roomNumber;
    private final RoomType type;

    public Room(int roomNumber, RoomType type) {
        this.roomNumber = roomNumber;
        this.type = type;
    }

    public int getRoomNumber()      { return roomNumber; }
    public RoomType getType()       { return type; }
    public double getPrice()        { return type.getPricePerNight(); }
    public int getCapacity()        { return type.getCapacity(); }

    @Override
    public String toString() {
        return String.format("Room %d | %-8s | Rs.%.0f/night | Max %d guests | %s",
                roomNumber, type, getPrice(), getCapacity(), type.getAmenities());
    }
}
