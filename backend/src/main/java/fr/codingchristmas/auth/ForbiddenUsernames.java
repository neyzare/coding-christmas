package fr.codingchristmas.auth;

import org.springframework.core.io.ClassPathResource;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.text.Normalizer;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;

/** Liste de pseudos-interdits.txt. ponytail: liste fixe, contournable avec de l'imagination ; la purge au démarrage rattrape les oublis une fois le mot ajouté. */
public final class ForbiddenUsernames {

    private static final List<String> LINES = load();
    private static final List<String> ANYWHERE = LINES.stream().filter(l -> !l.startsWith("=")).map(ForbiddenUsernames::normalize).toList();
    private static final List<String> WHOLE = LINES.stream().filter(l -> l.startsWith("=")).map(l -> normalize(l.substring(1))).toList();

    private ForbiddenUsernames() {
    }

    public static boolean isForbidden(String username) {
        String all = normalize(username);
        if (ANYWHERE.stream().anyMatch(all::contains) || WHOLE.contains(all)) return true;
        return Arrays.stream(username.split("[-_]+")).map(ForbiddenUsernames::normalize).anyMatch(WHOLE::contains);
    }

    /** minuscules, sans accents, leet traduit, sans - ni _, lettres répétées réduites à une. */
    static String normalize(String s) {
        String t = Normalizer.normalize(s.toLowerCase(Locale.ROOT), Normalizer.Form.NFD).replaceAll("\\p{M}", "");
        StringBuilder b = new StringBuilder();
        for (char c : t.toCharArray()) {
            c = switch (c) {
                case '0' -> 'o';
                case '1' -> 'i';
                case '3' -> 'e';
                case '4' -> 'a';
                case '5' -> 's';
                case '7' -> 't';
                default -> c;
            };
            if (c == '-' || c == '_' || c == ' ') continue;
            if (b.isEmpty() || b.charAt(b.length() - 1) != c) b.append(c);
        }
        return b.toString();
    }

    private static List<String> load() {
        try (var in = new ClassPathResource("pseudos-interdits.txt").getInputStream()) {
            return new String(in.readAllBytes(), StandardCharsets.UTF_8).lines()
                    .map(String::strip).filter(l -> !l.isEmpty() && !l.startsWith("#")).toList();
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }
}
