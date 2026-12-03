package io.github.shuurei.bestioles.service;

import io.github.shuurei.bestioles.core.notifier.Notifier;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Service;

@Service
public class ReminderService {
    private final Notifier notifier;

    public ReminderService(@Qualifier("smsNotifier") Notifier notifier) {
        this.notifier = notifier;
    }

    public void remindVaccination(String phoneNumber, String animal) {
        notifier.send(phoneNumber, String.format("Reminding : vaccination of %s to planifing", animal));
    }
}
