package fr.codingchristmas;

import com.fasterxml.jackson.databind.ObjectMapper;
import fr.codingchristmas.puzzle.days.Day01;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;

import java.util.Map;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/** On simule le 2 décembre : jours 1 et 2 ouverts, jour 3 fermé. */
@SpringBootTest(properties = "coding-christmas.fake-today=2026-12-02")
@ActiveProfiles("dev")
@AutoConfigureMockMvc
class ApiSecurityTest {

    @Autowired
    MockMvc mvc;
    @Autowired
    ObjectMapper json;

    String register() throws Exception {
        String body = json.writeValueAsString(Map.of("username", "elfe" + UUID.randomUUID().toString().substring(0, 8),
                "password", "sapin-sapin"));
        String res = mvc.perform(post("/api/auth/register").contentType(MediaType.APPLICATION_JSON).content(body))
                .andExpect(status().isCreated()).andReturn().getResponse().getContentAsString();
        return "Bearer " + json.readTree(res).get("token").asText();
    }

    MockHttpServletRequestBuilder answer(int day, int part, String answer, String token) throws Exception {
        return post("/api/days/" + day + "/answer").header("Authorization", token)
                .contentType(MediaType.APPLICATION_JSON)
                .content(json.writeValueAsString(Map.of("part", part, "answer", answer)));
    }

    @Test
    void calendarIsPublicAndReflectsTheFakeDate() throws Exception {
        mvc.perform(get("/api/days")).andExpect(status().isOk())
                .andExpect(jsonPath("$[1].unlocked").value(true))
                .andExpect(jsonPath("$[2].unlocked").value(false));
    }

    @Test
    void lockedDayIsForbiddenEverywhereEvenWithAToken() throws Exception {
        String token = register();
        mvc.perform(get("/api/days/3")).andExpect(status().isForbidden());
        mvc.perform(get("/api/days/3").header("Authorization", token)).andExpect(status().isForbidden());
        mvc.perform(get("/api/days/3/input").header("Authorization", token)).andExpect(status().isForbidden());
        mvc.perform(answer(3, 1, "42", token)).andExpect(status().isForbidden());
        mvc.perform(get("/api/days/25").header("Authorization", token)).andExpect(status().isNotFound());
    }

    @Test
    void inputAndAnswerRequireAValidToken() throws Exception {
        mvc.perform(get("/api/days/1/input")).andExpect(status().isUnauthorized());
        mvc.perform(answer(1, 1, "42", "Bearer pas.un.jeton")).andExpect(status().isUnauthorized());
        mvc.perform(get("/api/me")).andExpect(status().isUnauthorized());
    }

    @Test
    void eachPlayerGetsHisOwnInput() throws Exception {
        String a = register(), b = register();
        String inA = mvc.perform(get("/api/days/1/input").header("Authorization", a)).andReturn().getResponse().getContentAsString();
        String inB = mvc.perform(get("/api/days/1/input").header("Authorization", b)).andReturn().getResponse().getContentAsString();
        assertThat(inA).isNotBlank().isNotEqualTo(inB);
        // et le même joueur retrouve toujours le même
        assertThat(mvc.perform(get("/api/days/1/input").header("Authorization", a)).andReturn().getResponse()
                .getContentAsString()).isEqualTo(inA);
    }

    @Test
    void fullRoundWithPart2HiddenUntilPart1AndRateLimit() throws Exception {
        String token = register();
        mvc.perform(get("/api/days/1").header("Authorization", token)).andExpect(status().isOk())
                .andExpect(jsonPath("$.part2").doesNotExist());
        mvc.perform(answer(1, 2, "1", token)).andExpect(status().isForbidden());

        String input = mvc.perform(get("/api/days/1/input").header("Authorization", token))
                .andReturn().getResponse().getContentAsString();
        String right = new Day01().solvePart1(input);

        mvc.perform(answer(1, 1, "0", token)).andExpect(status().isOk())
                .andExpect(jsonPath("$.correct").value(false))
                .andExpect(jsonPath("$.hint").value("TOO_LOW"))
                .andExpect(jsonPath("$.retryAfterSeconds").value(60));
        // pendant le délai, même la bonne réponse est refusée
        mvc.perform(answer(1, 1, right, token)).andExpect(status().isTooManyRequests())
                .andExpect(header().exists("Retry-After"));
    }

