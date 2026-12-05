# Railway Reservation System (Java + JDBC + MySQL)

A console-based railway ticket reservation system built with core Java and JDBC.
It supports train search, ticket booking with seat allocation, an automatic waiting list,
cancellation with waiting-list promotion, PNR status lookup and a refund workflow.
Every booking and cancellation runs inside a database transaction.

## Features
- **View and search trains** by source and destination
- **Book tickets:** a seat is `CONFIRMED` if available, otherwise the ticket joins the `WAITING` list
- **Cancel tickets:** the oldest waiting-list ticket for that train and date is promoted automatically and takes the freed seat
- **PNR status:** shows train, route, date, passenger, status, seat number or waiting-list position, and fare
- **Refunds:** cancelling a `CONFIRMED` ticket creates a `PENDING` refund for the train fare in the same transaction;
  you can check the refund status and process it (demo) to mark it `REFUNDED`. Waiting-list tickets get no refund.
- **Safe concurrency:** the train row is locked (`SELECT ... FOR UPDATE`), so two users cannot book the same seat
- **Input validation** with a custom `BookingException` (age 1-120, gender M/F/O, travel date not in the past)
- **No hard-coded credentials:** database settings come from environment variables

## Tech stack
Java 17+, JDBC, MySQL 8+ (InnoDB), MySQL Connector/J


## Database design
| Table | Purpose |
|---|---|
| `trains` | train number, name, route, departure time, total seats, fare |
| `tickets` | PNR (auto-increment), passenger details, travel date, status (`CONFIRMED` / `WAITING` / `CANCELLED`), seat number |
| `refunds` | one record per cancelled confirmed ticket: amount, status (`PENDING` / `REFUNDED`), requested and processed timestamps |

## Setup
1. Install **JDK 17+** and **MySQL 8+**.
2. Create the database, tables and sample data:
   ```bash
   mysql -u root -p < sql/schema.sql
   ```
3. Download the **MySQL Connector/J** jar from https://dev.mysql.com/downloads/connector/j/ (Platform Independent) and put it in the `lib/` folder.
4. Set your database credentials as environment variables (do not hard-code them):
   - Linux / macOS: `export DB_USER=root DB_PASS=yourpassword`
   - Windows (cmd): `set DB_USER=root` and `set DB_PASS=yourpassword`
   - Windows (PowerShell): `$env:DB_USER="root"; $env:DB_PASS="yourpassword"`
   - Optional: `DB_URL` (default `jdbc:mysql://localhost:3306/railway_db`)

## Compile and run
Linux / macOS:
```bash
javac -d out src/railway/*.java
java -cp "out:lib/*" railway.Main
```
Windows:
```bat
javac -d out src\railway\*.java
java -cp "out;lib\*" railway.Main
```

## Menu
```
1. View all trains
2. Search trains
3. Book ticket
4. Cancel ticket
5. View ticket (PNR status)
6. Check refund status
7. Process refund (Demo)
8. Exit
```

## Quick test of the waiting list and refund
Train **12004 (Demo Express)** has only 3 seats.
1. Choose **3** and book 4 tickets on train 12004 for the same future date. The first 3 are `CONFIRMED` (seats 1-3), the 4th is `WAITING`.
2. Choose **5** with the 4th PNR to see `WAITING - WL 1`.
3. Choose **4** and cancel one of the confirmed PNRs. The output shows a refund of Rs. 300 as `PENDING`, and the waiting ticket is promoted to `CONFIRMED` with the freed seat.
4. Choose **6** with the cancelled PNR to see the refund as `PENDING`, then **7** to process it, and **6** again to see `REFUNDED`.

## Notes
- Transactions: booking and cancellation each use a single connection with `autoCommit` off, and roll back on any error.
  Because the refund and the cancellation share the transaction, a failed refund also rolls back the cancellation.
- The DAO classes take a `Connection` as a parameter, so the service layer controls the transaction boundary.
- Seat numbers are assigned as the lowest free number for that train and date.

## Possible improvements
- Seat classes and fare by class, multi-passenger bookings
- Real payment gateway for refunds and a refund policy by cancellation time
- A REST API or GUI on top of `BookingService`
- Unit tests with a test database
