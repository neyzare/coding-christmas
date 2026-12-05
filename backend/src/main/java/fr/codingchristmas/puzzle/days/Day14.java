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
import java.util.TreeSet;

/** Jour 14 : l'ordre d'assemblage. P1 tri topologique (ordre alphabétique en cas de choix), P2 durée minimale avec autant de lutins qu'on veut. */
@Component
public class Day14 implements PuzzleGenerator {

    public int day() { return 14; }

    public String generateInput(long seed) {
        Random r = new Random(seed);
        int n = 1500;
        List<String> names = Names.unique(n, r); // ordre aléatoire = ordre topologique caché
        List<String> steps = new ArrayList<>(), deps = new ArrayList<>();
        for (String s : names) steps.add(s + " " + (1 + r.nextInt(20)));
        for (int e = 0; e < 4000; e++) {
            int a = r.nextInt(n - 1), b = Math.min(n - 1, a + 1 + r.nextInt(40));
            deps.add(names.get(a) + " -> " + names.get(b));
        }
        Collections.shuffle(steps, r);
        Collections.shuffle(deps, r);
        StringJoiner out = new StringJoiner("\n");
        steps.forEach(out::add);
        out.add("");
        deps.forEach(out::add);
        return out.toString();
    }

    private record Plan(List<String> names, Map<String, Integer> duration, Map<String, List<String>> next, Map<String, Integer> indeg) {
    }

    private static Plan parse(String input) {
        List<String> names = new ArrayList<>();
        Map<String, Integer> duration = new HashMap<>(), indeg = new HashMap<>();
        Map<String, List<String>> next = new HashMap<>();
        for (String l : input.lines().toList()) {
            if (l.isBlank()) continue;
            if (l.contains("->")) {
                String[] p = l.split(" -> ");
                next.get(p[0]).add(p[1]);
                indeg.merge(p[1], 1, Integer::sum);
            } else {
                String[] p = l.split(" ");
                names.add(p[0]);
                duration.put(p[0], Integer.parseInt(p[1]));
                next.put(p[0], new ArrayList<>());
                indeg.put(p[0], 0);
            }
        }
        return new Plan(names, duration, next, indeg);
    }

    private static List<String> order(Plan p) {
        Map<String, Integer> indeg = new HashMap<>(p.indeg());
        TreeSet<String> ready = new TreeSet<>();
        indeg.forEach((k, v) -> { if (v == 0) ready.add(k); });
        List<String> out = new ArrayList<>();
        while (!ready.isEmpty()) {
            String s = ready.pollFirst();
            out.add(s);
            for (String t : p.next().get(s)) if (indeg.merge(t, -1, Integer::sum) == 0) ready.add(t);
        }
        return out;
    }

    public String solvePart1(String input) {
        Plan p = parse(input);
        List<String> o = order(p);
        long sum = 0;
        for (int i = 0; i < o.size(); i++) sum += (long) (i + 1) * (p.names().indexOf(o.get(i)) + 1);
        return String.valueOf(sum);
    }

    public String solvePart2(String input) {
        Plan p = parse(input);
        Map<String, Long> end = new HashMap<>(), start = new HashMap<>();
        long total = 0;
        for (String s : order(p)) {
            long e = start.getOrDefault(s, 0L) + p.duration().get(s);
            end.put(s, e);
            total = Math.max(total, e);
            for (String t : p.next().get(s)) start.merge(t, e, Math::max);
        }
        return String.valueOf(total);
    }
}
