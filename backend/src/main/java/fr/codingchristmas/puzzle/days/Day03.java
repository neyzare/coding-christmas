package fr.codingchristmas.puzzle.days;

import fr.codingchristmas.puzzle.PuzzleGenerator;
import org.springframework.stereotype.Component;

import java.util.Comparator;
import java.util.List;
import java.util.Random;
import java.util.StringJoiner;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.IntStream;

/**
 * Jour 3 : les lettres du tapis n° 3. Tri par tournée puis par âge, ordre d'arrivée en cas d'égalité.
 * Partie 2 : nombre d'échanges de lettres voisines = nombre d'inversions (tri fusion, O(n log n)).
 */
@Component
public class Day03 implements PuzzleGenerator {

    private static final Pattern LINE = Pattern.compile("(.+), tournée (\\d+), (\\d+) ans");
    private static final String[] NAMES = {
            "Lison", "Marius", "Anaïs", "Noé", "Jade", "Rose", "Gabin", "Inès", "Léon", "Mila", "Sacha", "Zoé",
            "Basile", "Capucine", "Éliott", "Margaux", "Timothée", "Héloïse", "Jules", "Louise", "Nino", "Ambre",
            "Achille", "Suzanne", "Oscar", "Romane", "Victor", "Clémence", "Aurèle", "Lou", "Paul", "Céleste"};

    private record Letter(int arrival, int round, int age) {
    }

    private static final Comparator<Letter> ORDER =
            Comparator.comparingInt(Letter::round).thenComparingInt(Letter::age);

    public int day() {
        return 3;
    }

    public String generateInput(long seed) {
        Random rnd = new Random(seed);
        StringJoiner out = new StringJoiner("\n");
        int letters = 18_000 + rnd.nextInt(4_000);
        for (int i = 0; i < letters; i++) {
            out.add("%s, tournée %d, %d ans".formatted(
                    NAMES[rnd.nextInt(NAMES.length)], 1 + rnd.nextInt(40), 3 + rnd.nextInt(10)));
        }
        return out.toString();
    }

    public String solvePart1(String input) {
        List<Letter> sorted = parse(input).stream().sorted(ORDER).toList(); // tri stable
        return String.valueOf(IntStream.range(0, sorted.size())
                .mapToLong(i -> (long) (i + 1) * sorted.get(i).arrival()).sum());
    }

    public String solvePart2(String input) {
        Letter[] a = parse(input).toArray(Letter[]::new);
        return String.valueOf(countInversions(a, new Letter[a.length], 0, a.length));
    }

    private static List<Letter> parse(String input) {
        List<String> lines = input.lines().toList();
        return IntStream.range(0, lines.size()).mapToObj(i -> {
            Matcher m = LINE.matcher(lines.get(i));
            if (!m.matches()) throw new IllegalArgumentException("Ligne illisible : " + lines.get(i));
            return new Letter(i + 1, Integer.parseInt(m.group(2)), Integer.parseInt(m.group(3)));
        }).toList();
    }

    /** Tri fusion sur [from, to) qui compte les paires strictement mal ordonnées. */
    private static long countInversions(Letter[] a, Letter[] tmp, int from, int to) {
        if (to - from < 2) return 0;
        int mid = (from + to) >>> 1;
        long inv = countInversions(a, tmp, from, mid) + countInversions(a, tmp, mid, to);
        int i = from, j = mid, k = from;
        while (i < mid && j < to) {
            if (ORDER.compare(a[j], a[i]) < 0) {
                inv += mid - i;
                tmp[k++] = a[j++];
            } else {
                tmp[k++] = a[i++];
            }
        }
        while (i < mid) tmp[k++] = a[i++];
        while (j < to) tmp[k++] = a[j++];
        System.arraycopy(tmp, from, a, from, to - from);
        return inv;
    }
}
