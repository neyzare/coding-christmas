package fr.codingchristmas.puzzle.days;

import fr.codingchristmas.puzzle.PuzzleGenerator;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Random;
import java.util.StringJoiner;

/** Jour 7 : la cour enneigée. P1 meilleure rangée + colonne, P2 somme de milliers de zones (sommes préfixes 2D). */
@Component
public class Day07 implements PuzzleGenerator {

    public int day() { return 7; }

    public String generateInput(long seed) {
        Random r = new Random(seed);
        int w = 300, h = 300;
        StringJoiner out = new StringJoiner("\n");
        for (int y = 0; y < h; y++) {
            StringBuilder row = new StringBuilder(w);
            for (int x = 0; x < w; x++) row.append((char) ('0' + Math.min(9, (int) (r.nextDouble() * r.nextDouble() * 12))));
            out.add(row);
        }
        out.add("");
        for (int q = 0; q < 40_000; q++) {
            int x1 = r.nextInt(w), x2 = r.nextInt(w), y1 = r.nextInt(h), y2 = r.nextInt(h);
            out.add("%d,%d %d,%d".formatted(Math.min(x1, x2), Math.min(y1, y2), Math.max(x1, x2), Math.max(y1, y2)));
        }
        return out.toString();
    }

    private static int[][] grid(String input) {
        return input.lines().takeWhile(l -> !l.isBlank()).map(l -> l.chars().map(c -> c - '0').toArray()).toArray(int[][]::new);
    }

    public String solvePart1(String input) {
        int[][] g = grid(input);
        long[] rows = new long[g.length], cols = new long[g[0].length];
        for (int y = 0; y < g.length; y++)
            for (int x = 0; x < g[0].length; x++) { rows[y] += g[y][x]; cols[x] += g[y][x]; }
        long best = 0;
        for (int y = 0; y < g.length; y++)
            for (int x = 0; x < g[0].length; x++) best = Math.max(best, rows[y] + cols[x] - g[y][x]);
        return String.valueOf(best);
    }

    public String solvePart2(String input) {
        int[][] g = grid(input);
        long[][] p = new long[g.length + 1][g[0].length + 1];
        for (int y = 0; y < g.length; y++)
            for (int x = 0; x < g[0].length; x++) p[y + 1][x + 1] = g[y][x] + p[y][x + 1] + p[y + 1][x] - p[y][x];
        List<String> queries = input.lines().dropWhile(l -> !l.isBlank()).filter(l -> !l.isBlank()).toList();
        long total = 0;
        for (String q : queries) {
            String[] parts = q.split("[ ,]");
            int x1 = Integer.parseInt(parts[0]), y1 = Integer.parseInt(parts[1]), x2 = Integer.parseInt(parts[2]), y2 = Integer.parseInt(parts[3]);
            total += p[y2 + 1][x2 + 1] - p[y1][x2 + 1] - p[y2 + 1][x1] + p[y1][x1];
        }
        return String.valueOf(total);
    }
}
