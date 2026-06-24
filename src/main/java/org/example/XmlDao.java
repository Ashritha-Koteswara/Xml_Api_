package org.example;

import java.sql.*;

public class XmlDao {

    public boolean isDuplicate(Connection connection, String newsItemId) throws SQLException {
        String sql = "SELECT COUNT(*) FROM data WHERE news_item_id = ?";

        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setString(1, newsItemId);

            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() && rs.getInt(1) > 0;
            }
        }
    }
    public long insertData(Connection connection, String dateAndTime, String dateId, String newsItemId) throws SQLException {

        String sql = "INSERT INTO data (date_and_time, date_id, news_item_id) VALUES (?, ?, ?)";

        try (PreparedStatement ps =
                     connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            ps.setString(1, dateAndTime);

            if (dateId != null && !dateId.isEmpty()) {
                ps.setLong(2, Long.parseLong(dateId));
            } else {
                ps.setNull(2, Types.BIGINT);
            }

            ps.setString(3, newsItemId);

            ps.executeUpdate();

            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) {
                    return rs.getLong(1);
                }
            }
        }

        return 0;
    }
}