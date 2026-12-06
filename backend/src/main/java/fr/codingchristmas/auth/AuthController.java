package fr.codingchristmas.auth;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.JwsHeader;
import org.springframework.security.oauth2.jwt.JwtClaimsSet;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.JwtEncoderParameters;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    public record Credentials(
            @NotBlank @Size(min = 3, max = 32) @Pattern(regexp = "[A-Za-z0-9_-]+") String username,
            @NotBlank @Size(min = 8, max = 72) String password) {
    }

    public record TokenResponse(String token, String username) {
    }

    private final UserRepository users;
    private final PasswordEncoder encoder;
    private final JwtEncoder jwtEncoder;
    private final Clock clock;
    // Hash factice : la connexion d'un pseudo inconnu coûte autant qu'un vrai essai
    private final String dummyHash;

    AuthController(UserRepository users, PasswordEncoder encoder, JwtEncoder jwtEncoder, Clock clock) {
        this.users = users;
        this.encoder = encoder;
        this.jwtEncoder = jwtEncoder;
        this.clock = clock;
        this.dummyHash = encoder.encode("pas-un-vrai-mot-de-passe");
    }

    @PostMapping("/register")
    @ResponseStatus(HttpStatus.CREATED)
    TokenResponse register(@Valid @RequestBody Credentials c) {
        if (c.password().getBytes(java.nio.charset.StandardCharsets.UTF_8).length > 72) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Mot de passe trop long.");
        }
        if (ForbiddenUsernames.isForbidden(c.username())) {
            throw new ResponseStatusException(HttpStatus.UNPROCESSABLE_ENTITY, "Ce pseudo n'est pas accepté.");
        }
        if (users.existsByUsernameKey(UserRepository.key(c.username()))) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Ce pseudo est déjà pris.");
        }
        AppUser u = new AppUser();
        u.username = c.username();
        u.usernameKey = UserRepository.key(c.username());
        u.passwordHash = encoder.encode(c.password());
        u.createdAt = clock.instant();
        try {
            users.saveAndFlush(u); // flush ici, pour attraper la violation de contrainte dans ce try
        } catch (DataIntegrityViolationException e) { // deux inscriptions simultanées : la contrainte V2 tranche
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Ce pseudo est déjà pris.");
        }
        return token(u);
    }

    @PostMapping("/login")
    TokenResponse login(@Valid @RequestBody Credentials c) {
        if (c.password().getBytes(java.nio.charset.StandardCharsets.UTF_8).length > 72) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Pseudo ou mot de passe incorrect.");
        }
        AppUser u = users.findByUsernameKey(UserRepository.key(c.username())).orElse(null);
        boolean ok = encoder.matches(c.password(), u == null ? dummyHash : u.passwordHash);
        if (u == null || !ok) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Pseudo ou mot de passe incorrect.");
        }
        return token(u);
    }

    private TokenResponse token(AppUser u) {
        Instant now = Instant.now(); // temps réel, pas l'horloge décalée de fake-today
        JwtClaimsSet claims = JwtClaimsSet.builder()
                .subject(u.id.toString())
                .claim("name", u.username)
                .issuedAt(now)
                .expiresAt(now.plus(Duration.ofDays(30)))
                .build();
        String jwt = jwtEncoder.encode(JwtEncoderParameters.from(JwsHeader.with(MacAlgorithm.HS256).build(), claims))
                .getTokenValue();
        return new TokenResponse(jwt, u.username);
    }
}
