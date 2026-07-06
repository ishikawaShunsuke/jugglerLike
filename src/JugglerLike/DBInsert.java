package JugglerLike;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.SQLException;

public class DBInsert {

    public static void main(String[] args) {
        try {
            Class.forName("org.sqlite.JDBC");
        } catch (ClassNotFoundException e) {
            e.printStackTrace();
            return;
        }

        String dbPath = new java.io.File("juggler.db").getAbsolutePath();
        System.out.println("Using DB: " + dbPath);

        try (Connection conn = DriverManager.getConnection("jdbc:sqlite:" + dbPath)) {
            conn.setAutoCommit(false);

            String createHistorySql = "CREATE TABLE IF NOT EXISTS juggler_history ("
                    + "game_no INTEGER PRIMARY KEY, "
                    + "result TEXT NOT NULL, "
                    + "total_games INTEGER, "
                    + "games_since_last_hit INTEGER)";

            try (PreparedStatement pstmt = conn.prepareStatement(createHistorySql)) {
                pstmt.executeUpdate();
            }

            String insertSql = "INSERT INTO juggler_history (result, total_games, games_since_last_hit) VALUES (?, ?, ?)";
            try (PreparedStatement pstmt = conn.prepareStatement(insertSql)) {
                pstmt.setString(1, "SINGLE_INSERT");
                pstmt.setInt(2, 1);
                pstmt.setInt(3, 0);
                pstmt.executeUpdate();
            }

            conn.commit();
            System.out.println("Inserted one record into juggler_history (game_no=1).");

        } catch (SQLException e) {
            System.err.println("DB error:");
            e.printStackTrace();
        }
    }
}
