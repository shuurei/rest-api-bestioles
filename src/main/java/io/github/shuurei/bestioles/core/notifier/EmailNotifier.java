package io.github.shuurei.bestioles.core.notifier;

import io.github.shuurei.bestioles.config.ShelterProperties;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.annotation.Primary;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;

@Component
@Primary
@Profile("!dev")
public class EmailNotifier implements Notifier {
    private final static Logger log = LoggerFactory.getLogger(EmailNotifier.class);
    private final ShelterProperties properties;

    public EmailNotifier(ShelterProperties properties) {
        this.properties = properties;
    }

    @Override
    public void send(String to, String message) {
        log.info("[E-MAIL / {}] {} <- {}", properties.contactEmail(), to, message);
    }
}
