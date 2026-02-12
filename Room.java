import java.io.Serializable;

public abstract class Room implements Serializable {
    private static final long serialVersionUID = 1L;
    private int id;
    private String type;
    protected double basePrice;
    private boolean booked;
    private String bookedBy; // Stores the username of the owner

    public Room(int id, String type, double basePrice) {
        this.id = id;
        this.type = type;
        this.basePrice = basePrice;
        this.booked = false;
        this.bookedBy = ""; 
    }

    public abstract double getPrice();

    public int getId() { return id; }
    public String getType() { return type; }
    public boolean isBooked() { return booked; }
    public void setBooked(boolean booked) { this.booked = booked; }
    public String getBookedBy() { return bookedBy; }
    public void setBookedBy(String bookedBy) { this.bookedBy = bookedBy; }
}

class StandardRoom extends Room {
    public StandardRoom(int id, double price) { super(id, "Standard", price); }
    @Override
    public double getPrice() { return basePrice; }
}

class DeluxeRoom extends Room {
    public DeluxeRoom(int id, double price) { super(id, "Deluxe", price); }
    @Override
    public double getPrice() { return basePrice * 1.2; }
}