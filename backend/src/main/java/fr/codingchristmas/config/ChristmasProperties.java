package fr.codingchristmas.config;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.validation.annotation.Validated;

import java.time.LocalDate;

@Validated
@ConfigurationProperties("coding-christmas")
public record ChristmasProperties(
        int year,
        LocalDate fakeToday,
        @NotBlank @Size(min = 32) String jwtSecret,
        @NotBlank @Size(min = 32) String seedSecret) {
}
