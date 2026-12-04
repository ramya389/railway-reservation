
package railway;

import java.sql.*;
import java.util.Optional;

public class RefundDAO {

    public void createRefund(Connection c, long pnr, double amount)
            throws SQLException {

        String sql = """
            INSERT INTO refunds (pnr, refund_amount, refund_status)
            VALUES (?, ?, 'PENDING')
            """;

        try (PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setLong(1, pnr);
            ps.setDouble(2, amount);
            ps.executeUpdate();
        }
    }

    public Optional<String> findRefund(Connection c, long pnr)
            throws SQLException {

        String sql = """
            SELECT refund_amount, refund_status, requested_at, processed_at
            FROM refunds
            WHERE pnr = ?
            """;

        try (PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setLong(1, pnr);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(
                        "PNR: " + pnr +
                        "\nRefund Amount: Rs. " + rs.getBigDecimal("refund_amount") +
                        "\nRefund Status: " + rs.getString("refund_status") +
                        "\nRequested At: " + rs.getTimestamp("requested_at") +
                        "\nProcessed At: " + rs.getTimestamp("processed_at")
                    );
                }
            }
        }

        return Optional.empty();
    }

    public void processRefund(Connection c, long pnr)
            throws SQLException {

        String sql = """
            UPDATE refunds
            SET refund_status = 'REFUNDED',
                processed_at = CURRENT_TIMESTAMP
            WHERE pnr = ? AND refund_status = 'PENDING'
            """;

        try (PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setLong(1, pnr);

            if (ps.executeUpdate() == 0) {
                throw new SQLException(
                    "No pending refund found for PNR " + pnr
                );
            }
        }
    }
}
