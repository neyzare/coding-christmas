package fr.codingchristmas.puzzle.days;

import fr.codingchristmas.puzzle.Names;
import fr.codingchristmas.puzzle.PuzzleGenerator;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.PriorityQueue;
import java.util.Random;
import java.util.StringJoiner;

/** Jour 15 : la tournée d'essai de Gustave. P1 Dijkstra atelier -> chalet, P2 nombre de trajets les plus courts. */
@Component
public class Day15 implements PuzzleGenerator {

    public int day() { return 15; }

    public String generateInput(long seed) {
        Random r = new Random(seed);
        while (true) {
            int n = 3000;
            List<String> names = Names.unique(n, r);
            names.set(0, "atelier");
            names.set(n - 1, "chalet");
            StringJoiner out = new StringJoiner("\n");
            for (int i = 1; i < n; i++) { // un arbre aléatoire garantit que tout est relié
                int j = Math.max(0, i - 1 - r.nextInt(30));
                out.add(names.get(i) + " " + names.get(j) + " " + (1 + r.nextInt(9)));
            }
            for (int e = 0; e < 6000; e++) {
                int a = r.nextInt(n), b = Math.min(n - 1, a + 1 + r.nextInt(25));
                out.add(names.get(a) + " " + names.get(b) + " " + (1 + r.nextInt(9)));
            }
            String input = out.toString();
            try {
                solvePart2(input);
                return input;
            } catch (ArithmeticException tooMany) {
                // trop de trajets pour un entier 64 bits : on retire
            }
        }
    }

    private static long[] run(String input) {
        Map<String, List<String[]>> adj = new HashMap<>();
        input.lines().forEach(l -> {
            String[] p = l.split(" ");
            adj.computeIfAbsent(p[0], k -> new ArrayList<>()).add(new String[]{p[1], p[2]});
            adj.computeIfAbsent(p[1], k -> new ArrayList<>()).add(new String[]{p[0], p[2]});
        });
        Map<String, Long> dist = new HashMap<>(), count = new HashMap<>();
        PriorityQueue<Object[]> pq = new PriorityQueue<>((a, b) -> Long.compare((long) a[0], (long) b[0]));
        dist.put("atelier", 0L);
        count.put("atelier", 1L);
        pq.add(new Object[]{0L, "atelier"});
        while (!pq.isEmpty()) {
            Object[] top = pq.poll();
            long d = (long) top[0];
            String u = (String) top[1];
            if (d > dist.get(u)) continue;
            for (String[] e : adj.get(u)) {
                long nd = d + Long.parseLong(e[1]);
                Long old = dist.get(e[0]);
                if (old == null || nd < old) {
                    dist.put(e[0], nd);
                    count.put(e[0], count.get(u));
                    pq.add(new Object[]{nd, e[0]});
                } else if (nd == old) {
                    count.put(e[0], Math.addExact(count.get(e[0]), count.get(u)));
                }
            }
        }
        return new long[]{dist.get("chalet"), count.get("chalet")};
    }

    public String solvePart1(String input) { return String.valueOf(run(input)[0]); }

    public String solvePart2(String input) { return String.valueOf(run(input)[1]); }
}
