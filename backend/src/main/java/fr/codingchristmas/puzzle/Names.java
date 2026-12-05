package fr.codingchristmas.puzzle;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Random;

/** Noms de lieux et de postes, prononçables, uniques, pour les générateurs. */
public final class Names {
    private static final String[] SYL = {"bri", "mo", "tal", "va", "ru", "ne", "cor", "li", "pa", "sel", "fo", "ra",
            "du", "mi", "ber", "go", "lan", "te", "vi", "zo", "ca", "pel", "nu", "ro"};

    private Names() {
    }

    public static List<String> unique(int count, Random r) {
        List<String> out = new ArrayList<>(count);
        int n = SYL.length;
        for (int i = 0; i < count; i++) {
            String s = SYL[i % n] + SYL[(i / n) % n] + (i >= n * n ? SYL[(i / (n * n)) % n] : "");
            out.add(i >= n * n * n ? s + (i / (n * n * n)) : s);
        }
        Collections.shuffle(out, r);
        return out;
    }
}
