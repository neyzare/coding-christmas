package fr.codingchristmas.puzzle.days;

import fr.codingchristmas.puzzle.PuzzleGenerator;
import org.springframework.stereotype.Component;

import java.util.Arrays;
import java.util.Random;
import java.util.TreeSet;
import java.util.stream.Collectors;

/** Jour 16 : les rubans coupés. P1 commandes réalisables, P2 nombre de façons (combinaisons, sans ordre), par mémoïsation/DP. */
@Component
public class Day16 implements PuzzleGenerator {

    public int day() { return 16; }

    public String generateInput(long seed) {
        Random r = new Random(seed);
        TreeSet<Integer> pieces = new TreeSet<>();
        while (pieces.size() < 6) pieces.add(9 + r.nextInt(42));
        String orders = r.ints(200, 20, 301).mapToObj(String::valueOf).collect(Collectors.joining(" "));
        return "morceaux : " + pieces.stream().map(String::valueOf).collect(Collectors.joining(" ")) + "\ncommandes : " + orders;
    }

    private static int[] numbers(String input, String prefix) {
        String line = input.lines().filter(l -> l.startsWith(prefix)).findFirst().orElseThrow();
        return Arrays.stream(line.substring(line.indexOf(':') + 1).trim().split("\\s+")).mapToInt(Integer::parseInt).toArray();
    }

    private static long[] ways(String input) {
        int[] pieces = numbers(input, "morceaux"), orders = numbers(input, "commandes");
        int max = Arrays.stream(orders).max().orElse(0);
        long[] w = new long[max + 1];
        w[0] = 1;
        for (int p : pieces) for (int v = p; v <= max; v++) w[v] += w[v - p]; // morceau par morceau : pas d'ordre compté
        return Arrays.stream(orders).mapToLong(o -> w[o]).toArray();
    }

    public String solvePart1(String input) {
        return String.valueOf(Arrays.stream(ways(input)).filter(x -> x > 0).count());
    }

    public String solvePart2(String input) {
        return String.valueOf(Arrays.stream(ways(input)).sum());
    }
}
