# CodeAlpha Hotel Reservation System

A console-based Java hotel reservation application built using object-oriented programming and file handling.

## Features
- View the hotel room catalogue: Standard, Deluxe and Suite.
- Search available rooms by category and date range.
- Book rooms with customer details and a unique booking ID.
- Calculate stay duration and total room charges automatically.
- Simulated Cash, UPI and Card payment choices.
- View booking details using the booking ID.
- Cancel confirmed reservations.
- View booking history and a booking/revenue summary.
- Persist booking records in `data/bookings.txt`.
- Validate dates, phone numbers, room selections and menu inputs.
- Prevent overlapping confirmed reservations for the same room.

## Requirements
- Java 8 or newer.
- PowerShell / Command Prompt / terminal.

## Run
From the project root:

```powershell
javac -encoding UTF-8 -d out src\*.java
java -cp out Main
```

On macOS/Linux:

```bash
javac -encoding UTF-8 -d out src/*.java
java -cp out Main
```

## Data storage
Booking records are stored locally in `data/bookings.txt`. Keep this file with the project to retain booking history.

## Important
This is an educational internship project. Payments are simulations only; no real payment gateway, bank, card, UPI service, or refund is connected. The application is a single-user local console program and does not provide production-grade authentication or concurrent multi-user booking control.
