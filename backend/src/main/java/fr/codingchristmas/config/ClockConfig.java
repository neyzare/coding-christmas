package fr.codingchristmas.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.env.Environment;
import org.springframework.core.env.Profiles;

import java.time.Clock;
import java.time.Duration;
import java.time.LocalDate;
import java.time.ZoneId;

@Configuration
public class ClockConfig {

    public static final ZoneId PARIS = ZoneId.of("Europe/Paris");

    /**
     * Horloge système, sauf en profil dev avec fake-today : on décale alors l'horloge
     * d'un nombre entier de jours, l'heure continue de tourner normalement.
     */
    @Bean
    Clock clock(ChristmasProperties props, Environment env) {
        Clock system = Clock.system(PARIS);
        if (props.fakeToday() == null || !env.acceptsProfiles(Profiles.of("dev"))) {
            return system;
        }
        long days = props.fakeToday().toEpochDay() - LocalDate.now(system).toEpochDay();
        return Clock.offset(system, Duration.ofDays(days));
    }
}
