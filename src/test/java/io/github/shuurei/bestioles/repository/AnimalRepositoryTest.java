package io.github.shuurei.bestioles.repository;

import io.github.shuurei.bestioles.model.Sex;
import io.github.shuurei.bestioles.model.Species;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
@ActiveProfiles("test")
class AnimalRepositoryTest {
    private final AnimalRepository animalRepo;
    private final SpeciesRepository speciesRepo;

    @Autowired
    public AnimalRepositoryTest(
            AnimalRepository animalRepo,
            SpeciesRepository speciesRepo
    ) {
        this.animalRepo = animalRepo;
        this.speciesRepo = speciesRepo;
    }

    @Test
    void shouldFindAnimalsBySpeciesEntity() {
        Species cat = speciesRepo.findFirstByCommonName("Chat").orElseThrow();

        assertThat(animalRepo.findBySpecies(cat))
            .extracting("name")
            .containsExactlyInAnyOrder("Mia", "Nala", "Tigrou");
    }

    @Test
    void shouldFindAnimalsBySpeciesCommonName() {
        assertThat(animalRepo.findBySpeciesCommonName("Lapin"))
            .extracting("name")
            .containsExactlyInAnyOrder("Caramel", "Pomme");
    }

    @Test
    void shouldFindAnimalsByColors() {
        assertThat(animalRepo.findByColorIn(List.of("Roux", "Gris")))
            .extracting("name")
            .containsExactlyInAnyOrder("Caramel", "Pomme");
    }

    @Test
    void shouldCountFemaleAnimals() {
        assertThat(animalRepo.countBySex(Sex.F)).isEqualTo(3L);
    }

    @Test
    void shouldFindAnimalsByNamePrefixUsingNativeSql() {
        assertThat(animalRepo.findByNamePrefixNative("Ca"))
            .extracting("name")
            .containsExactly("Caramel");
    }
}
