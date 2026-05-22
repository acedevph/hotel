package hotel;

import java.util.*;
import java.io.*;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;

public class HotelReservationSystem {
    private List<Room> rooms = new ArrayList<>();
    private List<Customer> customers = new ArrayList<>();
    private List<Reservation> reservations = new ArrayList<>();
    private Scanner scanner = new Scanner(System.in);
    private int reservationCounter = 1000;
    private int customerCounter = 100;
    private static final DateTimeFormatter DATE_FMT = DateTimeFormatter.ofPattern("yyyy-MM-dd");

    public static void main(String[] args) {
        new HotelReservationSystem().run();
    }

    public void run() {
        System.out.println("╔══════════════════════════════════════╗");
        System.out.println("║     HOTEL RESERVATION SYSTEM         ║");
        System.out.println("╚══════════════════════════════════════╝");
        initRooms();
        seedData();

        boolean running = true;
        while (running) {
            printMenu();
            int choice = getIntInput("Enter choice: ");
            switch (choice) {
                case 1 -> registerCustomer();
                case 2 -> checkAvailability();
                case 3 -> bookRoom();
                case 4 -> cancelReservation();
                case 5 -> checkIn();
                case 6 -> checkOut();
                case 7 -> viewAllReservations();
                case 8 -> viewRooms();
                case 9 -> exportReport();
                case 0 -> { running = false; System.out.println("Goodbye!"); }
                default -> System.out.println("[!] Invalid choice.");
            }
        }
    }

    private void printMenu() {
        System.out.println("\n┌──────────────────────────────┐");
        System.out.println("│         HOTEL MENU           │");
        System.out.println("├──────────────────────────────┤");
        System.out.println("│ 1. Register Customer         │");
        System.out.println("│ 2. Check Room Availability   │");
        System.out.println("│ 3. Book a Room               │");
        System.out.println("│ 4. Cancel Reservation        │");
        System.out.println("│ 5. Customer Check-In         │");
        System.out.println("│ 6. Customer Check-Out        │");
        System.out.println("│ 7. View All Reservations     │");
        System.out.println("│ 8. View All Rooms            │");
        System.out.println("│ 9. Export Report             │");
        System.out.println("│ 0. Exit                      │");
        System.out.println("└──────────────────────────────┘");
    }

    private void registerCustomer() {
        System.out.println("\n--- REGISTER CUSTOMER ---");
        System.out.print("Full Name : "); String name = scanner.nextLine().trim();
        System.out.print("Email     : "); String email = scanner.nextLine().trim();
        System.out.print("Phone     : "); String phone = scanner.nextLine().trim();
        String id = "CUST" + (++customerCounter);
        customers.add(new Customer(id, name, email, phone));
        System.out.println("[✓] Customer registered! ID: " + id);
    }

    private void checkAvailability() {
        System.out.println("\n--- ROOM AVAILABILITY ---");
        System.out.println("Filter: 1.All  2.Standard  3.Deluxe  4.Suite  5.Penthouse");
        int filter = getIntInput("Choose: ");
        System.out.printf("%-6s %-14s %-16s %-12s%n", "Room#", "Type", "Rate/Night", "Status");
        System.out.println("-".repeat(55));
        for (Room r : rooms) {
            boolean show = filter == 1 ||
                    (filter == 2 && r.getType() == Room.RoomType.STANDARD) ||
                    (filter == 3 && r.getType() == Room.RoomType.DELUXE) ||
                    (filter == 4 && r.getType() == Room.RoomType.SUITE) ||
                    (filter == 5 && r.getType() == Room.RoomType.PENTHOUSE);
            if (show) System.out.println(r);
        }
    }

