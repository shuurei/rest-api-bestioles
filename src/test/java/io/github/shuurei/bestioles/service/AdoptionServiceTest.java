package io.github.shuurei.bestioles.service;

import io.github.shuurei.bestioles.core.notifier.Notifier;
import io.github.shuurei.bestioles.model.Animal;
import io.github.shuurei.bestioles.model.Person;
import io.github.shuurei.bestioles.repository.AnimalRepository;
import io.github.shuurei.bestioles.repository.PersonRepository;
import org.junit.jupiter.api.Test;
import org.springframework.test.context.ActiveProfiles;

import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.*;

@ActiveProfiles("test")
public class AdoptionServiceTest {
    @Test
    void shouldAddAnimalAndSendDatedConfirmation() {
        PersonRepository persons = mock(PersonRepository.class);
        AnimalRepository animals = mock(AnimalRepository.class);

        Person person = new Person();
        person.setUsername("hlamarque");
        Animal animal = mock(Animal.class);

        when(animal.getName()).thenReturn("Caramel");
        when(persons.findById(1)).thenReturn(Optional.of(person));
        when(animals.findById(3)).thenReturn(Optional.of(animal));

        List<String> messages = new ArrayList<>();

        Notifier notifier = (recipient, message) -> messages.add(recipient + " | " + message);
        Clock clock = Clock.fixed(Instant.parse("2026-12-31T23:30:00Z"), ZoneId.of("Europe/Paris"));

        AdoptionService service = new AdoptionService(notifier, clock, animals, persons);
        LocalDate date = service.adopt(1, 3);

        assertTrue(person.getAnimals().contains(animal));
        assertEquals(LocalDate.of(2027, 1, 1), date);
        assertEquals(List.of("hlamarque | Adoption of Caramel confirmed on 01/01/2027"), messages);

        verify(persons, never()).save(any(Person.class));
        verify(animals, never()).save(any(Animal.class));
    }
}
