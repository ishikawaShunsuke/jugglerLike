package JugglerLike;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.io.File;
import java.util.Random;

public class JugglerLike {

    private static final int TABLE_SIZE = 65536;
    private static final Random rand = new Random();

    // 設定値（SQLiteから読み込む）
    private static double BIG_PROB;
    private static double REG_PROB;
    private static double CHERRY_PROB;
    private static double BELL_PROB;

    // 乱数テーブル領域
    private static int bigEnd;
    private static int regEnd;
    private static int cherryEnd;
    private static int bellEnd;

    // 内部状態
    private static int totalGames = 0;
    private static int gamesSinceLastHit = 0;
    private static boolean tableInitialized = false;

    // SQLite 接続
    private static Connection connect() throws SQLException {
        try {
            Class.forName("org.sqlite.JDBC");
        } catch (ClassNotFoundException e) {
            e.printStackTrace();
        }
        // Use an absolute path so the DB file is created/used in the project directory
        String dbPath = new File("juggler.db").getAbsolutePath();
        System.out.println("Using DB: " + dbPath);
        Connection conn = DriverManager.getConnection("jdbc:sqlite:" + dbPath);
        // オートコミットを無効化して、明示的にコミットを制御
        conn.setAutoCommit(false);
        return conn;
    }

    // 設定読み込み
    private static void loadSetting(int setting) {
        String sql = "SELECT big_prob, reg_prob, cherry_prob, bell_prob FROM juggler_setting WHERE setting = ?";

        try (Connection conn = connect();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, setting);
            ResultSet rs = pstmt.executeQuery();

            if (rs.next()) {
                BIG_PROB = rs.getDouble("big_prob");
                REG_PROB = rs.getDouble("reg_prob");
                CHERRY_PROB = rs.getDouble("cherry_prob");
                BELL_PROB = rs.getDouble("bell_prob");
            } else {
                // デフォルト値を設定
                BIG_PROB = 0.01;
                REG_PROB = 0.05;
                CHERRY_PROB = 0.1;
                BELL_PROB = 0.2;
            }

        } catch (SQLException e) {
            // テーブルが存在しない場合はデフォルト値を設定
            BIG_PROB = 0.01;
            REG_PROB = 0.05;
            CHERRY_PROB = 0.1;
            BELL_PROB = 0.2;
        }
    }

    // 乱数テーブル構築
    private static void buildTable() {
        bigEnd = (int)(TABLE_SIZE * BIG_PROB);
        regEnd = bigEnd + (int)(TABLE_SIZE * REG_PROB);
        cherryEnd = regEnd + (int)(TABLE_SIZE * CHERRY_PROB);
        bellEnd = cherryEnd + (int)(TABLE_SIZE * BELL_PROB);

        System.out.println("乱数テーブル構築完了");
        System.out.println("BIG: 0〜" + bigEnd);
        System.out.println("REG: " + bigEnd + "〜" + regEnd);
        System.out.println("CHERRY: " + regEnd + "〜" + cherryEnd);
        System.out.println("BELL: " + cherryEnd + "〜" + bellEnd);
    }

    // 抽選
    private static String play() {
        int r = rand.nextInt(TABLE_SIZE);

        if (r < bigEnd) return "BIG";
        if (r < regEnd) return "REG";
        if (r < cherryEnd) return "CHERRY";
        if (r < bellEnd) return "BELL";

        return "NONE";
    }

    // テーブル存在確認・作成
    private static void ensureTableExists(Connection conn) throws SQLException {
        // Create history table if it doesn't exist (do NOT drop existing data)
        // Use AUTOINCREMENT for game_no so callers don't need to manage unique keys
        String createHistorySql = "CREATE TABLE IF NOT EXISTS juggler_history ("
                + "game_no INTEGER PRIMARY KEY AUTOINCREMENT, "
                + "result TEXT NOT NULL, "
                + "total_games INTEGER, "
                + "games_since_last_hit INTEGER)";

        try (PreparedStatement pstmt = conn.prepareStatement(createHistorySql)) {
            pstmt.executeUpdate();
            conn.commit();
            System.out.println("テーブル juggler_history を確認/作成しました (game_no: AUTOINCREMENT)");
        }

        // NOTE: per request, do NOT create or modify juggler_setting here. loadSetting()
        // will fallback to defaults if the table is missing; we avoid touching that table.
    }

    // 保存
    // game_no is assigned by SQLite (AUTOINCREMENT). Do not provide game_no here.
    private static void saveResult(String result, int totalGames, int gamesSinceLastHit) {
        String sql = "INSERT INTO juggler_history (result, total_games, games_since_last_hit) VALUES (?, ?, ?)";

        try (Connection conn = connect()) {
            // テーブルの存在を確認・作成（初回のみ）
            if (!tableInitialized) {
                ensureTableExists(conn);
                tableInitialized = true;
            }

            try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
                pstmt.setString(1, result);
                pstmt.setInt(2, totalGames);
                pstmt.setInt(3, gamesSinceLastHit);

                pstmt.executeUpdate();
                //conn.commit();
            }

        } catch (SQLException e) {
            System.err.println("エラー: 結果を保存できませんでした");
            System.err.println("詳細: " + e.getMessage());
            e.printStackTrace();
        }
    }

    public static void main(String[] args) {

        // 設定6を読み込む
        loadSetting(6);

        // 乱数テーブル構築
        buildTable();

        // nゲーム回す
        for (int i = 1; i <= 100; i++) {

            totalGames++;
            gamesSinceLastHit++;

            String result = play();

            System.out.printf("%2d 回転目 → %s | 累計:%d | 前回当たりから:%d%n",
                    i, result, totalGames, gamesSinceLastHit);

            if (result.equals("BIG") || result.equals("REG")) {
                gamesSinceLastHit = 0;
            }

            // let DB assign game_no automatically
            saveResult(result, totalGames, gamesSinceLastHit);
        }
    }
}
