package io.github.shuurei.bestioles.repository;

import io.github.shuurei.bestioles.model.Animal;
import io.github.shuurei.bestioles.model.Person;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Slice;
import org.springframework.data.domain.Sort;
import org.springframework.test.context.ActiveProfiles;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest(properties = { "logging.level.org.hibernate.orm.jdbc.bind=TRACE" })
@ActiveProfiles("test")
class PaginationRepositoryTest {
    private final PersonRepository personRepo;
    private final AnimalRepository animalRepo;

    @Autowired
    public PaginationRepositoryTest(
        PersonRepository personRepo,
        AnimalRepository animalRepo
    ) {
        this.personRepo = personRepo;
        this.animalRepo = animalRepo;
    }

    @Test
    void shouldPagePeopleUnderForty() {
        System.out.println("Step 1 - Under 40, page 0, size 2");

        Page<Person> page = personRepo.findByAgeLessThan(40, PageRequest.of(0, 2, Sort.by("firstName")));

        assertThat(page.getContent())
            .extracting("firstName")
            .containsExactly("Karim", "Lea");

        assertThat(page.getTotalElements()).isEqualTo(3);
        assertThat(page.getTotalPages()).isEqualTo(2);
    }

    @Test
    void shouldSkipCountForIncompleteFirstPage() {
        System.out.println("Step 2 - Under 60, page 0, size 10");

        Page<Person> page = personRepo.findByAgeLessThan(60, PageRequest.of(0, 10, Sort.by("firstName")));

        assertThat(page.getContent())
                .extracting("firstName")
                .containsExactly("Henri", "Karim", "Lea", "Sofia");

        assertThat(page.getTotalElements()).isEqualTo(4);
        assertThat(page.getTotalPages()).isEqualTo(1);
    }

    @Test
    void shouldReadSecondAnimalPageOrderedByName() {
        System.out.println("Step 3 - Animals, page 1, size 2, sorted by name");

        Page<Animal> page = animalRepo.findAll(PageRequest.of(1, 2, Sort.by("name")));

        assertThat(page.getContent())
                .extracting("name")
                .containsExactly("Nala", "Oscar");

        assertThat(page.getTotalElements()).isEqualTo(7);
        assertThat(page.getTotalPages()).isEqualTo(4);
    }

    @Test
    void shouldReadFirstCatSliceWithNextSliceAvailable() {
        System.out.println("Step 4 - Cats, slice 0, size 2");

        Slice<Animal> slice = animalRepo.findBySpeciesCommonName("Cat", PageRequest.of(0, 2, Sort.by("name")));

        assertThat(slice.getContent())
                .extracting("name")
                .containsExactly("Mia", "Nala");

        assertThat(slice.hasNext()).isTrue();
    }
}
