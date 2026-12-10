package io.github.shuurei.bestioles.service;

import io.github.shuurei.bestioles.model.Animal;
import io.github.shuurei.bestioles.model.Person;

import java.util.List;

public record PersonDto(Integer id, String firstName, String lastName, Integer age, List<String> animals) {
    public PersonDto {
        animals = List.copyOf(animals);
    }

    public static PersonDto of(Person person) {
        return new PersonDto(
            person.getId(),
            person.getFirstName(),
            person.getLastName(),
            person.getAge(),
            person.getAnimals().stream().map(Animal::getName
        ).sorted().toList());
    }
}
