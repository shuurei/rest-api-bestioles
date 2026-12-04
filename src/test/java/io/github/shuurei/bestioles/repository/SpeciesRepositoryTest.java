package io.github.shuurei.bestioles.repository;

import io.github.shuurei.bestioles.model.Species;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
@ActiveProfiles("test")
class SpeciesRepositoryTest {
    private final SpeciesRepository repo;

    @Autowired
    public SpeciesRepositoryTest(SpeciesRepository repo) {
        this.repo = repo;
    }

    @Test
    void shouldFindFirstSpeciesByCommonName() {
        Species species = repo.findFirstByCommonName("Chat").orElseThrow();

        assertThat(species)
            .extracting("commonName", "latinName")
            .containsExactly("Chat", "Felis silvestris catus");
    }

    @Test
    void shouldFindSpeciesByLatinNameIgnoringCase() {
        assertThat(repo.findByLatinNameContainingIgnoreCase("LUPUS"))
            .extracting("commonName")
            .containsExactly("Chien");
    }

    @Test
    void shouldSortSpeciesByCommonName() {
        assertThat(repo.findAllOrderedByCommonName())
            .extracting("commonName")
            .containsExactly("Chat", "Chien", "Lapin");
    }

    @Test
    void shouldFindSpeciesByCommonNamePattern() {
        assertThat(repo.findByCommonNamePattern("C%"))
            .extracting("commonName")
            .containsExactlyInAnyOrder("Chat", "Chien");
    }
}
