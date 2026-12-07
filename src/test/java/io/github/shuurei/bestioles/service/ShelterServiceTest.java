package io.github.shuurei.bestioles.service;

import io.github.shuurei.bestioles.model.Animal;
import io.github.shuurei.bestioles.model.Person;
import io.github.shuurei.bestioles.repository.AnimalRepository;
import io.github.shuurei.bestioles.repository.PersonRepository;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.support.TransactionTemplate;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
@ActiveProfiles("test")
class ShelterServiceTest {
    private final ShelterService shelter;
    private final AdoptionService adoptions;
    private final PersonRepository persons;
    private final AnimalRepository animals;
    private final TransactionTemplate transactions;

    private boolean originalActive;
    private boolean originallyOwnedCaramel;
    private boolean stateCaptured;

    @Autowired
    public ShelterServiceTest(
        ShelterService shelter,
        AdoptionService adoptions,
        PersonRepository persons,
        AnimalRepository animals,
        PlatformTransactionManager transactionManager
    ) {
        this.shelter = shelter;
        this.adoptions = adoptions;
        this.persons = persons;
        this.animals = animals;

        this.transactions = new TransactionTemplate(transactionManager);
    }

    @BeforeEach
    void preparePerson() {
        transactions.executeWithoutResult(status -> {
            Person person = persons.findById(1).orElseThrow();
            Animal animal = animals.findById(3).orElseThrow();

            originalActive = person.isActive();
            originallyOwnedCaramel = person.getAnimals().contains(animal);
            stateCaptured = true;

            person.getAnimals().remove(animal);
            person.setActive(true);
        });
    }

    @AfterEach
    void restorePerson() {
        if (!stateCaptured) {
            return;
        }

        transactions.executeWithoutResult(status -> {
            Person person = persons.findById(1).orElseThrow();
            Animal animal = animals.findById(3).orElseThrow();

            person.setActive(originalActive);

            if (originallyOwnedCaramel) {
                person.getAnimals().add(animal);
            } else {
                person.getAnimals().remove(animal);
            }
        });
    }

    @Test
    void shouldDeactivatePersonWithoutAnimalsAndCommitAdoption() {
        assertThat(shelter.deactivatePeopleWithoutAnimals()).isEqualTo(1);
        assertThat(persons.findByIsActiveTrue())
            .extracting("firstName")
            .containsExactlyInAnyOrder("Lea", "Karim", "Sofia");

        System.out.println(">>> adoption start");
        adoptions.adopt(1, 3);
        System.out.println(">>> adoption end");

        Animal animal = animals.findById(3).orElseThrow();

        assertThat(persons.findOwnersOf(animal))
            .extracting("username")
            .containsExactly("hlamarque");

        assertThat(persons.findByIsActiveTrue())
            .extracting("firstName")
            .doesNotContain("Henri");
    }
}
