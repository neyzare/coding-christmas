package fr.codingchristmas.puzzle.days;

import fr.codingchristmas.puzzle.PuzzleGenerator;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Random;
import java.util.StringJoiner;

/** Jour 17 : le chargement du traîneau. P1 sac à dos 0/1, P2 deux compartiments (DP sur deux capacités). */
@Component
public class Day17 implements PuzzleGenerator {

    public int day() { return 17; }

    public String generateInput(long seed) {
        Random r = new Random(seed);
        int n = 60, total = 0;
        StringJoiner gifts = new StringJoiner("\n");
        for (int i = 0; i < n; i++) {
            int w = 5 + r.nextInt(56);
            total += w;
            gifts.add(w + " " + (1 + r.nextInt(100)));
        }
        return "capacité " + (total / 4 + r.nextInt(40)) + "\n" + gifts;
    }

    private record Load(int cap, int[] w, int[] v) {
    }

    private static Load parse(String input) {
        List<String> lines = input.lines().filter(l -> !l.isBlank()).toList();
        int cap = Integer.parseInt(lines.get(0).split(" ")[1]);
        List<String[]> g = lines.subList(1, lines.size()).stream().map(l -> l.split(" ")).toList();
        return new Load(cap, g.stream().mapToInt(p -> Integer.parseInt(p[0])).toArray(), g.stream().mapToInt(p -> Integer.parseInt(p[1])).toArray());
    }

    public String solvePart1(String input) {
        Load l = parse(input);
        long[] best = new long[l.cap() + 1];
        for (int i = 0; i < l.w().length; i++)
            for (int c = l.cap(); c >= l.w()[i]; c--) best[c] = Math.max(best[c], best[c - l.w()[i]] + l.v()[i]);
        return String.valueOf(best[l.cap()]);
    }

    public String solvePart2(String input) {
        Load l = parse(input);
        int cap = l.cap();
        long[][] best = new long[cap + 1][cap + 1];
        for (int i = 0; i < l.w().length; i++) {
            int w = l.w()[i], v = l.v()[i];
            for (int a = cap; a >= 0; a--)
                for (int b = cap; b >= 0; b--) {
                    long cur = best[a][b];
                    if (a >= w) cur = Math.max(cur, best[a - w][b] + v);
                    if (b >= w) cur = Math.max(cur, best[a][b - w] + v);
                    best[a][b] = cur;
                }
        }
        return String.valueOf(best[cap][cap]);
    }
}
