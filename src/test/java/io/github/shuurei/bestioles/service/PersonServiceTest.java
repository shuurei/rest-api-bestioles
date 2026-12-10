package io.github.shuurei.bestioles.service;

import io.github.shuurei.bestioles.model.Animal;
import io.github.shuurei.bestioles.model.Person;
import io.github.shuurei.bestioles.model.Sex;
import io.github.shuurei.bestioles.model.Species;
import io.github.shuurei.bestioles.repository.PersonRepository;
import org.junit.jupiter.api.Test;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class PersonServiceTest {
    @Test
    void shouldUpdateOnlyPersonalDetailsWithoutCallingSave() {
        PersonRepository persons = mock(PersonRepository.class);

        Person person = new Person();
        person.setUsername("lmartin");
        person.setActive(true);

        Animal animal = new Animal();
        animal.update("Rex", Sex.M, "Fawn", new Species());

        person.getAnimals().add(animal);

        when(persons.findById(2)).thenReturn(Optional.of(person));
        PersonService service = new PersonService(persons);

        PersonDto result = service.update(2, new PersonForm("Lea", "Martin", 25));

        assertEquals(25, result.age());
        assertEquals("lmartin", person.getUsername());
        assertTrue(person.isActive());
        assertTrue(person.getAnimals().contains(animal));

        verify(persons, never()).save(any());
    }
}
