package fr.codingchristmas.puzzle.days;

import fr.codingchristmas.puzzle.PuzzleGenerator;
import org.springframework.stereotype.Component;

import java.util.ArrayDeque;
import java.util.Random;
import java.util.StringJoiner;

/** Jour 9 : les nœuds des rubans. P1 profondeur des lignes bien nouées, P2 plus long morceau bien noué (pile d'indices). */
@Component
public class Day09 implements PuzzleGenerator {

    private static final String OPEN = "([{", CLOSE = ")]}";

    public int day() { return 9; }

    public String generateInput(long seed) {
        Random r = new Random(seed);
        StringJoiner out = new StringJoiner("\n");
        for (int i = 0; i < 200; i++) {
            int len = 2000 + r.nextInt(3000);
            StringBuilder s = new StringBuilder();
            ArrayDeque<Integer> stack = new ArrayDeque<>();
            while (s.length() < len || !stack.isEmpty()) {
                boolean open = stack.isEmpty() || (s.length() < len && r.nextDouble() < 0.52);
                if (open) {
                    int k = r.nextInt(3);
                    stack.push(k);
                    s.append(OPEN.charAt(k));
                } else {
                    s.append(CLOSE.charAt(stack.pop()));
                }
            }
            if (r.nextDouble() < 0.7) {
                for (int k = 1 + r.nextInt(5); k > 0; k--) s.setCharAt(r.nextInt(s.length()), "([{)]}".charAt(r.nextInt(6)));
            }
            out.add(s);
        }
        return out.toString();
    }

    public String solvePart1(String input) {
        long sum = 0;
        for (String line : input.lines().toList()) {
            ArrayDeque<Character> st = new ArrayDeque<>();
            int depth = 0;
            boolean ok = true;
            for (char c : line.toCharArray()) {
                if (OPEN.indexOf(c) >= 0) { st.push(c); depth = Math.max(depth, st.size()); }
                else if (st.isEmpty() || OPEN.indexOf(st.pop()) != CLOSE.indexOf(c)) { ok = false; break; }
            }
            if (ok && st.isEmpty()) sum += depth;
        }
        return String.valueOf(sum);
    }

    public String solvePart2(String input) {
        long sum = 0;
        for (String line : input.lines().toList()) {
            ArrayDeque<Integer> st = new ArrayDeque<>();
            st.push(-1); // base : début du morceau courant
            int best = 0;
            for (int i = 0; i < line.length(); i++) {
                char c = line.charAt(i);
                if (OPEN.indexOf(c) >= 0) {
                    st.push(i);
                } else if (st.peek() >= 0 && OPEN.indexOf(line.charAt(st.peek())) == CLOSE.indexOf(c)) {
                    st.pop();
                    best = Math.max(best, i - st.peek());
                } else {
                    st.clear(); // rien avant ce point ne peut plus se refermer
                    st.push(i);
                }
            }
            sum += best;
        }
        return String.valueOf(sum);
    }
}
