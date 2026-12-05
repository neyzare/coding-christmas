package fr.codingchristmas.puzzle.days;

import fr.codingchristmas.puzzle.PuzzleGenerator;
import org.springframework.stereotype.Component;

import java.util.Random;
import java.util.StringJoiner;

/** Jour 2 : les grelots. o = sonne, x = fêlé, . = attache vide. Un harnais réglementaire a 10 grelots qui sonnent. */
@Component
public class Day02 implements PuzzleGenerator {

    private static final int MIN_RINGING = 10;

    public int day() {
        return 2;
    }

    public String generateInput(long seed) {
        Random rnd = new Random(seed);
        StringJoiner out = new StringJoiner("\n");
        int harnesses = 500 + rnd.nextInt(200);
        for (int i = 0; i < harnesses; i++) {
            int len = 12 + rnd.nextInt(18);
            double cracked = 0.04 + rnd.nextDouble() * 0.12;
            StringBuilder h = new StringBuilder(len);
            for (int j = 0; j < len; j++) {
                double r = rnd.nextDouble();
                h.append(r < cracked ? 'x' : r < 0.72 ? 'o' : '.');
            }
            out.add(h);
        }
        return out.toString();
    }

    public String solvePart1(String input) {
        return String.valueOf(input.lines().filter(h -> h.chars().filter(c -> c == 'o').count() >= MIN_RINGING).count());
    }

    public String solvePart2(String input) {
        return String.valueOf(input.lines().filter(h -> ringing(h) >= MIN_RINGING).count());
    }

    /** Un grelot qui touche un grelot fêlé (juste à gauche ou à droite) ne sonne plus. */
    private static int ringing(String h) {
        int n = 0;
        for (int i = 0; i < h.length(); i++) {
            boolean silenced = (i > 0 && h.charAt(i - 1) == 'x') || (i + 1 < h.length() && h.charAt(i + 1) == 'x');
            if (h.charAt(i) == 'o' && !silenced) n++;
        }
        return n;
    }
}
