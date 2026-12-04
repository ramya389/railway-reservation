package railway;

import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/** All methods take a Connection so the service layer controls the transaction. */
public class TicketDAO {
    private static final String COLS =
        "pnr, train_no, passenger_name, age, gender, travel_date, status, seat_no";

    private Ticket map(ResultSet rs) throws SQLException {
        int seat = rs.getInt("seat_no");
        Integer seatNo = rs.wasNull() ? null : seat;
        return new Ticket(rs.getLong("pnr"), rs.getInt("train_no"), rs.getString("passenger_name"),
                rs.getInt("age"), rs.getString("gender"), rs.getDate("travel_date").toLocalDate(),
                rs.getString("status"), seatNo);
    }

    public List<Integer> takenSeats(Connection c, int trainNo, LocalDate date) throws SQLException {
        String sql = "SELECT seat_no FROM tickets WHERE train_no = ? AND travel_date = ? AND status = 'CONFIRMED'";
        List<Integer> seats = new ArrayList<>();
        try (PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, trainNo);
            ps.setDate(2, Date.valueOf(date));
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) seats.add(rs.getInt(1));
            }
        }
        return seats;
    }

    public long insert(Connection c, Ticket t) throws SQLException {
        String sql = "INSERT INTO tickets (train_no, passenger_name, age, gender, travel_date, status, seat_no) "
                   + "VALUES (?, ?, ?, ?, ?, ?, ?)";
        try (PreparedStatement ps = c.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1, t.trainNo());
            ps.setString(2, t.passengerName());
            ps.setInt(3, t.age());
            ps.setString(4, t.gender());
            ps.setDate(5, Date.valueOf(t.travelDate()));
            ps.setString(6, t.status());
            if (t.seatNo() == null) ps.setNull(7, Types.INTEGER); else ps.setInt(7, t.seatNo());
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) return keys.getLong(1);
            }
        }
        throw new SQLException("Could not generate PNR");
    }

    public Optional<Ticket> findByPnr(Connection c, long pnr) throws SQLException {
        try (PreparedStatement ps = c.prepareStatement("SELECT " + COLS + " FROM tickets WHERE pnr = ?")) {
            ps.setLong(1, pnr);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? Optional.of(map(rs)) : Optional.empty();
            }
        }
    }

    public void updateStatus(Connection c, long pnr, String status, Integer seatNo) throws SQLException {
        try (PreparedStatement ps = c.prepareStatement("UPDATE tickets SET status = ?, seat_no = ? WHERE pnr = ?")) {
            ps.setString(1, status);
            if (seatNo == null) ps.setNull(2, Types.INTEGER); else ps.setInt(2, seatNo);
            ps.setLong(3, pnr);
            ps.executeUpdate();
        }
    }

    /** Oldest waiting-list ticket for this train and date (first come, first served). */
    public Optional<Ticket> firstWaiting(Connection c, int trainNo, LocalDate date) throws SQLException {
        String sql = "SELECT " + COLS + " FROM tickets WHERE train_no = ? AND travel_date = ? "
                   + "AND status = 'WAITING' ORDER BY pnr LIMIT 1";
        try (PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, trainNo);
            ps.setDate(2, Date.valueOf(date));
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? Optional.of(map(rs)) : Optional.empty();
            }
        }
    }

    public int waitingPosition(Connection c, Ticket t) throws SQLException {
        String sql = "SELECT COUNT(*) FROM tickets WHERE train_no = ? AND travel_date = ? "
                   + "AND status = 'WAITING' AND pnr <= ?";
        try (PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, t.trainNo());
            ps.setDate(2, Date.valueOf(t.travelDate()));
            ps.setLong(3, t.pnr());
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getInt(1) : 0;
            }
        }
    }
}
