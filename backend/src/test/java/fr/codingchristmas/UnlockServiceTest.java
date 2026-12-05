package fr.codingchristmas;

import fr.codingchristmas.calendar.UnlockService;
import fr.codingchristmas.config.ChristmasProperties;
import org.junit.jupiter.api.Test;
import org.springframework.web.server.ResponseStatusException;

import java.time.Clock;
import java.time.LocalDateTime;

import static fr.codingchristmas.config.ClockConfig.PARIS;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class UnlockServiceTest {

    static UnlockService at(String parisDateTime) {
        Clock clock = Clock.fixed(LocalDateTime.parse(parisDateTime).atZone(PARIS).toInstant(), PARIS);
        return new UnlockService(clock, new ChristmasProperties(2026, null, "x".repeat(32), "s".repeat(32)));
    }

    @Test
    void nothingOpenOnNovember30th2359() {
        UnlockService u = at("2026-11-30T23:59:59");
        assertThat(u.isUnlocked(1)).isFalse();
        assertThatThrownBy(() -> u.requireUnlocked(1)).isInstanceOf(ResponseStatusException.class)
                .hasMessageContaining("403");
    }

    @Test
    void dayOneOpensAtMidnightParisNotUtc() {
        assertThat(at("2026-12-01T00:00:00").isUnlocked(1)).isTrue();
        assertThat(at("2026-12-01T00:00:00").isUnlocked(2)).isFalse();
        // 23h30 UTC le 30/11 = 00h30 à Paris : ouvert. 22h30 UTC = 23h30 à Paris : fermé.
        UnlockService utcLate = new UnlockService(
                Clock.fixed(java.time.Instant.parse("2026-11-30T22:30:00Z"), PARIS),
                new ChristmasProperties(2026, null, "x".repeat(32), "s".repeat(32)));
        assertThat(utcLate.isUnlocked(1)).isFalse();
    }

    @Test
    void dayFourteenWaitsForItsMidnight() {
        assertThat(at("2026-12-13T23:59:59").isUnlocked(14)).isFalse();
        assertThat(at("2026-12-14T00:00:00").isUnlocked(14)).isTrue();
    }

    @Test
    void everythingStaysOpenOnChristmasAndAfter() {
        for (String t : new String[]{"2026-12-24T00:00:00", "2026-12-25T12:00:00", "2027-03-01T08:00:00"}) {
            assertThat(at(t).isUnlocked(24)).as(t).isTrue();
        }
        assertThat(at("2026-12-23T23:59:59").isUnlocked(24)).isFalse();
    }

    @Test
    void outOfRangeDaysAre404() {
        UnlockService u = at("2026-12-25T00:00:00");
        assertThatThrownBy(() -> u.requireUnlocked(0)).hasMessageContaining("404");
        assertThatThrownBy(() -> u.requireUnlocked(25)).hasMessageContaining("404");
    }
}
