package fr.codingchristmas.puzzle.days;

import fr.codingchristmas.puzzle.PuzzleGenerator;
import org.springframework.stereotype.Component;

import java.util.Random;
import java.util.StringJoiner;

/** Jour 1 : la colonne de chiffres. Premier chiffre = atelier, le reste = nombre de cadeaux. */
@Component
public class Day01 implements PuzzleGenerator {

    public int day() {
        return 1;
    }

    public String generateInput(long seed) {
        Random rnd = new Random(seed);
        StringJoiner out = new StringJoiner("\n");
        int lines = 900 + rnd.nextInt(300);
        for (int i = 0; i < lines; i++) {
            int atelier = 1 + rnd.nextInt(9);
            int qty = 1 + rnd.nextInt(999);
            int width = Math.max(String.valueOf(qty).length(), 1 + rnd.nextInt(3)); // zéros de tête parfois
            out.add(atelier + String.format("%0" + width + "d", qty));
        }
        return out.toString();
    }

    public String solvePart1(String input) {
        return String.valueOf(input.lines().mapToLong(l -> Long.parseLong(l.substring(1))).sum());
    }

    public String solvePart2(String input) {
        long[] totals = new long[10];
        boolean[] seen = new boolean[10];
        input.lines().forEach(l -> {
            int a = l.charAt(0) - '0';
            totals[a] += Long.parseLong(l.substring(1));
            seen[a] = true;
        });
        long max = Long.MIN_VALUE, min = Long.MAX_VALUE;
        for (int a = 0; a < 10; a++) {
            if (seen[a]) {
                max = Math.max(max, totals[a]);
                min = Math.min(min, totals[a]);
            }
        }
        return String.valueOf(max - min);
    }
}
