package fr.codingchristmas;

import fr.codingchristmas.auth.ForbiddenUsernames;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.ApplicationRunner;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest(properties = "coding-christmas.fake-today=2026-12-02")
@ActiveProfiles("dev")
@AutoConfigureMockMvc
class ForbiddenUsernamesTest {

    @Autowired MockMvc mvc;
    @Autowired JdbcClient jdbc;
    @Autowired List<ApplicationRunner> runners;

    @Test
    void filterCatchesVariantsWithoutBlockingInnocentNames() {
        for (String bad : List.of("Connard", "C0NNNARD", "gros_con", "le-pd", "xX_fuuuck_Xx", "Admin", "4dm1n", "ENCULE77")) {
            assertThat(ForbiddenUsernames.isForbidden(bad)).as(bad).isTrue();
        }
        for (String ok : List.of("Constantin", "Lutine26", "computer", "Margot", "cocktail", "Scunthorpe", "drapeau", "elfe_bleu")) {
            assertThat(ForbiddenUsernames.isForbidden(ok)).as(ok).isFalse();
        }
    }

    @Test
    void forbiddenUsernameIsRefusedAtRegistration() throws Exception {
        mvc.perform(post("/api/auth/register").contentType(MediaType.APPLICATION_JSON)
                .content("{\"username\":\"Sal0pe\",\"password\":\"sapin-sapin\"}")).andExpect(status().isUnprocessableEntity());
    }

    @Test
    void purgeDeletesExistingAccountAndItsTokenStopsWorking() throws Exception {
        String res = mvc.perform(post("/api/auth/register").contentType(MediaType.APPLICATION_JSON)
                .content("{\"username\":\"futurbanni\",\"password\":\"sapin-sapin\"}")).andReturn().getResponse().getContentAsString();
        String token = "Bearer " + res.replaceAll(".*\"token\":\"([^\"]+)\".*", "$1");
        mvc.perform(get("/api/days/1/input").header("Authorization", token)).andExpect(status().isOk());
        // comme si le mot venait d'être ajouté à la liste : on renomme le compte en base puis on relance la purge
        jdbc.sql("UPDATE app_user SET username = 'merdeux', username_key = 'merdeux' WHERE username = 'futurbanni'").update();
        for (ApplicationRunner r : runners) r.run(null);

        assertThat(jdbc.sql("SELECT COUNT(*) FROM app_user WHERE username = 'merdeux'").query(Integer.class).single()).isZero();
        assertThat(jdbc.sql("SELECT COUNT(*) FROM player_day p LEFT JOIN app_user u ON u.id = p.user_id WHERE u.id IS NULL")
                .query(Integer.class).single()).isZero();
        mvc.perform(get("/api/me").header("Authorization", token)).andExpect(status().isUnauthorized());
    }
}
