package io.github.shuurei.bestioles.core.notifier;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

@Component("smsNotifier")
public class SMSNotifier implements Notifier {
    private final static Logger log = LoggerFactory.getLogger(SMSNotifier.class);

    @Override
    public void send(String to, String message) {
        log.info("[SMS] {} <- {}", to, message);
    }
}