    private void bookRoom() {
        System.out.println("\n--- BOOK A ROOM ---");
        System.out.print("Customer ID: "); String custId = scanner.nextLine().trim();
        if (findCustomer(custId) == null) { System.out.println("[!] Customer not found."); return; }

        viewRooms();
        int roomNum = getIntInput("Room Number: ");
        Room room = findRoom(roomNum);
        if (room == null) { System.out.println("[!] Room not found."); return; }
        if (!room.isAvailable()) { System.out.println("[!] Room is not available."); return; }

        LocalDate checkIn = getDateInput("Check-In Date  (yyyy-MM-dd): ");
        LocalDate checkOut = getDateInput("Check-Out Date (yyyy-MM-dd): ");

        if (!checkOut.isAfter(checkIn)) {
            System.out.println("[!] Check-out must be after check-in."); return;
        }

        // Check for conflicts
        if (hasConflict(roomNum, checkIn, checkOut)) {
            System.out.println("[!] Room already booked during those dates."); return;
        }

        String resId = "RES" + (++reservationCounter);
        Reservation res = new Reservation(resId, custId, roomNum, checkIn, checkOut);
        res.computeBill(room.getRatePerNight());
        reservations.add(res);
        room.setStatus(Room.RoomStatus.RESERVED);

        System.out.println("\n[✓] Reservation Confirmed!");
        System.out.println("    Reservation ID : " + resId);
        System.out.println("    Room           : " + roomNum + " (" + room.getType() + ")");
        System.out.printf( "    Nights         : %d%n", res.getNights());
        System.out.printf( "    Total Bill     : PHP %.2f (incl. 12%% VAT)%n", res.getTotalBill());
    }

    private void cancelReservation() {
        System.out.println("\n--- CANCEL RESERVATION ---");
        System.out.print("Reservation ID: "); String resId = scanner.nextLine().trim();
        Reservation res = findReservation(resId);
        if (res == null) { System.out.println("[!] Reservation not found."); return; }
        if (!res.getStatus().equals("RESERVED")) {
            System.out.println("[!] Cannot cancel a " + res.getStatus() + " reservation."); return;
        }
        res.setStatus("CANCELLED");
        Room room = findRoom(res.getRoomNumber());
        if (room != null) room.setStatus(Room.RoomStatus.AVAILABLE);
        System.out.println("[✓] Reservation " + resId + " cancelled.");
    }

    private void checkIn() {
        System.out.println("\n--- CHECK IN ---");
        System.out.print("Reservation ID: "); String resId = scanner.nextLine().trim();
        Reservation res = findReservation(resId);
        if (res == null) { System.out.println("[!] Reservation not found."); return; }
        if (!res.getStatus().equals("RESERVED")) {
            System.out.println("[!] Status is: " + res.getStatus()); return;
        }
        res.setStatus("CHECKED_IN");
        Room room = findRoom(res.getRoomNumber());
        if (room != null) {
            room.setStatus(Room.RoomStatus.OCCUPIED);
            room.setCurrentGuestId(res.getCustomerId());
        }
        Customer c = findCustomer(res.getCustomerId());
        System.out.println("[✓] Check-in successful! Welcome, " + (c != null ? c.getName() : res.getCustomerId()));
        System.out.println("    Room " + res.getRoomNumber() + " | Until: " + res.getCheckOutDate());
    }

    private void checkOut() {
        System.out.println("\n--- CHECK OUT ---");
        System.out.print("Reservation ID: "); String resId = scanner.nextLine().trim();
        Reservation res = findReservation(resId);
        if (res == null) { System.out.println("[!] Reservation not found."); return; }
        if (!res.getStatus().equals("CHECKED_IN")) {
            System.out.println("[!] Guest is not checked in."); return;
        }
        res.setStatus("CHECKED_OUT");
        Room room = findRoom(res.getRoomNumber());
        if (room != null) {
            room.setStatus(Room.RoomStatus.AVAILABLE);
            room.setCurrentGuestId(null);
        }
        Customer c = findCustomer(res.getCustomerId());
        System.out.println("\n[✓] Check-Out Successful!");
        System.out.println("════════════════════════════════════");
        System.out.println("  Guest      : " + (c != null ? c.getName() : res.getCustomerId()));
        System.out.println("  Room       : " + res.getRoomNumber());
        System.out.println("  Check-In   : " + res.getCheckInDate());
        System.out.println("  Check-Out  : " + LocalDate.now());
        System.out.printf( "  TOTAL BILL : PHP %.2f%n", res.getTotalBill());
        System.out.println("════════════════════════════════════");
        System.out.println("  Thank you for staying with us!");
    }

