package fr.codingchristmas.puzzle.days;

import fr.codingchristmas.puzzle.PuzzleGenerator;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Random;
import java.util.StringJoiner;
import java.util.stream.Collectors;

/** Jour 18 : le partage des hottes. P1 lignes partageables en 2 parts égales, P2 en 4 (retour sur trace avec élagage). */
@Component
public class Day18 implements PuzzleGenerator {

    public int day() { return 18; }

    public String generateInput(long seed) {
        Random r = new Random(seed);
        StringJoiner out = new StringJoiner("\n");
        for (int i = 0; i < 250; i++) {
            List<Integer> nums = new ArrayList<>();
            int kind = r.nextInt(3);
            if (kind == 2) {
                for (int k = 12 + r.nextInt(5); k > 0; k--) nums.add(1 + r.nextInt(40));
            } else {
                int parts = kind == 0 ? 4 : 2, target = (kind == 0 ? 40 : 80) + r.nextInt(40);
                for (int p = 0; p < parts; p++) {
                    int left = target;
                    for (int k = (kind == 0 ? 2 : 5) + r.nextInt(3); k > 1 && left > 1; k--) {
                        int x = 1 + r.nextInt(Math.max(1, left / k * 2 - 1));
                        x = Math.min(x, left - 1);
                        nums.add(x);
                        left -= x;
                    }
                    nums.add(left);
                }
            }
            Collections.shuffle(nums, r);
            out.add(nums.stream().map(String::valueOf).collect(Collectors.joining(" ")));
        }
        return out.toString();
    }

    static boolean split(int[] a, int k) {
        int sum = Arrays.stream(a).sum();
        if (sum % k != 0) return false;
        int target = sum / k;
        int[] s = Arrays.stream(a).boxed().sorted(Collections.reverseOrder()).mapToInt(Integer::intValue).toArray();
        if (s[0] > target) return false;
        return place(s, 0, new int[k], target);
    }

    private static boolean place(int[] a, int i, int[] bins, int target) {
        if (i == a.length) return true;
        for (int b = 0; b < bins.length; b++) {
            if (bins[b] + a[i] > target) continue;
            boolean seen = false; // deux hottes au même poids : inutile d'essayer les deux
            for (int c = 0; c < b; c++) if (bins[c] == bins[b]) { seen = true; break; }
            if (seen) continue;
            bins[b] += a[i];
            if (place(a, i + 1, bins, target)) return true;
            bins[b] -= a[i];
            if (bins[b] == 0) break; // une hotte vide a échoué : les autres vides échoueront aussi
        }
        return false;
    }

    private static long count(String input, int k) {
        return input.lines().map(l -> Arrays.stream(l.trim().split("\\s+")).mapToInt(Integer::parseInt).toArray())
                .filter(a -> split(a, k)).count();
    }

    public String solvePart1(String input) { return String.valueOf(count(input, 2)); }

    public String solvePart2(String input) { return String.valueOf(count(input, 4)); }
}
