package railway;

import java.sql.Connection;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

/** Business logic. Each booking/cancellation runs in one database transaction. */
public class BookingService {
    private final TrainDAO trainDAO = new TrainDAO();
    private final TicketDAO ticketDAO = new TicketDAO();
    private final RefundDAO refundDAO = new RefundDAO();

    public List<Train> allTrains() throws BookingException {
        try { return trainDAO.findAll(); }
        catch (SQLException e) { throw new BookingException("Database error: " + e.getMessage(), e); }
    }

    public List<Train> searchTrains(String source, String destination) throws BookingException {
        try { return trainDAO.search(source, destination); }
        catch (SQLException e) { throw new BookingException("Database error: " + e.getMessage(), e); }
    }

    public Ticket book(int trainNo, String name, int age, String gender, LocalDate date) throws BookingException {
        if (name == null || name.isBlank()) throw new BookingException("Passenger name is required.");
        if (age < 1 || age > 120) throw new BookingException("Age must be between 1 and 120.");
        String g = gender == null ? "" : gender.trim().toUpperCase();
        if (!g.matches("[MFO]")) throw new BookingException("Gender must be M, F or O.");
        if (date == null || date.isBefore(LocalDate.now())) throw new BookingException("Travel date cannot be in the past.");

        try (Connection c = DBConnection.getConnection()) {
            c.setAutoCommit(false);
            try {
                Train train = trainDAO.lockById(c, trainNo)
                        .orElseThrow(() -> new BookingException("Train " + trainNo + " does not exist."));

                List<Integer> taken = ticketDAO.takenSeats(c, trainNo, date);
                String status;
                Integer seat = null;
                if (taken.size() < train.totalSeats()) {
                    status = "CONFIRMED";
                    seat = firstFreeSeat(taken);
                } else {
                    status = "WAITING";
                }

                Ticket draft = new Ticket(0, trainNo, name.trim(), age, g, date, status, seat);
                long pnr = ticketDAO.insert(c, draft);
                c.commit();
                return new Ticket(pnr, trainNo, draft.passengerName(), age, g, date, status, seat);
            } catch (BookingException | SQLException e) {
                c.rollback();
                throw e;
            }
        } catch (SQLException e) {
            throw new BookingException("Database error: " + e.getMessage(), e);
        }
    }

    public String cancel(long pnr) throws BookingException {
        try (Connection c = DBConnection.getConnection()) {
            c.setAutoCommit(false);

            try {
                Ticket probe = ticketDAO.findByPnr(c, pnr)
                        .orElseThrow(() ->
                            new BookingException("No ticket found for PNR " + pnr));

                Train train = trainDAO.lockById(c, probe.trainNo())
                        .orElseThrow(() ->
                            new BookingException("Train not found."));

                Ticket t = ticketDAO.findByPnr(c, pnr).orElseThrow();

                if ("CANCELLED".equals(t.status())) {
                    throw new BookingException("Ticket is already cancelled.");
                }

                // Generate a refund for confirmed tickets in the same transaction.
                if ("CONFIRMED".equals(t.status())) {
                    refundDAO.createRefund(c, pnr, train.fare());
                }

                ticketDAO.updateStatus(c, pnr, "CANCELLED", null);

                String msg = "Ticket " + pnr + " cancelled.";

                if ("CONFIRMED".equals(t.status())) {
                    msg += " Refund of Rs. " + train.fare()
                         + " initiated. Refund status: PENDING.";

                    Optional<Ticket> next =
                            ticketDAO.firstWaiting(c, t.trainNo(), t.travelDate());

                    if (next.isPresent()) {
                        ticketDAO.updateStatus(
                            c, next.get().pnr(), "CONFIRMED", t.seatNo()
                        );

                        msg += " Waiting-list PNR " + next.get().pnr()
                             + " promoted to CONFIRMED (seat "
                             + t.seatNo() + ").";
                    }
                } else {
                    msg += " No refund generated for a waiting-list ticket.";
                }

                c.commit();
                return msg;

            } catch (BookingException | SQLException e) {
                c.rollback();
                throw e;
            }

        } catch (SQLException e) {
            throw new BookingException("Database error: " + e.getMessage(), e);
        }
    }

    /** Returns the ticket plus its waiting-list position (0 if not waiting). */
    public Ticket getTicket(long pnr) throws BookingException {
        try (Connection c = DBConnection.getConnection()) {
            return ticketDAO.findByPnr(c, pnr)
                    .orElseThrow(() -> new BookingException("No ticket found for PNR " + pnr));
        } catch (SQLException e) {
            throw new BookingException("Database error: " + e.getMessage(), e);
        }
    }

    public String getRefundStatus(long pnr) throws BookingException {
        try (Connection c = DBConnection.getConnection()) {
            return refundDAO.findRefund(c, pnr)
                    .orElseThrow(() ->
                        new BookingException("No refund record found for PNR " + pnr));
        } catch (SQLException e) {
            throw new BookingException("Database error: " + e.getMessage(), e);
        }
    }

    public String processRefund(long pnr) throws BookingException {
        try (Connection c = DBConnection.getConnection()) {
            refundDAO.processRefund(c, pnr);
            return "Refund successfully processed for PNR " + pnr;
        } catch (SQLException e) {
            throw new BookingException("Refund processing failed: " + e.getMessage(), e);
        }
    }

    public int waitingPosition(Ticket t) throws BookingException {
        if (!"WAITING".equals(t.status())) return 0;
        try (Connection c = DBConnection.getConnection()) {
            return ticketDAO.waitingPosition(c, t);
        } catch (SQLException e) {
            throw new BookingException("Database error: " + e.getMessage(), e);
        }
    }

    public Train getTrain(int trainNo) throws BookingException {
        try (Connection c = DBConnection.getConnection()) {
            return trainDAO.findById(c, trainNo)
                    .orElseThrow(() -> new BookingException("Train " + trainNo + " does not exist."));
        } catch (SQLException e) {
            throw new BookingException("Database error: " + e.getMessage(), e);
        }
    }

    private int firstFreeSeat(List<Integer> taken) {
        int seat = 1;
        while (taken.contains(seat)) seat++;
        return seat;
    }
}
