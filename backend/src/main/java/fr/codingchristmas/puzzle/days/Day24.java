package fr.codingchristmas.puzzle.days;

import fr.codingchristmas.puzzle.PuzzleGenerator;
import org.springframework.stereotype.Component;

import java.util.ArrayDeque;
import java.util.Arrays;
import java.util.Random;
import java.util.StringJoiner;

/** Jour 24 : la tournée. BFS entre l'atelier et chaque maison (jour 12), puis P1 ordre alphabétique, P2 meilleur ordre (DP sur sous-ensembles). */
@Component
public class Day24 implements PuzzleGenerator {

    public int day() { return 24; }

    public String generateInput(long seed) {
        Random r = new Random(seed);
        int h = 81, w = 121;
        char[][] g = new char[h][w];
        for (int y = 0; y < h; y++)
            for (int x = 0; x < w; x++) g[y][x] = (y == 0 || x == 0 || y == h - 1 || x == w - 1 || r.nextDouble() < 0.27) ? '#' : '.';
        int sy, sx;
        do { sy = 1 + r.nextInt(h - 2); sx = 1 + r.nextInt(w - 2); } while (g[sy][sx] != '.');
        g[sy][sx] = '@';
        int[][] d = bfs(g, sy, sx);
        for (char c = 'a'; c <= 'o'; ) {
            int y = 1 + r.nextInt(h - 2), x = 1 + r.nextInt(w - 2);
            if (g[y][x] == '.' && d[y][x] > 0) g[y][x] = c++;
        }
        StringJoiner out = new StringJoiner("\n");
        for (char[] row : g) out.add(new String(row));
        return out.toString();
    }

    static int[][] bfs(char[][] g, int sy, int sx) {
        int[][] d = new int[g.length][g[0].length];
        for (int[] row : d) Arrays.fill(row, -1);
        d[sy][sx] = 0;
        ArrayDeque<int[]> q = new ArrayDeque<>();
        q.add(new int[]{sy, sx});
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

    /** Matrice des distances : indice 0 = atelier, puis les maisons dans l'ordre alphabétique. */
    private static int[][] matrix(String input) {
        char[][] g = input.lines().map(String::toCharArray).toArray(char[][]::new);
        StringBuilder labels = new StringBuilder("@");
        for (char c = 'a'; c <= 'z'; c++) for (char[] row : g) if (new String(row).indexOf(c) >= 0) { labels.append(c); break; }
        int k = labels.length();
        int[][] pos = new int[k][];
        for (int y = 0; y < g.length; y++) for (int x = 0; x < g[0].length; x++) {
            int i = labels.indexOf(String.valueOf(g[y][x]));
            if (i >= 0 && g[y][x] != '.' && g[y][x] != '#') pos[i] = new int[]{y, x};
        }
        int[][] m = new int[k][k];
        for (int i = 0; i < k; i++) {
            int[][] d = bfs(g, pos[i][0], pos[i][1]);
            for (int j = 0; j < k; j++) m[i][j] = d[pos[j][0]][pos[j][1]];
        }
        return m;
    }

    public String solvePart1(String input) {
        int[][] m = matrix(input);
        long total = 0;
        for (int i = 0; i < m.length; i++) total += m[i][(i + 1) % m.length];
        return String.valueOf(total);
    }

    public String solvePart2(String input) {
        int[][] m = matrix(input);
        int k = m.length - 1, full = (1 << k) - 1;
        long[][] best = new long[1 << k][k];
        for (long[] row : best) Arrays.fill(row, Long.MAX_VALUE / 2);
        for (int j = 0; j < k; j++) best[1 << j][j] = m[0][j + 1];
        for (int mask = 1; mask <= full; mask++)
            for (int j = 0; j < k; j++) {
                if ((mask >> j & 1) == 0 || best[mask][j] >= Long.MAX_VALUE / 2) continue;
                for (int nx = 0; nx < k; nx++) {
                    if ((mask >> nx & 1) != 0) continue;
                    int nm = mask | 1 << nx;
                    best[nm][nx] = Math.min(best[nm][nx], best[mask][j] + m[j + 1][nx + 1]);
                }
            }
        long ans = Long.MAX_VALUE;
        for (int j = 0; j < k; j++) ans = Math.min(ans, best[full][j] + m[j + 1][0]);
        return String.valueOf(ans);
    }
}
