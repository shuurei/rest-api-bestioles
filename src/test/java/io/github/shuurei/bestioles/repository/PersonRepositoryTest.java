package io.github.shuurei.bestioles.repository;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
@ActiveProfiles("test")
class PersonRepositoryTest {
    private final PersonRepository repo;

    @Autowired
    public PersonRepositoryTest(PersonRepository repo) {
        this.repo = repo;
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
            .extracting("username")
            .containsExactlyInAnyOrder("hlamarque", "lmartin", "kbenali", "srossi");
    }

    @Test
    void shouldFindPeopleInAgeRangeOrderedByAge() {
        assertThat(repo.findInAgeRange(25, 40))
            .extracting("username")
            .containsExactly("srossi", "kbenali");
    }
}
