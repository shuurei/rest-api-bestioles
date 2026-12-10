package io.github.shuurei.bestioles.service;

import io.github.shuurei.bestioles.core.notifier.Notifier;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class AlertService {
    private final List<Notifier> notifiers;

    public AlertService(List<Notifier> notifiers) {
        this.notifiers = List.copyOf(notifiers);
    }

    public void alert(String recipient, String message) {
        notifiers.forEach((notifier) -> notifier.send(recipient, message));
    }
}
