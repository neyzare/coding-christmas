package fr.codingchristmas.play;

import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;

import java.util.List;

public interface PlayerDayRepository extends JpaRepository<PlayerDay, PlayerDay.Key> {
    List<PlayerDay> findByIdUserId(Long userId);

    /** Crée la ligne si elle n'existe pas encore. Deux premières requêtes simultanées ne se heurtent plus (H2 le gère en mode PostgreSQL). */
    @Modifying
    @Query(nativeQuery = true, value = """
            INSERT INTO player_day (user_id, puzzle_day, input, answer1, answer2, wrong_count)
            VALUES (:userId, :day, :input, :answer1, :answer2, 0)
            ON CONFLICT DO NOTHING""")
    void insertIfAbsent(long userId, int day, String input, String answer1, String answer2);

    /** SELECT ... FOR UPDATE : sérialise les soumissions d'un joueur sur un jour (anti-spam). */
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select p from PlayerDay p where p.id = :id")
    PlayerDay findForUpdate(PlayerDay.Key id);
}
