package fr.codingchristmas.puzzle.days;

import fr.codingchristmas.puzzle.PuzzleGenerator;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Random;
import java.util.StringJoiner;

/** Jour 19 : la vitesse des tapis. P1 heures à vitesse donnée, P2 vitesse minimale (recherche dichotomique sur la réponse). */
@Component
public class Day19 implements PuzzleGenerator {

    public int day() { return 19; }

    public String generateInput(long seed) {
        Random r = new Random(seed);
        int n = 5000;
        StringJoiner out = new StringJoiner("\n");
        out.add("vitesse " + (100_000 + r.nextInt(900_000)));
        out.add("heures " + (n + r.nextInt(3 * n)));
        for (int i = 0; i < n; i++) out.add(String.valueOf(1 + r.nextInt(1_000_000_000)));
        return out.toString();
    }

    private record Data(long speed, long hours, long[] piles) {
    }

    private static Data parse(String input) {
        List<String> l = input.lines().filter(s -> !s.isBlank()).toList();
        return new Data(Long.parseLong(l.get(0).split(" ")[1]), Long.parseLong(l.get(1).split(" ")[1]),
                l.subList(2, l.size()).stream().mapToLong(Long::parseLong).toArray());
    }

    private static long hours(long[] piles, long v) {
        long h = 0;
        for (long p : piles) h += (p + v - 1) / v;
        return h;
    }

    public String solvePart1(String input) {
        Data d = parse(input);
        return String.valueOf(hours(d.piles(), d.speed()));
    }

    public String solvePart2(String input) {
        Data d = parse(input);
        long lo = 1, hi = 0;
        for (long p : d.piles()) hi = Math.max(hi, p);
        while (lo < hi) {
            long mid = (lo + hi) / 2;
            if (hours(d.piles(), mid) <= d.hours()) hi = mid; else lo = mid + 1;
        }
        return String.valueOf(lo);
    }
}
