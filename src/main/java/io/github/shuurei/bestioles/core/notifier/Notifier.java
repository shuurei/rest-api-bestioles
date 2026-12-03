package io.github.shuurei.bestioles.core.notifier;

public interface Notifier {
    void send(String to, String message);
}
