package fr.codingchristmas.puzzle.days;

import fr.codingchristmas.puzzle.Names;
import fr.codingchristmas.puzzle.PuzzleGenerator;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.StringJoiner;

/** Jour 21 : les guirlandes de la vallée. P1 groupes déjà reliés (Union-Find), P2 coût minimal pour tout relier (Kruskal). */
@Component
public class Day21 implements PuzzleGenerator {

    public int day() { return 21; }

    public String generateInput(long seed) {
        Random r = new Random(seed);
        int n = 8000;
        List<String> names = Names.unique(n, r), lines = new ArrayList<>();
        for (int e = 0; e < 2500; e++) lines.add(names.get(r.nextInt(n)) + " " + names.get(r.nextInt(n)) + " existante");
        for (int i = 1; i < n; i++) lines.add(names.get(i - 1) + " " + names.get(i) + " " + (50 + r.nextInt(50))); // assure la connexité
        for (int e = 0; e < 20_000; e++) lines.add(names.get(r.nextInt(n)) + " " + names.get(r.nextInt(n)) + " " + (1 + r.nextInt(99)));
        Collections.shuffle(lines, r);
        StringJoiner out = new StringJoiner("\n");
        lines.forEach(out::add);
        return out.toString();
    }

    private static final class Dsu {
        final Map<String, String> parent = new HashMap<>();
        int groups;

        String find(String x) {
            if (parent.putIfAbsent(x, x) == null) groups++;
            String root = x;
            while (!parent.get(root).equals(root)) root = parent.get(root);
            while (!parent.get(x).equals(root)) { String nx = parent.get(x); parent.put(x, root); x = nx; }
            return root;
        }

        boolean union(String a, String b) {
            String ra = find(a), rb = find(b);
            if (ra.equals(rb)) return false;
            parent.put(ra, rb);
            groups--;
            return true;
        }
    }

    public String solvePart1(String input) {
        Dsu d = new Dsu();
        input.lines().map(l -> l.split(" ")).forEach(p -> {
            if (p[2].equals("existante")) d.union(p[0], p[1]);
            else { d.find(p[0]); d.find(p[1]); }
        });
        return String.valueOf(d.groups);
    }

    public String solvePart2(String input) {
        Dsu d = new Dsu();
        List<String[]> costly = new ArrayList<>();
        input.lines().map(l -> l.split(" ")).forEach(p -> {
            if (p[2].equals("existante")) d.union(p[0], p[1]);
            else costly.add(p);
        });
        costly.sort((a, b) -> Integer.compare(Integer.parseInt(a[2]), Integer.parseInt(b[2])));
        long cost = 0;
        for (String[] p : costly) if (d.union(p[0], p[1])) cost += Integer.parseInt(p[2]);
        return String.valueOf(cost);
    }
}
