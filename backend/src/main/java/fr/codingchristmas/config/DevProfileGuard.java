package fr.codingchristmas.config;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.env.EnvironmentPostProcessor;
import org.springframework.core.Ordered;
import org.springframework.core.env.ConfigurableEnvironment;
import org.springframework.core.env.Profiles;

/**
 * Le profil dev embarque des secrets publics (application-dev.yml) et active fake-today.
 * Activé par erreur en production, il permettrait de forger un jeton pour n'importe quel joueur
 * et d'ouvrir les cases en avance. On refuse donc de démarrer s'il vise autre chose que H2,
 * avant même que Flyway ou la moindre connexion ne soit créée.
 */
public class DevProfileGuard implements EnvironmentPostProcessor, Ordered {

    @Override
    public void postProcessEnvironment(ConfigurableEnvironment env, SpringApplication app) {
        if (env.acceptsProfiles(Profiles.of("dev"))
                && !env.getProperty("spring.datasource.url", "").startsWith("jdbc:h2:")) {
            throw new IllegalStateException("Le profil dev est réservé à la base H2 en mémoire.");
        }
    }

    @Override
    public int getOrder() {
        return Ordered.LOWEST_PRECEDENCE; // après le chargement de application-dev.yml
    }
}
