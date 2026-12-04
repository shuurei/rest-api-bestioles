package io.github.shuurei.bestioles.service;

import io.github.shuurei.bestioles.core.notifier.Notifier;
import org.junit.jupiter.api.Test;
import org.springframework.test.context.ActiveProfiles;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;

@ActiveProfiles("test")
class AlertServiceTest {
    private record SentMessage(
            String recipient,
            String message
    ) {}

    @Test
    void shouldSendUnchangedMessageToNotifiers() {
        List<SentMessage> firstMessages = new ArrayList<>();
        List<SentMessage> secondMessages = new ArrayList<>();

        Notifier firstNotifier = (to, message) -> firstMessages.add(new SentMessage(to, message));
        Notifier secondNotifier = (to, message) -> secondMessages.add(new SentMessage(to, message));

        AlertService service = new AlertService(List.of(firstNotifier, secondNotifier));

        String recipient = "0x27@github.com";
        String message = "Alert: shelter at 100% capacity !";

        service.alert(recipient, message);

        List<SentMessage> expectedMessages = List.of(new SentMessage(recipient, message));

        assertEquals(expectedMessages, firstMessages);
        assertEquals(expectedMessages, secondMessages);
    }

    @Test
    void shouldSendMessageWhenOnlyOneNotifierIsAvailable() {
        List<SentMessage> messages = new ArrayList<>();

        Notifier notifier = (to, message) -> messages.add(new SentMessage(to, message));

        AlertService service = new AlertService(List.of(notifier));
        service.alert("0710203040", "Shelter closing soon");

        assertEquals(List.of(new SentMessage("0710203040", "Shelter closing soon")), messages);
    }

    @Test
    void shouldNotFailWhenNoNotifierIsAvailable() {
        AlertService service = new AlertService(List.of());

        assertDoesNotThrow(() -> service.alert("0x27@github.com", "Shelter closing soon"));
    }
}
