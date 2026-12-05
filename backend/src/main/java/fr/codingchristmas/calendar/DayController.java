package fr.codingchristmas.calendar;

import fr.codingchristmas.play.PlayService;
import fr.codingchristmas.play.PlayService.AnswerResult;
import fr.codingchristmas.play.PlayService.TooSoonException;
import fr.codingchristmas.play.PlayerDay;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;
import java.util.stream.IntStream;

@RestController
@RequestMapping("/api/days")
public class DayController {

    public record DaySummary(int day, boolean unlocked, Instant unlockAt, int stars) {
    }

    /** part2, answer1, answer2 et retryAfterSeconds sont null tant qu'ils n'ont pas lieu d'être. */
    public record DayView(int day, String story, String part1, String part2, int stars,
                          String answer1, String answer2, Long retryAfterSeconds) {
    }

    public record AnswerRequest(@Min(1) @Max(2) int part, @NotBlank @Size(max = 200) String answer) {
    }

    private final UnlockService unlock;
    private final PuzzleContentService content;
    private final PlayService play;
    private final Clock clock;

    DayController(UnlockService unlock, PuzzleContentService content, PlayService play, Clock clock) {
        this.unlock = unlock;
        this.content = content;
        this.play = play;
        this.clock = clock;
    }

    @GetMapping
    List<DaySummary> calendar(@AuthenticationPrincipal Jwt jwt) {
        Map<Integer, PlayerDay> mine = jwt == null ? Map.of()
                : play.findAll(userId(jwt)).stream().collect(Collectors.toMap(p -> p.id.day(), Function.identity()));
        return IntStream.rangeClosed(1, 24).mapToObj(d -> new DaySummary(
                d, unlock.isUnlocked(d), unlock.unlockAt(d),
                mine.containsKey(d) ? mine.get(d).stars() : 0)).toList();
    }

    @GetMapping("/{day}")
    DayView day(@PathVariable int day, @AuthenticationPrincipal Jwt jwt) {
        unlock.requireUnlocked(day);
        PlayerDay pd = jwt == null ? null : play.find(userId(jwt), day).orElse(null);
        boolean p1 = pd != null && pd.part1At != null;
        boolean p2 = pd != null && pd.part2At != null;
        Long retry = null;
        if (pd != null && pd.lockedUntil != null && clock.instant().isBefore(pd.lockedUntil)) {
            retry = Math.max(1, Duration.between(clock.instant(), pd.lockedUntil).toSeconds());
        }
        return new DayView(day,
                content.read(day, "story.md"),
                content.read(day, "part1.md"),
                p1 ? content.read(day, "part2.md") : null,
                pd == null ? 0 : pd.stars(),
                p1 ? pd.answer1 : null,
                p2 ? pd.answer2 : null,
                retry);
    }

    @GetMapping(value = "/{day}/input", produces = MediaType.TEXT_PLAIN_VALUE)
    String input(@PathVariable int day, @AuthenticationPrincipal Jwt jwt) {
        return play.input(userId(jwt), day);
    }

    @PostMapping("/{day}/answer")
    AnswerResult answer(@PathVariable int day, @Valid @RequestBody AnswerRequest req, @AuthenticationPrincipal Jwt jwt) {
        return play.submit(userId(jwt), day, req.part(), req.answer());
    }

    @ExceptionHandler(TooSoonException.class)
    ResponseEntity<Map<String, Long>> tooSoon(TooSoonException e) {
        return ResponseEntity.status(HttpStatus.TOO_MANY_REQUESTS)
                .header("Retry-After", String.valueOf(e.retryAfterSeconds))
                .body(Map.of("retryAfterSeconds", e.retryAfterSeconds));
    }

    static long userId(Jwt jwt) {
        return Long.parseLong(jwt.getSubject());
    }
}
