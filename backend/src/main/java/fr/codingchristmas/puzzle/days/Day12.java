package fr.codingchristmas.puzzle.days;

import fr.codingchristmas.puzzle.PuzzleGenerator;
import org.springframework.stereotype.Component;

import java.util.ArrayDeque;
import java.util.Arrays;
import java.util.Random;
import java.util.StringJoiner;

/** Jour 12 : la grange enneigée. P1 BFS de S à la sortie la plus proche, P2 somme des distances des lutins (BFS multi-sources depuis les sorties). */
@Component
public class Day12 implements PuzzleGenerator {

    public int day() { return 12; }

    public String generateInput(long seed) {
        Random r = new Random(seed);
        int h = 161, w = 201;
        char[][] g = new char[h][w];
        for (int y = 0; y < h; y++)
            for (int x = 0; x < w; x++) g[y][x] = (y == 0 || x == 0 || y == h - 1 || x == w - 1 || r.nextDouble() < 0.3) ? '#' : '.';
        for (int k = 0; k < 6; k++) g[1 + r.nextInt(h - 2)][1 + r.nextInt(w - 2)] = 'E';
        int[][] d = distances(g);
        int placed = 0;
        boolean start = false;
        while (placed < 3000 || !start) {
            int y = 1 + r.nextInt(h - 2), x = 1 + r.nextInt(w - 2);
            if (g[y][x] != '.' || d[y][x] < 0) continue;
            if (!start) { g[y][x] = 'S'; start = true; } else { g[y][x] = 'L'; placed++; }
        }
        StringJoiner out = new StringJoiner("\n");
        for (char[] row : g) out.add(new String(row));
        return out.toString();
    }

    /** Distance de chaque case à la sortie la plus proche, -1 si inaccessible. */
    static int[][] distances(char[][] g) {
        int[][] d = new int[g.length][g[0].length];
        ArrayDeque<int[]> q = new ArrayDeque<>();
        for (int y = 0; y < g.length; y++) {
            Arrays.fill(d[y], -1);
            for (int x = 0; x < g[0].length; x++) if (g[y][x] == 'E') { d[y][x] = 0; q.add(new int[]{y, x}); }
        }
        int[] dy = {1, -1, 0, 0}, dx = {0, 0, 1, -1};
        while (!q.isEmpty()) {
            int[] c = q.poll();
            for (int k = 0; k < 4; k++) {
                int y = c[0] + dy[k], x = c[1] + dx[k];
                if (y >= 0 && x >= 0 && y < g.length && x < g[0].length && g[y][x] != '#' && d[y][x] < 0) {
                    d[y][x] = d[c[0]][c[1]] + 1;
                    q.add(new int[]{y, x});
                }
            }
        }
        return d;
    }

    private static char[][] grid(String input) {
        return input.lines().map(String::toCharArray).toArray(char[][]::new);
    }

    public String solvePart1(String input) {
        char[][] g = grid(input);
        int[][] d = distances(g);
        for (int y = 0; y < g.length; y++) for (int x = 0; x < g[0].length; x++) if (g[y][x] == 'S') return String.valueOf(d[y][x]);
        throw new IllegalArgumentException("pas de S");
    }

    public String solvePart2(String input) {
        char[][] g = grid(input);
        int[][] d = distances(g);
        long sum = 0;
        for (int y = 0; y < g.length; y++) for (int x = 0; x < g[0].length; x++) if (g[y][x] == 'L') sum += d[y][x];
        return String.valueOf(sum);
    }
}
