package fr.codingchristmas.play;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import jakarta.persistence.EmbeddedId;
import jakarta.persistence.Entity;

import java.io.Serializable;
import java.time.Instant;

/** L'état d'un joueur pour un jour : son input, les réponses attendues en cache, sa progression. */
@Entity
public class PlayerDay {

    @Embeddable
    public record Key(Long userId, @Column(name = "puzzle_day") Integer day) implements Serializable {
    }

    @EmbeddedId
    public Key id;
    public String input;
    public String answer1;
    public String answer2;
    @Column(name = "part1_at")
    public Instant part1At;
    @Column(name = "part2_at")
    public Instant part2At;
    public int wrongCount;
    public Instant lockedUntil;

    public int stars() {
        return (part1At != null ? 1 : 0) + (part2At != null ? 1 : 0);
    }
}
