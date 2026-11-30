package rushhour.persistence;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.LinkedHashMap;
import java.util.Map;

public class HighScoreRepository {

    private static final Logger LOGGER = LoggerFactory.getLogger(HighScoreRepository.class);
    private final String jdbcUrl;

    public HighScoreRepository() {
        this("jdbc:sqlite:rushhour_scores.db");
    }

    public HighScoreRepository(String jdbcUrl) {
        this.jdbcUrl = jdbcUrl;
        initDatabase();
    }

    private void initDatabase() {
        String sql = """
                CREATE TABLE IF NOT EXISTS high_scores (
                    player_name TEXT PRIMARY KEY,
                    wins INTEGER NOT NULL
                )
                """;
        try (Connection conn = DriverManager.getConnection(jdbcUrl);
             Statement stmt = conn.createStatement()) {
            stmt.execute(sql);
        } catch (SQLException e) {
            LOGGER.error("Hiba az adatbázis inicializálásakor", e);
        }
    }

    public void recordWin(String playerName) {
        if (playerName == null || playerName.isBlank()) {
            throw new IllegalArgumentException("A játékos neve nem lehet üres.");
        }
        String sql = """
                INSERT INTO high_scores (player_name, wins)
                VALUES (?, 1)
                ON CONFLICT(player_name) DO UPDATE SET wins = wins + 1
                """;
        try (Connection conn = DriverManager.getConnection(jdbcUrl);
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, playerName);
            pstmt.executeUpdate();
            LOGGER.info("Győzelem rögzítve az adatbázisban: {}", playerName);
        } catch (SQLException e) {
            LOGGER.error("Hiba a győzelem mentésekor: {}", playerName, e);
        }
    }

    public Map<String, Integer> getTopScores() {
        Map<String, Integer> scores = new LinkedHashMap<>();
        String sql = "SELECT player_name, wins FROM high_scores ORDER BY wins DESC, player_name ASC";
        try (Connection conn = DriverManager.getConnection(jdbcUrl);
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                scores.put(rs.getString("player_name"), rs.getInt("wins"));
            }
        } catch (SQLException e) {
            LOGGER.error("Hiba a toplista lekérdezésekor", e);
        }
        return scores;
    }
}