package JugglerLike;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class CheckDatabase {

    private static Connection connect() throws SQLException {
        try {
            Class.forName("org.sqlite.JDBC");
        } catch (ClassNotFoundException e) {
            e.printStackTrace();
        }
        return DriverManager.getConnection("jdbc:sqlite:juggler.db");
    }

    public static void main(String[] args) {
        String sql = "SELECT COUNT(*) as cnt FROM juggler_history";

        try (Connection conn = connect();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            ResultSet rs = pstmt.executeQuery();

            if (rs.next()) {
                int count = rs.getInt("cnt");
                System.out.println("juggler_history テーブルのレコード数: " + count);

                if (count > 0) {
                    System.out.println("\n最初の10件:");
                    String selectSql = "SELECT game_no, result, total_games, games_since_last_hit FROM juggler_history LIMIT 10";
                    try (PreparedStatement selectStmt = conn.prepareStatement(selectSql)) {
                        ResultSet selectRs = selectStmt.executeQuery();
                        while (selectRs.next()) {
                            System.out.printf("game_no=%d, result=%s, total_games=%d, games_since_last_hit=%d%n",
                                    selectRs.getInt("game_no"),
                                    selectRs.getString("result"),
                                    selectRs.getInt("total_games"),
                                    selectRs.getInt("games_since_last_hit"));
                        }
                    }
                }
            }

        } catch (SQLException e) {
            System.err.println("エラーが発生しました: " + e.getMessage());
            e.printStackTrace();
        }
    }
}
