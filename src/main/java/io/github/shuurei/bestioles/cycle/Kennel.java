package io.github.shuurei.bestioles.cycle;

import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class Kennel {
    private final Caretaker caretaker;
    private final ResidentRegistry registry;

    public Kennel(Caretaker caretaker, ResidentRegistry registry) {
        this.caretaker = caretaker;
        this.registry = registry;
    }

    public List<String> residents() {
        return registry.residents();
    }

    public String admit(String animal) {
        return caretaker.careFor(animal);
    }
}
