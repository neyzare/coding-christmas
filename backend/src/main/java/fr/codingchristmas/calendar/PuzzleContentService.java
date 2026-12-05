package fr.codingchristmas.calendar;

import org.springframework.core.io.ClassPathResource;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.io.IOException;
import java.nio.charset.StandardCharsets;

/** Lit les énoncés embarqués dans le jar (puzzles/day-XX/*.md). N'est appelé qu'après UnlockService. */
@Service
public class PuzzleContentService {

    public String read(int day, String file) {
        ClassPathResource res = new ClassPathResource("puzzles/day-%02d/%s".formatted(day, file));
        if (!res.exists()) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Cette énigme n'est pas encore écrite.");
        }
        try {
            return res.getContentAsString(StandardCharsets.UTF_8);
        } catch (IOException e) {
            throw new IllegalStateException(e);
        }
    }
}
