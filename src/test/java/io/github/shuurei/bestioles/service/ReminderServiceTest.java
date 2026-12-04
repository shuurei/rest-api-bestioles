package io.github.shuurei.bestioles.service;

import io.github.shuurei.bestioles.core.notifier.Notifier;
import org.junit.jupiter.api.Test;
import org.springframework.test.context.ActiveProfiles;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

@ActiveProfiles("test")
class ReminderServiceTest {
    private record SentMessage(
            String recipient,
            String message
    ) {}

    @Test
    void shouldSendVaccinationReminderToPhoneNumber() {
        List<SentMessage> messages = new ArrayList<>();

        Notifier notifier = (to, message) -> messages.add(new SentMessage(to, message));

        ReminderService service = new ReminderService(notifier);
        service.remindVaccination("0710203040", "Erelya");

        assertEquals(
                List.of(new SentMessage(
                        "0710203040",
                        "Reminding : vaccination of Erelya to planifing"
                )),
                messages
        );
    }
}
