package fr.codingchristmas.puzzle.days;

import fr.codingchristmas.puzzle.PuzzleGenerator;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import java.util.StringJoiner;

/**
 * Jour 10 : le carnet de motifs. Grammaire : lettre | n(motif) | {k} (renvoi au motif de la ligne k).
 * P1 : un renvoi compte pour une étiquette. P2 : un renvoi recopie le motif k ; longueurs énormes, récursion + mémo.
 */
@Component
public class Day10 implements PuzzleGenerator {

    private static final String COLORS = "RVOBD";
    private static final long LIMIT = 1_000_000_000_000_000L;

    public int day() { return 10; }

    public String generateInput(long seed) {
        Random r = new Random(seed);
        List<String> lines = new ArrayList<>();
        List<Long> lengths = new ArrayList<>();
        for (int i = 0; i < 70; i++) {
            String line;
            long len;
            int tries = 0;
            boolean last = i == 69;
            do {
                line = seq(r, 0, i, last || tries < 15);
                len = new Parser(line, lengths, true).seq();
                tries++;
            } while (len > LIMIT || (last && len < 1_000_000_000_000L && tries < 500));
            lines.add(line);
            lengths.add(len);
        }
        StringJoiner out = new StringJoiner("\n");
        lines.forEach(out::add);
        return out.toString();
    }

    private static String seq(Random r, int depth, int line, boolean refs) {
        StringBuilder s = new StringBuilder();
        for (int k = 1 + r.nextInt(depth == 0 ? 5 : 3); k > 0; k--) {
            double x = r.nextDouble();
            if (refs && line > 0 && x < 0.3) s.append('{').append(1 + Math.max(0, line - 1 - r.nextInt(Math.min(line, 6)))).append('}');
            else if (depth < 3 && x < 0.6) s.append(2 + r.nextInt(8)).append('(').append(seq(r, depth + 1, line, refs)).append(')');
            else s.append(COLORS.charAt(r.nextInt(COLORS.length())));
        }
        return s.toString();
    }

    /** Analyseur descendant ; avec expand=false, un renvoi vaut 1. */
    private static final class Parser {
        private final String s;
        private final List<Long> lines;
        private final boolean expand;
        private int i;

        Parser(String s, List<Long> lines, boolean expand) {
            this.s = s;
            this.lines = lines;
            this.expand = expand;
        }

        long seq() {
            long total = 0;
            while (i < s.length() && s.charAt(i) != ')') total = sat(total + item());
            return total;
        }

        private long item() {
            char c = s.charAt(i);
            if (c == '{') {
                i++;
                int n = number();
                i++; // }
                return expand ? lines.get(n - 1) : 1;
            }
            if (Character.isDigit(c)) {
                int n = number();
                i++; // (
                long inner = seq();
                i++; // )
                return inner > LIMIT ? Long.MAX_VALUE : sat(n * inner);
            }
            i++;
            return 1;
        }

        private int number() {
            int start = i;
            while (i < s.length() && Character.isDigit(s.charAt(i))) i++;
            return Integer.parseInt(s.substring(start, i));
        }

        private static long sat(long v) { return v < 0 ? Long.MAX_VALUE : v; }
    }

    private static List<Long> lengths(String input, boolean expand) {
        List<Long> out = new ArrayList<>();
        input.lines().forEach(l -> out.add(new Parser(l, out, expand).seq()));
        return out;
    }

    public String solvePart1(String input) {
        return String.valueOf(lengths(input, false).stream().mapToLong(Long::longValue).sum());
    }

    public String solvePart2(String input) {
        List<Long> l = lengths(input, true);
        return String.valueOf(l.get(l.size() - 1));
    }
}
