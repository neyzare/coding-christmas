package fr.codingchristmas.calendar;

import fr.codingchristmas.config.ChristmasProperties;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;

import static fr.codingchristmas.config.ClockConfig.PARIS;

/** Seule source de vérité pour savoir si une case est ouverte. Minuit, heure de Paris. */
@Service
public class UnlockService {

    private final Clock clock;
    private final int year;

    public UnlockService(Clock clock, ChristmasProperties props) {
        this.clock = clock;
        this.year = props.year();
    }

    public Instant unlockAt(int day) {
        return LocalDate.of(year, 12, day).atStartOfDay(PARIS).toInstant();
    }

    public boolean isUnlocked(int day) {
        return !clock.instant().isBefore(unlockAt(day));
    }

    /** 404 si le jour n'existe pas, 403 s'il n'est pas encore ouvert. */
    public void requireUnlocked(int day) {
        if (day < 1 || day > 24) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Ce jour n'existe pas.");
        }
        if (!isUnlocked(day)) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Cette case n'est pas encore ouverte.");
        }
    }
}
