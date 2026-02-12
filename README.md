# Simple Hotel Booking System

This is a minimal Java Swing application demonstrating a simple hotel booking system for small hotels. It lets users view rooms, check availability, and book a room.

Features
- View list of rooms (ID, type, price, status, guest)
- Book a free room by entering guest name
- Check a selected room's availability
- Data stored in memory using an `ArrayList` while program runs

How to run
1. Open a terminal in this folder.
2. Compile:

```bash
javac *.java
```

3. Run:

```bash
java HotelBookingSystem
```

Notes
- This is an educational sample. Data is not persisted to disk.
- The UI prevents booking an already booked room and validates guest name input.
