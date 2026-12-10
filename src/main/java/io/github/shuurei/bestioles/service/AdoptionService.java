package io.github.shuurei.bestioles.service;

import io.github.shuurei.bestioles.core.notifier.Notifier;
import io.github.shuurei.bestioles.model.Animal;
import io.github.shuurei.bestioles.model.Person;
import io.github.shuurei.bestioles.repository.AnimalRepository;
import io.github.shuurei.bestioles.repository.PersonRepository;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

@Service
public class AdoptionService {
    private final PersonRepository personRepo;
    private final AnimalRepository animalRepo;

    private final Notifier notifier;
    private final Clock clock;

    public AdoptionService(
        @Qualifier("smsNotifier") Notifier notifier,
        Clock clock,
        AnimalRepository animalRepo,
        PersonRepository personRepo
    ) {
        this.notifier = notifier;
        this.clock = clock;
        this.animalRepo = animalRepo;
        this.personRepo = personRepo;
    }

    @Transactional
    public LocalDate adopt(Integer personId, Integer animalId) {
        Person person = personRepo.findById(personId).orElseThrow();
        Animal animal = animalRepo.findById(animalId).orElseThrow();
        person.getAnimals().add(animal);

        LocalDate date = LocalDate.now(clock);
        String formattedDate = date.format(DateTimeFormatter.ofPattern("dd/MM/yyyy"));

        notifier.send(
            person.getUsername(),
            String.format("Adoption of %s confirmed on %s", animal.getName(), formattedDate)
        );

        return date;
    }
}
