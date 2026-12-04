package railway;

import java.time.LocalDate;

public record Ticket(long pnr, int trainNo, String passengerName, int age, String gender,
                     LocalDate travelDate, String status, Integer seatNo) {}
