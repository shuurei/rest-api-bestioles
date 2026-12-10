package io.github.shuurei.bestioles.service;

import io.github.shuurei.bestioles.repository.PersonRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ShelterService {
    private final PersonRepository persons;

    public ShelterService(PersonRepository persons) {
        this.persons = persons;
    }

    @Transactional
    public int deactivatePeopleWithoutAnimals() {
        return persons.deactivatePeopleWithoutAnimals();
    }
}
