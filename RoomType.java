/** Room categories with their price, capacity and amenities. */
public enum RoomType {
    STANDARD(2000, 2, "WiFi, TV, Fan/AC"),
    DELUXE(3500, 3, "WiFi, TV, AC, Mini Fridge, City View"),
    SUITE(6000, 4, "WiFi, Smart TV, AC, Living Area, Bathtub, Breakfast");

    private final double pricePerNight;
    private final int capacity;
    private final String amenities;

    RoomType(double pricePerNight, int capacity, String amenities) {
        this.pricePerNight = pricePerNight;
        this.capacity = capacity;
        this.amenities = amenities;
    }

    public double getPricePerNight() { return pricePerNight; }
    public int getCapacity()         { return capacity; }
    public String getAmenities()     { return amenities; }
}
