# Hotel Reservation System
**Package:** `hotel` | **Main Class:** `HotelReservationSystem`

---

## Description
A hotel management system that handles room bookings, cancellations, guest check-in/check-out, and billing — complete with date validation and booking conflict detection.

---

## Features
- Register customers
- Check room availability by type
- Book rooms with check-in and check-out date validation
- Detect overlapping/conflicting bookings automatically
- Customer check-in and check-out
- Compute the total bill with 12% VAT
- Cancel reservations
- Export hotel report to a file

---

## File Structure
```
hotel/
├── Room.java                    ← Room entity (type, rate, status enums)
├── Customer.java                ← Customer details
├── Reservation.java             ← Booking record with date range and billing
└── HotelReservationSystem.java  ← Main class
```

---

## Room Types & Rates
| Type | Room Numbers | Rate per Night |
|------|-------------|---------------|
| Standard | 101–104 | PHP 2,500 |
| Deluxe | 201–203 | PHP 4,500 |
| Suite | 301–302 | PHP 8,000 |
| Penthouse | 401 | PHP 20,000 |

Billing = nights × rate per night + 12% VAT

---

## How to Compile & Run

**Step 1 — Create output folder**
```bash
mkdir -p out/hotel
```

**Step 2 — Compile**
```bash
javac -d out/hotel hotel/*.java
```

**Step 3 — Run**
```bash
java -cp out/hotel hotel.HotelReservationSystem
```

---

## Date Format
Always enter dates as: `yyyy-MM-dd`
```
Example: 2026-06-15
```

---

## Generated Files
| File | Description |
|------|-------------|
| `hotel_report_yyyy-MM-dd.txt` | Full hotel report with room summary and reservation list |

---

## Common Errors
| Error | Fix |
|-------|-----|
| `package hotel does not match` | Make sure files are inside a folder named exactly `hotel` |
| `Invalid date format` | Use `yyyy-MM-dd` format (e.g., `2026-06-15`) |
| `Room already booked` | Choose different dates or a different room number |
