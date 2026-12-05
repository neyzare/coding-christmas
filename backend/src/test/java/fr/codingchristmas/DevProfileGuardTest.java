package fr.codingchristmas;

import org.junit.jupiter.api.Test;
import org.springframework.boot.builder.SpringApplicationBuilder;

import static org.assertj.core.api.Assertions.assertThatThrownBy;

/** Le profil dev (secrets publics, fake-today) refuse de démarrer sur une vraie base. */
class DevProfileGuardTest {

    @Test
    void devProfileRefusesANonH2Database() {
        assertThatThrownBy(() -> new SpringApplicationBuilder(CodingChristmasApplication.class)
                .profiles("dev")
                // en argument de ligne de commande : prioritaire sur application-dev.yml
                .run("--spring.datasource.url=jdbc:postgresql://localhost:1/christmas", "--server.port=0").close())
                .hasStackTraceContaining("Le profil dev est réservé à la base H2");
    }
}
