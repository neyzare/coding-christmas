package fr.codingchristmas.puzzle.days;

import fr.codingchristmas.puzzle.PuzzleGenerator;
import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.StringJoiner;

/** Jour 23 : la guirlande programmable. P1 après 100 secondes, P2 après un milliard : détection de cycle. */
@Component
public class Day23 implements PuzzleGenerator {

    private static final long BILLION = 1_000_000_000L;

    public int day() { return 23; }

    public String generateInput(long seed) {
        Random r = new Random(seed);
        while (true) {
            int n = 30 + r.nextInt(11), rule = r.nextInt(256);
            StringBuilder s = new StringBuilder();
            for (int i = 0; i < n; i++) s.append(r.nextBoolean() ? '#' : '.');
            StringJoiner out = new StringJoiner("\n");
            out.add(s);
            out.add("");
            for (int p = 7; p >= 0; p--) {
                String pat = ((p & 4) != 0 ? "#" : ".") + ((p & 2) != 0 ? "#" : ".") + ((p & 1) != 0 ? "#" : ".");
                out.add(pat + " => " + (((rule >> p) & 1) != 0 ? "#" : "."));
            }
            String input = out.toString();
            int[] cycle = cycle(input, 200_000);
            if (cycle != null && cycle[1] >= 20 && !solvePart1(input).equals(solvePart2(input))) return input; // cycle non trivial
        }
    }

    private record Machine(int n, long start, int rule) {
        long step(long s) {
            long next = 0;
            for (int i = 0; i < n; i++) {
                int l = (int) (s >> ((i + 1) % n) & 1), c = (int) (s >> i & 1), rr = (int) (s >> ((i - 1 + n) % n) & 1);
                if ((rule >> (l << 2 | c << 1 | rr) & 1) != 0) next |= 1L << i;
            }
            return next;
        }
    }

    /** Bit i = ampoule i, l'ampoule 0 à droite de la chaîne : le voisin de gauche de i est i+1. */
    private static Machine parse(String input) {
        List<String> lines = input.lines().filter(l -> !l.isBlank()).toList();
        String init = lines.get(0).trim();
        int n = init.length();
        long s = 0;
        for (int i = 0; i < n; i++) if (init.charAt(n - 1 - i) == '#') s |= 1L << i;
        int rule = 0;
        for (String l : lines.subList(1, lines.size())) {
            String pat = l.substring(0, 3);
            int idx = (pat.charAt(0) == '#' ? 4 : 0) | (pat.charAt(1) == '#' ? 2 : 0) | (pat.charAt(2) == '#' ? 1 : 0);
            if (l.trim().endsWith("#")) rule |= 1 << idx;
        }
        return new Machine(n, s, rule);
    }

    /** {début du cycle, longueur du cycle}, ou null si pas trouvé en max étapes. */
    private static int[] cycle(String input, int max) {
        Machine m = parse(input);
        Map<Long, Integer> seen = new HashMap<>();
        long s = m.start();
        for (int t = 0; t <= max; t++) {
            Integer prev = seen.putIfAbsent(s, t);
            if (prev != null) return new int[]{prev, t - prev};
            s = m.step(s);
        }
        return null;
    }

    private static String after(String input, long steps) {
        Machine m = parse(input);
        Map<Long, Long> seen = new HashMap<>();
        long s = m.start();
        for (long t = 0; t < steps; t++) {
            Long prev = seen.putIfAbsent(s, t);
            if (prev != null) { // on saute tous les tours complets
                long left = (steps - t) % (t - prev);
                for (long k = 0; k < left; k++) s = m.step(s);
                return String.valueOf(Long.bitCount(s));
            }
            s = m.step(s);
        }
        return String.valueOf(Long.bitCount(s));
    }

    public String solvePart1(String input) { return after(input, 100); }

    public String solvePart2(String input) { return after(input, BILLION); }
}
