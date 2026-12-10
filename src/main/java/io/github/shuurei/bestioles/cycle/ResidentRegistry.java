package io.github.shuurei.bestioles.cycle;

import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class ResidentRegistry {
    public List<String> residents() {
        return List.of("Ricky", "Choco", "Aether");
    }
}
