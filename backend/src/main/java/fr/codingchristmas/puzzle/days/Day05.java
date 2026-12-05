package fr.codingchristmas.puzzle.days;

import fr.codingchristmas.puzzle.PuzzleGenerator;
import org.springframework.stereotype.Component;

import java.util.Arrays;
import java.util.HashMap;
import java.util.Map;
import java.util.Random;
import java.util.StringJoiner;

/** Jour 5 : les étiquettes de l'entrepôt. P1 codes en double, P2 paires d'anagrammes (regroupement par lettres triées). */
@Component
public class Day05 implements PuzzleGenerator {

    private static final String LETTERS = "AEILNRSTU";

    public int day() { return 5; }

    public String generateInput(long seed) {
        Random r = new Random(seed);
        StringJoiner out = new StringJoiner("\n");
        int n = 55_000 + r.nextInt(10_000);
        for (int i = 0; i < n; i++) {
            char[] w = new char[5];
            for (int j = 0; j < 5; j++) w[j] = LETTERS.charAt(r.nextInt(LETTERS.length()));
            out.add(new String(w));
        }
        return out.toString();
    }

    public String solvePart1(String input) {
        Map<String, Integer> freq = new HashMap<>();
        input.lines().forEach(w -> freq.merge(w, 1, Integer::sum));
        return String.valueOf(freq.values().stream().filter(c -> c > 1).count());
    }

    public String solvePart2(String input) {
        Map<String, Long> groups = new HashMap<>();
        input.lines().forEach(w -> {
            char[] c = w.toCharArray();
            Arrays.sort(c);
            groups.merge(new String(c), 1L, Long::sum);
        });
        return String.valueOf(groups.values().stream().mapToLong(k -> k * (k - 1) / 2).sum());
    }
}
