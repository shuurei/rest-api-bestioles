package io.github.shuurei.bestioles.cycle;

import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class Caretaker {
    private final ResidentRegistry registry;

    public Caretaker(ResidentRegistry registry) {
        this.registry = registry;
    }

    public String careFor(String animal) {
        return animal + " healed";
    }

    public List<String> careRound() {
        return registry.residents().stream().map(this::careFor).toList();
    }
}
