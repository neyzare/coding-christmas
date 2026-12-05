package fr.codingchristmas.leaderboard;

import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import java.time.Instant;
import java.util.List;

@RestController
public class LeaderboardController {

    public record Row(String username, int stars, Instant lastStarAt) {
    }

    public record Me(String username, int stars) {
    }

    // part2_at est toujours postérieur à part1_at : COALESCE donne la dernière étoile du jour
    private static final String LEADERBOARD = """
            SELECT u.username, COUNT(p.part1_at) + COUNT(p.part2_at) AS stars,
                   MAX(COALESCE(p.part2_at, p.part1_at)) AS last_star
            FROM app_user u JOIN player_day p ON p.user_id = u.id
            GROUP BY u.id, u.username
            HAVING COUNT(p.part1_at) > 0
            ORDER BY stars DESC, last_star ASC
            LIMIT 100
            """;

    private final JdbcClient jdbc;

    LeaderboardController(JdbcClient jdbc) {
        this.jdbc = jdbc;
    }

    @GetMapping("/api/leaderboard")
    List<Row> leaderboard() {
        return jdbc.sql(LEADERBOARD).query((rs, i) -> new Row(
                rs.getString("username"), rs.getInt("stars"), rs.getTimestamp("last_star").toInstant())).list();
    }

    @GetMapping("/api/me")
    Me me(@AuthenticationPrincipal Jwt jwt) {
        int stars = jdbc.sql("SELECT COUNT(part1_at) + COUNT(part2_at) FROM player_day WHERE user_id = ?")
                .param(Long.parseLong(jwt.getSubject())).query(Integer.class).single();
        return new Me(jwt.getClaimAsString("name"), stars);
    }
}
