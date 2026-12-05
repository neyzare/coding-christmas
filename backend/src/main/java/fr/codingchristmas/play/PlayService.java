package fr.codingchristmas.play;

import fr.codingchristmas.calendar.UnlockService;
import fr.codingchristmas.config.ChristmasProperties;
import fr.codingchristmas.puzzle.PuzzleGenerator;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.math.BigInteger;
import java.nio.ByteBuffer;
import java.nio.charset.StandardCharsets;
import java.security.GeneralSecurityException;
import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
public class PlayService {

    public enum Hint { TOO_HIGH, TOO_LOW }

    public record AnswerResult(boolean correct, Hint hint, long retryAfterSeconds) {
    }

    public static class TooSoonException extends RuntimeException {
        public final long retryAfterSeconds;

        TooSoonException(long retryAfterSeconds) {
            super(null, null, false, false);
            this.retryAfterSeconds = retryAfterSeconds;
        }
    }

    /** Délais après la 1re, la 2e, puis la 3e mauvaise réponse et les suivantes. */
    private static final Duration[] DELAYS = {Duration.ofMinutes(1), Duration.ofMinutes(2), Duration.ofMinutes(5)};

    private final Map<Integer, PuzzleGenerator> puzzles;
    private final PlayerDayRepository repo;
    private final UnlockService unlock;
    private final Clock clock;
    private final String seedSecret;

    PlayService(List<PuzzleGenerator> puzzles, PlayerDayRepository repo, UnlockService unlock,
                Clock clock, ChristmasProperties props) {
        this.puzzles = puzzles.stream().collect(Collectors.toMap(PuzzleGenerator::day, Function.identity()));
        this.repo = repo;
        this.unlock = unlock;
        this.clock = clock;
        this.seedSecret = props.seedSecret();
    }

    public Optional<PlayerDay> find(long userId, int day) {
        return repo.findById(new PlayerDay.Key(userId, day));
    }

    public List<PlayerDay> findAll(long userId) {
        return repo.findByIdUserId(userId);
    }

    @Transactional
    public String input(long userId, int day) {
        unlock.requireUnlocked(day);
        ensureExists(userId, day);
        return repo.findById(new PlayerDay.Key(userId, day)).orElseThrow().input;
    }

    @Transactional
    public AnswerResult submit(long userId, int day, int part, String answer) {
        unlock.requireUnlocked(day);
        PlayerDay.Key key = new PlayerDay.Key(userId, day);
        ensureExists(userId, day);
        PlayerDay pd = repo.findForUpdate(key);
        Instant now = clock.instant();

        if (part == 2 && pd.part1At == null) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Il faut d'abord résoudre la première partie.");
        }
        if ((part == 1 ? pd.part1At : pd.part2At) != null) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Cette partie est déjà résolue.");
        }
        if (pd.lockedUntil != null && now.isBefore(pd.lockedUntil)) {
            throw new TooSoonException(secondsUntil(now, pd.lockedUntil));
        }

        String given = answer.trim();
        String expected = part == 1 ? pd.answer1 : pd.answer2;
        if (given.equals(expected)) {
            if (part == 1) pd.part1At = now;
            else pd.part2At = now;
            pd.wrongCount = 0;
            pd.lockedUntil = null;
            return new AnswerResult(true, null, 0);
        }

        pd.wrongCount++;
        pd.lockedUntil = now.plus(DELAYS[Math.min(pd.wrongCount, DELAYS.length) - 1]);
        return new AnswerResult(false, hint(given, expected), secondsUntil(now, pd.lockedUntil));
    }

    static Hint hint(String given, String expected) {
        try {
            int cmp = new BigInteger(given).compareTo(new BigInteger(expected));
            return cmp > 0 ? Hint.TOO_HIGH : Hint.TOO_LOW;
        } catch (NumberFormatException e) {
            return null; // réponse non numérique : pas d'indice
        }
    }

    /**
     * Génère l'input du joueur à sa première demande. INSERT ... ON CONFLICT DO NOTHING : si deux requêtes
     * arrivent en même temps, la seconde ne fait rien au lieu de heurter la clé primaire. Aucune entité n'est
     * chargée ici, donc la lecture qui suit (verrouillée ou non) vient bien de la base.
     */
    private void ensureExists(long userId, int day) {
        if (repo.existsById(new PlayerDay.Key(userId, day))) return;
        PuzzleGenerator gen = puzzles.get(day);
        if (gen == null) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Cette énigme n'est pas encore écrite.");
        }
        String input = gen.generateInput(seed(userId, day));
        repo.insertIfAbsent(userId, day, input, gen.solvePart1(input), gen.solvePart2(input));
    }

    /** Seed dérivée d'un secret serveur : impossible de recalculer l'input d'un autre joueur. */
    long seed(long userId, int day) {
        try {
            Mac mac = Mac.getInstance("HmacSHA256");
            mac.init(new SecretKeySpec(seedSecret.getBytes(StandardCharsets.UTF_8), "HmacSHA256"));
            return ByteBuffer.wrap(mac.doFinal((userId + ":" + day).getBytes(StandardCharsets.UTF_8))).getLong();
        } catch (GeneralSecurityException e) {
            throw new IllegalStateException(e);
        }
    }

    private static long secondsUntil(Instant now, Instant t) {
        return Math.max(1, (Duration.between(now, t).toMillis() + 999) / 1000);
    }
}
