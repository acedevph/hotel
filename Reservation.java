package hotel;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

public class Reservation {
    private String reservationId;
    private String customerId;
    private int roomNumber;
    private LocalDate checkInDate;
    private LocalDate checkOutDate;
    private String status; // RESERVED, CHECKED_IN, CHECKED_OUT, CANCELLED
    private double totalBill;

    public Reservation(String reservationId, String customerId, int roomNumber,
                       LocalDate checkInDate, LocalDate checkOutDate) {
        this.reservationId = reservationId;
        this.customerId = customerId;
        this.roomNumber = roomNumber;
        this.checkInDate = checkInDate;
        this.checkOutDate = checkOutDate;
        this.status = "RESERVED";
    }

    public long getNights() {
        return ChronoUnit.DAYS.between(checkInDate, checkOutDate);
    }

    public void computeBill(double ratePerNight) {
        long nights = getNights();
        this.totalBill = nights * ratePerNight;
        // Add service charge
        this.totalBill += totalBill * 0.12; // 12% VAT
    }

    // Getters & Setters
    public String getReservationId() { return reservationId; }
    public String getCustomerId() { return customerId; }
    public int getRoomNumber() { return roomNumber; }
    public LocalDate getCheckInDate() { return checkInDate; }
    public LocalDate getCheckOutDate() { return checkOutDate; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    public double getTotalBill() { return totalBill; }
    public void setTotalBill(double totalBill) { this.totalBill = totalBill; }

    @Override
    public String toString() {
        return String.format("[%s] Guest: %-12s | Room: %3d | %s → %s | %s | PHP %.2f",
                reservationId, customerId, roomNumber, checkInDate, checkOutDate, status, totalBill);
    }
}