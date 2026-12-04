package io.github.shuurei.bestioles.service;

import io.github.shuurei.bestioles.core.notifier.Notifier;
import org.junit.jupiter.api.Test;
import org.springframework.test.context.ActiveProfiles;

import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

@ActiveProfiles("test")
public class AdoptionServiceTest {
    @Test
    void shouldReturnAdoptionDateAndConfirmation() {
        List<String> messages = new ArrayList<>();

        Notifier notifier = (to, msg) -> messages.add(to + " | " + msg);

        Clock clock = Clock.fixed(
                Instant.parse("2026-12-31T23:30:00Z"),
                ZoneId.of("Europe/Paris")
        );

        AdoptionService service = new AdoptionService(notifier, clock);

        LocalDate date = service.adopter("Erelya", "0x27@github.com");

        assertEquals(LocalDate.of(2027, 1, 1), date);
        assertEquals(List.of("0x27@github.com | Adoption de Erelya confirmée le 01/01/2027"), messages);
    }
}
