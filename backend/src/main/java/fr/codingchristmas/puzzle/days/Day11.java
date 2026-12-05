package fr.codingchristmas.puzzle.days;

import fr.codingchristmas.puzzle.PuzzleGenerator;
import org.springframework.stereotype.Component;

import java.util.Arrays;
import java.util.Comparator;
import java.util.Random;
import java.util.StringJoiner;

/** Jour 11 : les réservations des établis, intervalles [a, b). P1 union, P2 recouvrement maximal (balayage). */
@Component
public class Day11 implements PuzzleGenerator {

    public int day() { return 11; }

    public String generateInput(long seed) {
        Random r = new Random(seed);
        StringJoiner out = new StringJoiner("\n");
        for (int i = 0; i < 50_000; i++) {
            long a = (long) (r.nextDouble() * 1_000_000_000L);
            long len = 1 + (long) (-Math.log(1 - r.nextDouble()) * 40_000);
            out.add(a + "-" + (a + len));
        }
        return out.toString();
    }

    private static long[][] parse(String input) {
        return input.lines().map(l -> l.split("-")).map(p -> new long[]{Long.parseLong(p[0]), Long.parseLong(p[1])}).toArray(long[][]::new);
    }

    public String solvePart1(String input) {
        long[][] iv = parse(input);
        Arrays.sort(iv, Comparator.comparingLong(x -> x[0]));
        long total = 0, start = Long.MIN_VALUE, end = Long.MIN_VALUE;
        for (long[] x : iv) {
            if (x[0] > end) { if (end > start) total += end - start; start = x[0]; end = x[1]; }
            else end = Math.max(end, x[1]);
        }
        if (end > start) total += end - start;
        return String.valueOf(total);
    }

    public String solvePart2(String input) {
        long[][] iv = parse(input);
        long[][] ev = new long[iv.length * 2][];
        for (int i = 0; i < iv.length; i++) { ev[2 * i] = new long[]{iv[i][0], 1}; ev[2 * i + 1] = new long[]{iv[i][1], -1}; }
        // à temps égal, les fins passent avant les débuts : [1,3) et [3,5) ne se chevauchent pas
        Arrays.sort(ev, Comparator.<long[]>comparingLong(e -> e[0]).thenComparingLong(e -> e[1]));
        long cur = 0, best = 0;
        for (long[] e : ev) best = Math.max(best, cur += e[1]);
        return String.valueOf(best);
    }
}
