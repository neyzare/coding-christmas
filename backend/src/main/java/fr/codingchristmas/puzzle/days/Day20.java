package fr.codingchristmas.puzzle.days;

import fr.codingchristmas.puzzle.PuzzleGenerator;
import org.springframework.stereotype.Component;

import java.util.Random;
import java.util.StringJoiner;
import java.util.TreeSet;

/** Jour 20 : la clôture du pâturage. P1 piquets sur la clôture (pgcd), P2 points entiers intérieurs (lacet + théorème de Pick). */
@Component
public class Day20 implements PuzzleGenerator {

    public int day() { return 20; }

    public String generateInput(long seed) {
        Random r = new Random(seed);
        int slots = 100_000;
        TreeSet<Integer> angles = new TreeSet<>();
        while (angles.size() < 2000) angles.add(r.nextInt(slots));
        StringJoiner out = new StringJoiner("\n");
        for (int a : angles) { // polygone étoilé autour du centre : angles croissants, donc pas d'auto-intersection
            double t = 2 * Math.PI * a / slots, rad = 100_000 + r.nextDouble() * 300_000;
            out.add(Math.round(500_000 + rad * Math.cos(t)) + "," + Math.round(500_000 + rad * Math.sin(t)));
        }
        return out.toString();
    }

    private static long[][] parse(String input) {
        return input.lines().map(l -> l.split(",")).map(p -> new long[]{Long.parseLong(p[0].trim()), Long.parseLong(p[1].trim())}).toArray(long[][]::new);
    }

    private static long gcd(long a, long b) { return b == 0 ? a : gcd(b, a % b); }

    private static long boundary(long[][] p) {
        long b = 0;
        for (int i = 0; i < p.length; i++) {
            long[] u = p[i], v = p[(i + 1) % p.length];
            b += gcd(Math.abs(v[0] - u[0]), Math.abs(v[1] - u[1]));
        }
        return b;
    }

    public String solvePart1(String input) { return String.valueOf(boundary(parse(input))); }

    public String solvePart2(String input) {
        long[][] p = parse(input);
        long twice = 0;
        for (int i = 0; i < p.length; i++) {
            long[] u = p[i], v = p[(i + 1) % p.length];
            twice += u[0] * v[1] - v[0] * u[1];
        }
        // Pick : A = I + B/2 - 1, donc I = (2A - B + 2) / 2
        return String.valueOf((Math.abs(twice) - boundary(p) + 2) / 2);
    }
}
