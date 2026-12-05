package fr.codingchristmas.puzzle.days;

import fr.codingchristmas.puzzle.PuzzleGenerator;
import org.springframework.stereotype.Component;

import java.util.ArrayDeque;
import java.util.Arrays;
import java.util.PriorityQueue;
import java.util.Random;
import java.util.StringJoiner;

/**
 * Jour 22 : vers le chalet de Bertille. P1 BFS sans raquettes ('~' interdit).
 * P2 Dijkstra sur (case, raquettes aux pieds) : '~' coûte 1 avec raquettes, le reste 2 ; on chausse sur un 'R', on déchausse partout.
 */
@Component
public class Day22 implements PuzzleGenerator {

    public int day() { return 22; }

    public String generateInput(long seed) {
        Random r = new Random(seed);
        int h = 121, w = 161;
        while (true) {
            char[][] g = new char[h][w];
            for (char[] row : g) Arrays.fill(row, '.');
            for (int k = 0; k < 40; k++) { // congères
                int cy = r.nextInt(h), cx = r.nextInt(w), rad = 4 + r.nextInt(16);
                for (int y = Math.max(0, cy - rad); y < Math.min(h, cy + rad); y++)
                    for (int x = Math.max(0, cx - rad); x < Math.min(w, cx + rad); x++)
                        if ((y - cy) * (y - cy) + (x - cx) * (x - cx) < rad * rad) g[y][x] = '~';
            }
            int bx = w / 2 + r.nextInt(9) - 4; // une grande bande de neige profonde coupe la vallée en deux
            for (int y = 0; y < h; y++) for (int x = bx - 6; x <= bx + 6; x++) g[y][x] = '~';
            int gap = r.nextBoolean() ? r.nextInt(8) : h - 1 - r.nextInt(8);
            for (int x = bx - 6; x <= bx + 6; x++) g[gap][x] = '.';
            for (int y = 0; y < h; y++) for (int x = 0; x < w; x++) if (g[y][x] == '.' && r.nextDouble() < 0.12) g[y][x] = '#';
            for (int x = bx - 6; x <= bx + 6; x++) g[gap][x] = '.';
            for (int k = 0; k < 4; k++) g[r.nextInt(h)][r.nextInt(bx - 8)] = 'R';
            g[h / 2 + r.nextInt(20) - 10][2 + r.nextInt(10)] = 'S';
            g[h / 2 + r.nextInt(20) - 10][w - 3 - r.nextInt(10)] = 'B';
            StringJoiner out = new StringJoiner("\n");
            for (char[] row : g) out.add(new String(row));
            String input = out.toString();
            int p1 = Integer.parseInt(solvePart1(input));
            if (p1 >= 0 && Long.parseLong(solvePart2(input)) < p1) return input; // les raquettes doivent servir
        }
    }

    private static char[][] grid(String input) {
        return input.lines().map(String::toCharArray).toArray(char[][]::new);
    }

    private static int[] find(char[][] g, char c) {
        for (int y = 0; y < g.length; y++) for (int x = 0; x < g[0].length; x++) if (g[y][x] == c) return new int[]{y, x};
        throw new IllegalArgumentException("pas de " + c);
    }

    private static final int[] DY = {1, -1, 0, 0}, DX = {0, 0, 1, -1};

    public String solvePart1(String input) {
        char[][] g = grid(input);
        int[] s = find(g, 'S'), b = find(g, 'B');
        int[][] d = new int[g.length][g[0].length];
        for (int[] row : d) Arrays.fill(row, -1);
        d[s[0]][s[1]] = 0;
        ArrayDeque<int[]> q = new ArrayDeque<>();
        q.add(s);
        while (!q.isEmpty()) {
            int[] c = q.poll();
            for (int k = 0; k < 4; k++) {
                int y = c[0] + DY[k], x = c[1] + DX[k];
                if (y < 0 || x < 0 || y >= g.length || x >= g[0].length || g[y][x] == '#' || g[y][x] == '~' || d[y][x] >= 0) continue;
                d[y][x] = d[c[0]][c[1]] + 1;
                q.add(new int[]{y, x});
            }
        }
        return String.valueOf(d[b[0]][b[1]]);
    }

    public String solvePart2(String input) {
        char[][] g = grid(input);
        int h = g.length, w = g[0].length;
        int[] s = find(g, 'S'), b = find(g, 'B');
        long[][][] d = new long[2][h][w];
        for (long[][] layer : d) for (long[] row : layer) Arrays.fill(row, Long.MAX_VALUE);
        PriorityQueue<long[]> pq = new PriorityQueue<>((p, q) -> Long.compare(p[0], q[0]));
        d[0][s[0]][s[1]] = 0;
        pq.add(new long[]{0, 0, s[0], s[1]});
        while (!pq.isEmpty()) {
            long[] cur = pq.poll();
            int shoes = (int) cur[1], y = (int) cur[2], x = (int) cur[3];
            if (cur[0] > d[shoes][y][x]) continue;
            if (y == b[0] && x == b[1]) return String.valueOf(cur[0]);
            // chausser (sur un R) ou déchausser : gratuit
            int other = 1 - shoes;
            if ((shoes == 1 || g[y][x] == 'R') && cur[0] < d[other][y][x]) {
                d[other][y][x] = cur[0];
                pq.add(new long[]{cur[0], other, y, x});
            }
            for (int k = 0; k < 4; k++) {
                int ny = y + DY[k], nx = x + DX[k];
                if (ny < 0 || nx < 0 || ny >= h || nx >= w || g[ny][nx] == '#') continue;
                long step;
                if (g[ny][nx] == '~') { if (shoes == 0) continue; step = 1; }
                else step = shoes == 1 ? 2 : 1;
                long nd = cur[0] + step;
                if (nd < d[shoes][ny][nx]) {
                    d[shoes][ny][nx] = nd;
                    pq.add(new long[]{nd, shoes, ny, nx});
                }
            }
        }
        return "-1";
    }
}
