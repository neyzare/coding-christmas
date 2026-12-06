package fr.codingchristmas.auth;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

/** Au démarrage : supprime les comptes dont le pseudo est interdit (et leurs étoiles, donc leur place au classement). */
@Component
class ForbiddenUsernamePurge implements ApplicationRunner {

    private static final Logger log = LoggerFactory.getLogger(ForbiddenUsernamePurge.class);
    private final JdbcClient jdbc;

    ForbiddenUsernamePurge(JdbcClient jdbc) {
        this.jdbc = jdbc;
    }

    @Override
    @Transactional
    public void run(ApplicationArguments args) {
        record U(long id, String username) {
        }
        for (U u : jdbc.sql("SELECT id, username FROM app_user").query((rs, i) -> new U(rs.getLong("id"), rs.getString("username"))).list()) {
            if (!ForbiddenUsernames.isForbidden(u.username())) continue;
            jdbc.sql("DELETE FROM player_day WHERE user_id = ?").param(u.id()).update();
            jdbc.sql("DELETE FROM app_user WHERE id = ?").param(u.id()).update();
            log.warn("Compte supprimé pour pseudo interdit : {}", u.username());
        }
    }
}