    @Test
    void burstOfWrongAnswersOnlyGetsOneEvaluated() throws Exception {
        String token = register();
        mvc.perform(get("/api/days/1/input").header("Authorization", token)).andExpect(status().isOk());
        var pool = java.util.concurrent.Executors.newFixedThreadPool(8);
        var codes = new java.util.concurrent.ConcurrentLinkedQueue<Integer>();
        var tasks = new java.util.ArrayList<java.util.concurrent.Callable<Void>>();
        for (int i = 0; i < 20; i++) {
            tasks.add(() -> {
                codes.add(mvc.perform(answer(1, 1, "1", token)).andReturn().getResponse().getStatus());
                return null;
            });
        }
        pool.invokeAll(tasks);
        pool.shutdown();
        assertThat(codes.stream().filter(c -> c == 200).count()).isEqualTo(1);
        assertThat(codes.stream().filter(c -> c == 429).count()).isEqualTo(19);
    }

    @Test
    void rightAnswerGivesAStarAndRevealsPart2() throws Exception {
        String token = register();
        String input = mvc.perform(get("/api/days/2/input").header("Authorization", token))
                .andReturn().getResponse().getContentAsString();
        mvc.perform(answer(2, 1, " " + new fr.codingchristmas.puzzle.days.Day02().solvePart1(input) + " ", token))
                .andExpect(jsonPath("$.correct").value(true));
        mvc.perform(get("/api/days/2").header("Authorization", token))
                .andExpect(jsonPath("$.part2").isNotEmpty())
                .andExpect(jsonPath("$.stars").value(1));
        mvc.perform(get("/api/me").header("Authorization", token)).andExpect(jsonPath("$.stars").value(1));
        mvc.perform(get("/api/leaderboard")).andExpect(status().isOk()).andExpect(jsonPath("$[0].stars").exists());
    }

    @Test
    void usernamesAreUniqueWhateverTheCase() throws Exception {
        String name = "Bob" + UUID.randomUUID().toString().substring(0, 6);
        String a = json.writeValueAsString(Map.of("username", name, "password", "sapin-sapin"));
        String b = json.writeValueAsString(Map.of("username", name.toLowerCase(), "password", "autre-autre"));
        mvc.perform(post("/api/auth/register").contentType(MediaType.APPLICATION_JSON).content(a)).andExpect(status().isCreated());
        mvc.perform(post("/api/auth/register").contentType(MediaType.APPLICATION_JSON).content(b)).andExpect(status().isConflict());
        // la connexion accepte n'importe quelle casse
        String c = json.writeValueAsString(Map.of("username", name.toUpperCase(), "password", "sapin-sapin"));
        mvc.perform(post("/api/auth/login").contentType(MediaType.APPLICATION_JSON).content(c)).andExpect(status().isOk());
    }

    @Test
    void simultaneousFirstRequestsShareOneInput() throws Exception {
        String token = register();
        var pool = java.util.concurrent.Executors.newFixedThreadPool(8);
        var bodies = new java.util.concurrent.ConcurrentLinkedQueue<String>();
        var codes = new java.util.concurrent.ConcurrentLinkedQueue<Integer>();
        var tasks = new java.util.ArrayList<java.util.concurrent.Callable<Void>>();
        for (int i = 0; i < 8; i++) {
            tasks.add(() -> {
                var r = mvc.perform(get("/api/days/2/input").header("Authorization", token)).andReturn().getResponse();
                codes.add(r.getStatus());
                bodies.add(r.getContentAsString());
                return null;
            });
        }
        pool.invokeAll(tasks);
        pool.shutdown();
        assertThat(codes).containsOnly(200);
        assertThat(bodies.stream().distinct().count()).isEqualTo(1);
    }

    @Test
    void tokenSignedWithAnotherKeyIsRejected() throws Exception {
        String token = register();
        String[] parts = token.substring(7).split("\\.");
        String forged = "Bearer " + parts[0] + "." + parts[1] + "." + "A".repeat(parts[2].length());
        mvc.perform(get("/api/days/1/input").header("Authorization", forged)).andExpect(status().isUnauthorized());
        String none = "Bearer " + java.util.Base64.getUrlEncoder().withoutPadding().encodeToString("{\"alg\":\"none\"}".getBytes())
                + "." + parts[1] + ".";
        mvc.perform(get("/api/days/1/input").header("Authorization", none)).andExpect(status().isUnauthorized());
    }
}
