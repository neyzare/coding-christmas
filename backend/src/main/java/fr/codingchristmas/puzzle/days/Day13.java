package fr.codingchristmas.puzzle.days;

import fr.codingchristmas.puzzle.Names;
import fr.codingchristmas.puzzle.PuzzleGenerator;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.Set;
import java.util.StringJoiner;

/** Jour 13 : les tubes pneumatiques. P1 composantes connexes, P2 paires de postes non reliés (calcul sur les tailles). */
@Component
public class Day13 implements PuzzleGenerator {

    public int day() { return 13; }

    public String generateInput(long seed) {
        Random r = new Random(seed);
        int n = 25_000 + r.nextInt(5_000);
        List<String> names = Names.unique(n, r);
        List<String> lines = new ArrayList<>();
        Set<Integer> used = new HashSet<>();
        for (int e = 0; e < n * 0.8; e++) {
            int a = r.nextInt(n), b = r.nextInt(n);
            if (a == b) continue;
            lines.add(names.get(a) + "-" + names.get(b));
            used.add(a);
            used.add(b);
        }
        for (int i = 0; i < n; i++) if (!used.contains(i)) lines.add(names.get(i));
        Collections.shuffle(lines, r);
        StringJoiner out = new StringJoiner("\n");
        lines.forEach(out::add);
        return out.toString();
    }

    /** Taille de chaque composante. */
    static List<Long> components(String input) {
        Map<String, String> parent = new HashMap<>();
        input.lines().forEach(l -> {
            String[] p = l.split("-");
            String a = find(parent, p[0]);
            if (p.length == 2) {
                String b = find(parent, p[1]);
                if (!a.equals(b)) parent.put(a, b);
            }
        });
        Map<String, Long> size = new HashMap<>();
        for (String k : new ArrayList<>(parent.keySet())) size.merge(find(parent, k), 1L, Long::sum);
        return new ArrayList<>(size.values());
    }

    private static String find(Map<String, String> parent, String x) {
        parent.putIfAbsent(x, x);
        String root = x;
        while (!parent.get(root).equals(root)) root = parent.get(root);
        while (!parent.get(x).equals(root)) { String next = parent.get(x); parent.put(x, root); x = next; }
        return root;
    }

    public String solvePart1(String input) {
        return String.valueOf(components(input).size());
    }

    public String solvePart2(String input) {
        List<Long> sizes = components(input);
        long n = sizes.stream().mapToLong(Long::longValue).sum();
        long same = sizes.stream().mapToLong(s -> s * s).sum();
        return String.valueOf((n * n - same) / 2);
    }
}
