package io.github.shuurei.bestioles.service;

import io.github.shuurei.bestioles.model.Animal;
import io.github.shuurei.bestioles.model.Sex;

public record AnimalDto(Integer id, String name, Sex sex, String color, String species) {
    public static AnimalDto of(Animal animal) {
        return new AnimalDto(
            animal.getId(),
            animal.getName(),
            animal.getSex(),
            animal.getColor(),
            animal.getSpecies().getCommonName()
        );
    }
}
