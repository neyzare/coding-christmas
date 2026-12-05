package fr.codingchristmas.puzzle.days;

import fr.codingchristmas.puzzle.PuzzleGenerator;
import org.springframework.stereotype.Component;

import java.util.Random;
import java.util.StringJoiner;

/** Jour 8 : les rubans imprimés. P1 palindromes, P2 palindromes à une lettre près (deux pointeurs, pas d'essai de chaque suppression). */
@Component
public class Day08 implements PuzzleGenerator {

    private static final String LETTERS = "aeilnorstu";

    public int day() { return 8; }

    public String generateInput(long seed) {
        Random r = new Random(seed);
        StringJoiner out = new StringJoiner("\n");
        for (int i = 0; i < 400; i++) {
            int half = 150 + r.nextInt(1100);
            StringBuilder s = new StringBuilder();
            for (int j = 0; j < half; j++) s.append(LETTERS.charAt(r.nextInt(LETTERS.length())));
            StringBuilder p = new StringBuilder(s);
            if (r.nextBoolean()) p.append(LETTERS.charAt(r.nextInt(LETTERS.length())));
            p.append(new StringBuilder(s).reverse());
            switch (r.nextInt(3)) {
                case 0 -> { } // palindrome
                case 1 -> p.insert(r.nextInt(p.length() + 1), LETTERS.charAt(r.nextInt(LETTERS.length()))); // une lettre en trop
                default -> { // deux taches d'encre
                    for (int k = 0; k < 2; k++) p.setCharAt(r.nextInt(p.length()), LETTERS.charAt(r.nextInt(LETTERS.length())));
                }
            }
            out.add(p);
        }
        return out.toString();
    }

    private static boolean pal(String s, int i, int j) {
        while (i < j) if (s.charAt(i++) != s.charAt(j--)) return false;
        return true;
    }

    private static boolean almost(String s) {
        int i = 0, j = s.length() - 1;
        while (i < j && s.charAt(i) == s.charAt(j)) { i++; j--; }
        return i >= j || pal(s, i + 1, j) || pal(s, i, j - 1);
    }

    public String solvePart1(String input) {
        return String.valueOf(input.lines().filter(s -> pal(s, 0, s.length() - 1)).count());
    }

    public String solvePart2(String input) {
        return String.valueOf(input.lines().filter(Day08::almost).count());
    }
}
