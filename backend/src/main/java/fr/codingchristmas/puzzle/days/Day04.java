package fr.codingchristmas.puzzle.days;

import fr.codingchristmas.puzzle.PuzzleGenerator;
import org.springframework.stereotype.Component;

import java.util.ArrayDeque;
import java.util.Random;
import java.util.StringJoiner;

/** Jour 4 : le thermomètre de la remise. P1 plus longue série sous -10, P2 plus longue fenêtre d'amplitude <= 3 (deux files monotones). */
@Component
public class Day04 implements PuzzleGenerator {

    public int day() { return 4; }

    public String generateInput(long seed) {
        Random r = new Random(seed);
        StringJoiner out = new StringJoiner("\n");
        int n = 50_000 + r.nextInt(10_000), t = -12;
        for (int i = 0; i < n; i++) {
            double x = r.nextDouble();
            if (x < 0.05) t++; else if (x < 0.10) t--;
            t = Math.max(-35, Math.min(3, t));
            out.add(String.valueOf(t));
        }
        return out.toString();
    }

    private static int[] parse(String in) {
        return in.lines().mapToInt(Integer::parseInt).toArray();
    }

    public String solvePart1(String input) {
        int best = 0, run = 0;
        for (int t : parse(input)) {
            run = t <= -10 ? run + 1 : 0;
            best = Math.max(best, run);
        }
        return String.valueOf(best);
    }

    public String solvePart2(String input) {
        int[] a = parse(input);
        ArrayDeque<Integer> max = new ArrayDeque<>(), min = new ArrayDeque<>();
        int best = 0, lo = 0;
        for (int hi = 0; hi < a.length; hi++) {
            while (!max.isEmpty() && a[max.peekLast()] <= a[hi]) max.pollLast();
            while (!min.isEmpty() && a[min.peekLast()] >= a[hi]) min.pollLast();
            max.add(hi);
            min.add(hi);
            while (a[max.peekFirst()] - a[min.peekFirst()] > 3) {
                lo++;
                if (max.peekFirst() < lo) max.pollFirst();
                if (min.peekFirst() < lo) min.pollFirst();
            }
            best = Math.max(best, hi - lo + 1);
        }
        return String.valueOf(best);
    }
}
