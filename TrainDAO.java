package railway;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class TrainDAO {
    private static final String COLS =
        "train_no, train_name, source, destination, departure_time, total_seats, fare";

    private Train map(ResultSet rs) throws SQLException {
        return new Train(rs.getInt("train_no"), rs.getString("train_name"),
                rs.getString("source"), rs.getString("destination"),
                rs.getString("departure_time"), rs.getInt("total_seats"), rs.getDouble("fare"));
    }

    public List<Train> findAll() throws SQLException {
        String sql = "SELECT " + COLS + " FROM trains ORDER BY train_no";
        List<Train> list = new ArrayList<>();
        try (Connection c = DBConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) list.add(map(rs));
        }
        return list;
    }

    public List<Train> search(String source, String destination) throws SQLException {
        String sql = "SELECT " + COLS + " FROM trains WHERE LOWER(source) LIKE ? AND LOWER(destination) LIKE ?";
        List<Train> list = new ArrayList<>();
        try (Connection c = DBConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, "%" + source.toLowerCase() + "%");
            ps.setString(2, "%" + destination.toLowerCase() + "%");
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) list.add(map(rs));
            }
        }
        return list;
    }

    public Optional<Train> findById(Connection c, int trainNo) throws SQLException {
        return fetch(c, "SELECT " + COLS + " FROM trains WHERE train_no = ?", trainNo);
    }

    /** Locks the train row until commit/rollback so two users cannot grab the same seat. */
    public Optional<Train> lockById(Connection c, int trainNo) throws SQLException {
        return fetch(c, "SELECT " + COLS + " FROM trains WHERE train_no = ? FOR UPDATE", trainNo);
    }

    private Optional<Train> fetch(Connection c, String sql, int trainNo) throws SQLException {
        try (PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, trainNo);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? Optional.of(map(rs)) : Optional.empty();
            }
        }
    }
}
