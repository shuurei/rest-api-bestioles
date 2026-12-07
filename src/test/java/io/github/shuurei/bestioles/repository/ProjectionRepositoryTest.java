package io.github.shuurei.bestioles.repository;

import io.github.shuurei.bestioles.model.Animal;
import io.github.shuurei.bestioles.model.Sex;
import org.hibernate.LazyInitializationException;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@SpringBootTest(properties = "logging.level.org.hibernate.orm.jdbc.bind=TRACE")
@ActiveProfiles("test")
class ProjectionRepositoryTest {
    private final AnimalRepository animalRepo;

    @Autowired
    public ProjectionRepositoryTest(AnimalRepository animalRepo) {
        this.animalRepo = animalRepo;
    }

    @Test
    void shouldCountAnimalsBySpeciesWithStableTieOrder() {
        System.out.println("Steps 8-9 - Animal count by species, sorted by count then species");

        List<AnimalCountBySpecies> counts = animalRepo.countAnimalsBySpecies();
        counts.forEach(System.out::println);

        assertThat(counts).containsExactly(
            new AnimalCountBySpecies("Cat", 3L),
            new AnimalCountBySpecies("Dog", 2L),
            new AnimalCountBySpecies("Rabbit", 2L)
        );
    }

    @Test
    void shouldFailToReadLazySpeciesOutsidePersistenceContext() {
        System.out.println("Step 10 - Rabbits without EntityGraph");

        List<Animal> rabbits = animalRepo.findBySpeciesCommonName("Rabbit");
        assertThat(rabbits)
            .extracting("name")
            .containsExactlyInAnyOrder("Caramel", "Pomme");

        assertThatThrownBy(() -> rabbits.forEach(animal -> System.out.println(
            animal.getName() + ": " + animal.getSpecies().getCommonName()
        )))
            .isInstanceOf(LazyInitializationException.class)
            .satisfies(exception -> System.out.println(
                exception.getClass().getName() + ": " + exception.getMessage()
            ));
    }

    @Test
    void shouldReadMaleAnimalsWithTheirSpecies() {
        System.out.println("Step 11 - Male animals with EntityGraph");

        List<Animal> males = animalRepo.findBySex(Sex.M);
        males.forEach(animal -> System.out.println(animal.getName() + ": " + animal.getSpecies().getCommonName()));

        assertThat(males)
            .extracting(animal -> animal.getName() + ":" + animal.getSpecies().getCommonName())
            .containsExactlyInAnyOrder(
                "Rex:Dog", "Caramel:Rabbit", "Oscar:Dog", "Tigrou:Cat"
            );
    }
}
