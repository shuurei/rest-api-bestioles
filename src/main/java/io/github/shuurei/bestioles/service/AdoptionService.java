package io.github.shuurei.bestioles.service;

import io.github.shuurei.bestioles.core.notifier.Notifier;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Service;

import java.time.Clock;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

@Service
public class AdoptionService {
    private final Notifier notifier;
    private final Clock clock;

    public AdoptionService(@Qualifier("smsNotifier") Notifier notifier, Clock clock) {
        this.notifier = notifier;
        this.clock = clock;
    }

    public LocalDate adopter(String animal, String email) {
        LocalDate date = LocalDate.now(clock);
        String dateFormat = date.format(DateTimeFormatter.ofPattern("dd/MM/yyyy"));

        notifier.send(email, String.format("Adoption de %s confirmée le %s", animal, dateFormat));

        return date;
    }
}