    private void viewAllReservations() {
        System.out.println("\n--- ALL RESERVATIONS ---");
        if (reservations.isEmpty()) { System.out.println("No reservations found."); return; }
        for (Reservation r : reservations) System.out.println(r);
    }

    private void viewRooms() {
        System.out.println("\n--- AVAILABLE ROOMS ---");
        System.out.printf("%-6s %-14s %-16s %-12s%n", "Room#", "Type", "Rate/Night", "Status");
        System.out.println("-".repeat(55));
        rooms.stream().filter(Room::isAvailable).forEach(System.out::println);
    }

    private void exportReport() {
        StringBuilder sb = new StringBuilder();
        sb.append("HOTEL RESERVATION REPORT\n");
        sb.append("Generated: ").append(LocalDate.now()).append("\n");
        sb.append("=".repeat(80)).append("\n\n");
        sb.append("ROOM SUMMARY:\n");
        long available = rooms.stream().filter(Room::isAvailable).count();
        sb.append("Total Rooms: ").append(rooms.size()).append(" | Available: ").append(available)
          .append(" | Occupied: ").append(rooms.size() - available).append("\n\n");
        sb.append("RESERVATIONS:\n");
        reservations.forEach(r -> sb.append(r).append("\n"));
        double totalRevenue = reservations.stream()
                .filter(r -> r.getStatus().equals("CHECKED_OUT"))
                .mapToDouble(Reservation::getTotalBill).sum();
        sb.append("\nTotal Revenue (Checked-Out): PHP ").append(String.format("%.2f", totalRevenue)).append("\n");

        String filename = "hotel_report_" + LocalDate.now() + ".txt";
        try (PrintWriter pw = new PrintWriter(new FileWriter(filename))) {
            pw.print(sb);
            System.out.println("[✓] Report saved to " + filename);
        } catch (IOException e) {
            System.out.println("[!] Error: " + e.getMessage());
        }
    }

    private boolean hasConflict(int roomNum, LocalDate checkIn, LocalDate checkOut) {
        return reservations.stream()
                .filter(r -> r.getRoomNumber() == roomNum && !r.getStatus().equals("CANCELLED"))
                .anyMatch(r -> checkIn.isBefore(r.getCheckOutDate()) && checkOut.isAfter(r.getCheckInDate()));
    }

    private Room findRoom(int number) {
        return rooms.stream().filter(r -> r.getRoomNumber() == number).findFirst().orElse(null);
    }

    private Customer findCustomer(String id) {
        return customers.stream().filter(c -> c.getCustomerId().equalsIgnoreCase(id)).findFirst().orElse(null);
    }

    private Reservation findReservation(String id) {
        return reservations.stream().filter(r -> r.getReservationId().equalsIgnoreCase(id)).findFirst().orElse(null);
    }

    private LocalDate getDateInput(String prompt) {
        while (true) {
            System.out.print(prompt);
            try { return LocalDate.parse(scanner.nextLine().trim(), DATE_FMT); }
            catch (DateTimeParseException e) { System.out.println("[!] Format: yyyy-MM-dd"); }
        }
    }

    private int getIntInput(String prompt) {
        while (true) {
            System.out.print(prompt);
            try { return Integer.parseInt(scanner.nextLine().trim()); }
            catch (NumberFormatException e) { System.out.println("[!] Enter a valid number."); }
        }
    }

    private void initRooms() {
        int[] standards  = {101,102,103,104};
        int[] deluxes    = {201,202,203};
        int[] suites     = {301,302};
        int[] penthouses = {401};
        for (int n : standards)  rooms.add(new Room(n, Room.RoomType.STANDARD,  2500));
        for (int n : deluxes)    rooms.add(new Room(n, Room.RoomType.DELUXE,    4500));
        for (int n : suites)     rooms.add(new Room(n, Room.RoomType.SUITE,     8000));
        for (int n : penthouses) rooms.add(new Room(n, Room.RoomType.PENTHOUSE, 20000));
    }

    private void seedData() {
        customers.add(new Customer("CUST100", "Ace Dev", "acedevph@gmail.com", "09457720800"));
        customers.add(new Customer("CUST101", "Kishuru Hachwa", "kishuruhachwa@gmail.com", "09189876543"));
    }
}