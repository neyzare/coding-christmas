package fr.codingchristmas;

import fr.codingchristmas.puzzle.PuzzleGenerator;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.springframework.core.io.ClassPathResource;

import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.stream.IntStream;
import java.util.stream.Stream;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertTimeoutPreemptively;
import static java.time.Duration.ofSeconds;

/** Couvre automatiquement chaque jour qui a une classe DayXX : exemple de l'énoncé + déterminisme du générateur. */
class PuzzleExamplesTest {

    static Stream<PuzzleGenerator> days() {
        return IntStream.rangeClosed(1, 24).mapToObj(d -> {
            try {
                return (PuzzleGenerator) Class.forName("fr.codingchristmas.puzzle.days.Day%02d".formatted(d))
                        .getDeclaredConstructor().newInstance();
            } catch (ClassNotFoundException e) {
                return null; // jour pas encore écrit
            } catch (ReflectiveOperationException e) {
                throw new IllegalStateException(e);
            }
        }).filter(java.util.Objects::nonNull);
    }

    static String resource(int day, String file) throws Exception {
        return new ClassPathResource("puzzles/day-%02d/%s".formatted(day, file)).getContentAsString(StandardCharsets.UTF_8);
    }

    @ParameterizedTest(name = "jour {0}")
    @MethodSource("days")
    void solvesTheExampleOfTheStatement(PuzzleGenerator p) throws Exception {
        assertThat(p.day()).isBetween(1, 24);
        String example = resource(p.day(), "example.txt");
        List<String> expected = resource(p.day(), "example-answers.txt").lines().toList();
        assertThat(p.solvePart1(example)).isEqualTo(expected.get(0));
        assertThat(p.solvePart2(example)).isEqualTo(expected.get(1));
        // les énoncés doivent exister à côté de l'exemple
        for (String f : List.of("story.md", "part1.md", "part2.md")) {
            assertThat(resource(p.day(), f)).isNotBlank();
        }
    }

    @ParameterizedTest(name = "jour {0}")
    @MethodSource("days")
    void sameSeedSameInputAndSolvableQuickly(PuzzleGenerator p) {
        String a = p.generateInput(42L);
        assertThat(p.generateInput(42L)).isEqualTo(a);
        assertThat(p.generateInput(43L)).isNotEqualTo(a);
        assertTimeoutPreemptively(ofSeconds(5), () -> {
            assertThat(p.solvePart1(a)).isNotBlank();
            assertThat(p.solvePart2(a)).isNotBlank();
        });
    }
}
