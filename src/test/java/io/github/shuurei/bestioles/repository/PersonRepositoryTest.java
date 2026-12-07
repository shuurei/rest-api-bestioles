package io.github.shuurei.bestioles.repository;

import io.github.shuurei.bestioles.model.Animal;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import static org.assertj.core.api.Assertions.tuple;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
@ActiveProfiles("test")
class PersonRepositoryTest {
    private final PersonRepository repo;
    private final AnimalRepository animalRepo;

    @Autowired
    public PersonRepositoryTest(PersonRepository repo, AnimalRepository animalRepo) {
        this.repo = repo;
        this.animalRepo = animalRepo;
    }

    @Test
    void shouldFindBothOwnersOfMia() {
        Animal mia = animalRepo.findById(2).orElseThrow();

        assertThat(repo.findOwnersOf(mia))
            .extracting("username")
            .containsExactlyInAnyOrder("lmartin", "kbenali");
    }

    @Test
    void shouldFindNoOwnerForCaramel() {
        Animal caramel = animalRepo.findById(3).orElseThrow();

        assertThat(repo.findOwnersOf(caramel)).isEmpty();
    }

    @Test
    void shouldFindPeopleByLastNameOrFirstName() {
        assertThat(repo.findByLastNameOrFirstName("Martin", "Karim"))
            .extracting("username")
            .containsExactlyInAnyOrder("lmartin", "kbenali");
    }

    @Test
    void shouldFindPeopleAtLeastThirtyYearsOld() {
        assertThat(repo.findByAgeGreaterThanEqual(30))
            .extracting("username")
            .containsExactlyInAnyOrder("hlamarque", "kbenali");
    }

    @Test
    void shouldFindActivePeople() {
        assertThat(repo.findByIsActiveTrue())
            .extracting(FullName::getFirstName, FullName::getLastName)
            .containsExactlyInAnyOrder(
                tuple("Henri", "Lamarque"),
                tuple("Lea", "Martin"),
                tuple("Karim", "Benali"),
                tuple("Sofia", "Rossi")
            );
    }

    @Test
    void shouldFindPeopleInAgeRangeOrderedByAge() {
        assertThat(repo.findInAgeRange(25, 40))
            .extracting("username")
            .containsExactly("srossi", "kbenali");
    }
}
