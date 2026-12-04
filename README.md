# Railway Reservation System

A Java-based railway reservation application developed using Java, JDBC, and MySQL.

## Features

- View all available trains
- Search trains by source and destination
- Book railway tickets
- Automatic seat allocation
- PNR generation
- Waiting-list management
- Cancel confirmed and waiting-list tickets
- Automatic waiting-list promotion after cancellation
- Refund status tracking
- Demo refund processing

## Technologies Used

- Java 21
- MySQL 8.2
- JDBC
- VS Code
- MySQL Connector/J

## Database

The application uses MySQL with the following tables:

- trains
- tickets
- refunds

## How to Run

1. Install JDK 21 and MySQL.
2. Create the database by executing `schema.sql` in MySQL Workbench.
3. Configure your database connection.
4. Compile the Java files:

   javac -cp "lib/mysql-connector-j-26.10.0.jar" -d out src/railway/*.java

5. Run the application:

   java -cp "out;lib/mysql-connector-j-26.10.0.jar" railway.Main
