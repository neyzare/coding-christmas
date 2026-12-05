package fr.codingchristmas.puzzle.days;

import fr.codingchristmas.puzzle.PuzzleGenerator;
import org.springframework.stereotype.Component;

import java.util.Random;

/** Jour 6 : le cercle des lutins (Josèphe). P1 petit cercle, P2 tout le Pôle : récurrence en O(n) au lieu de la simulation. */
@Component
public class Day06 implements PuzzleGenerator {

    public int day() { return 6; }

    public String generateInput(long seed) {
        Random r = new Random(seed);
        return "lutins %d%npas %d%npôle %d".formatted(800 + r.nextInt(1500), 3 + r.nextInt(13), 5_000_000 + r.nextInt(4_000_000));
    }

    private static long field(String input, String name) {
        return input.lines().filter(l -> l.startsWith(name + " ")).mapToLong(l -> Long.parseLong(l.substring(name.length() + 1).trim()))
                .findFirst().orElseThrow();
    }

    /** Numéro (à partir de 1) du dernier lutin dans le cercle. */
    static long survivor(long n, long k) {
        long pos = 0;
        for (long i = 2; i <= n; i++) pos = (pos + k) % i;
        return pos + 1;
    }

    public String solvePart1(String input) {
        return String.valueOf(survivor(field(input, "lutins"), field(input, "pas")));
    }

    public String solvePart2(String input) {
        return String.valueOf(survivor(field(input, "pôle"), field(input, "pas")));
    }
}
