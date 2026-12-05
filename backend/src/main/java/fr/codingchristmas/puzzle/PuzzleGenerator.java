package fr.codingchristmas.puzzle;

/** Un jour du calendrier : génère l'input d'un joueur et calcule ses deux réponses. */
public interface PuzzleGenerator {
    int day();

    String generateInput(long seed);

    String solvePart1(String input);

    String solvePart2(String input);
}
