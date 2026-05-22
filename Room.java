package hotel;

public class Room {
    public enum RoomType { STANDARD, DELUXE, SUITE, PENTHOUSE }
    public enum RoomStatus { AVAILABLE, OCCUPIED, RESERVED, MAINTENANCE }

    private int roomNumber;
    private RoomType type;
    private double ratePerNight;
    private RoomStatus status;
    private String currentGuestId;

    public Room(int roomNumber, RoomType type, double ratePerNight) {
        this.roomNumber = roomNumber;
        this.type = type;
        this.ratePerNight = ratePerNight;
        this.status = RoomStatus.AVAILABLE;
    }

    public boolean isAvailable() { return status == RoomStatus.AVAILABLE; }

    // Getters & Setters
    public int getRoomNumber() { return roomNumber; }
    public RoomType getType() { return type; }
    public double getRatePerNight() { return ratePerNight; }
    public RoomStatus getStatus() { return status; }
    public void setStatus(RoomStatus status) { this.status = status; }
    public String getCurrentGuestId() { return currentGuestId; }
    public void setCurrentGuestId(String id) { this.currentGuestId = id; }

    @Override
    public String toString() {
        return String.format("Room %3d | %-12s | PHP %8.2f/night | %s",
                roomNumber, type, ratePerNight, status);
    }
}