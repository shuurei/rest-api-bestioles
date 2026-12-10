package io.github.shuurei.bestioles.service;

import io.github.shuurei.bestioles.model.Animal;
import io.github.shuurei.bestioles.model.Sex;
import io.github.shuurei.bestioles.model.Species;
import io.github.shuurei.bestioles.repository.AnimalRepository;
import io.github.shuurei.bestioles.repository.SpeciesRepository;
import org.junit.jupiter.api.Test;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class AnimalServiceTest {
    @Test
    void shouldUpdateManagedAnimalWithoutCallingSave() {
        AnimalRepository animals = mock(AnimalRepository.class);
        SpeciesRepository species = mock(SpeciesRepository.class);
        Species cat = new Species();
        Animal animal = new Animal();
        when(animals.findById(3)).thenReturn(Optional.of(animal));
        when(species.existsById(1)).thenReturn(true);
        when(species.getReferenceById(1)).thenReturn(cat);
        AnimalService service = new AnimalService(animals, species);

        service.update(3, new AnimalForm("Caramel", Sex.M, "Ginger", 1));

        assertEquals("Caramel", animal.getName());
        assertSame(cat, animal.getSpecies());
        verify(species).getReferenceById(1);
        verify(animals, never()).save(any());
    }

    @Test
    void shouldRejectAdoptedAnimalBeforeAnyWrite() {
        AnimalRepository animals = mock(AnimalRepository.class);
        SpeciesRepository species = mock(SpeciesRepository.class);
        Animal animal = new Animal();
        animal.update("Rex", Sex.M, "Fawn", new Species());
        when(animals.findById(1)).thenReturn(Optional.of(animal));
        when(animals.hasOwner(animal)).thenReturn(true);
        AnimalService service = new AnimalService(animals, species);

        AnimalAdoptedException exception = assertThrows(AnimalAdoptedException.class, () -> service.delete(1));

        assertTrue(exception.getMessage().contains("Rex"));
        verify(animals, never()).delete(any());
        verify(animals, never()).save(any());
    }
}
