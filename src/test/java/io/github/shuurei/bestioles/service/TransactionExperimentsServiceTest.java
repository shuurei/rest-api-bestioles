package io.github.shuurei.bestioles.service;

import io.github.shuurei.bestioles.model.Animal;
import io.github.shuurei.bestioles.model.Role;
import io.github.shuurei.bestioles.repository.AnimalRepository;
import io.github.shuurei.bestioles.repository.RoleRepository;
import jakarta.persistence.TransactionRequiredException;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.ActiveProfiles;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@SpringBootTest
@ActiveProfiles("test")
@Import(TransactionExperimentsService.class)
class TransactionExperimentsServiceTest {
    private final RoleRepository roleRepo;
    private final TransactionExperimentsService experiments;
    private final AnimalRepository animalRepo;

    private List<String> originalRoleLabels;
    private static final List<String> ROLE_LABELS = List.of(
            "ROLE_EMPLOYE",
            "ROLE_USER",
            "ROLE_ADMIN"
    );

    @Autowired
    public TransactionExperimentsServiceTest(
            RoleRepository roleRepo,
            AnimalRepository animalRepo,
            TransactionExperimentsService experiments
    ) {
        this.roleRepo = roleRepo;
        this.animalRepo = animalRepo;
        this.experiments = experiments;
    }

    @BeforeEach
    void prepareRoles() {
        originalRoleLabels = ROLE_LABELS.stream()
                .filter(label -> roleRepo.findByLabel(label).isPresent())
                .toList();

        for (String label : ROLE_LABELS) {
            createRoleIfMissing(label);
        }
    }

    @AfterEach
    void restoreRoles() {
        if (originalRoleLabels == null) {
            return;
        }

        for (String label : ROLE_LABELS) {
            if (originalRoleLabels.contains(label)) {
                createRoleIfMissing(label);
            } else {
                roleRepo.findByLabel(label).ifPresent(roleRepo::delete);
            }
        }
    }

    private void createRoleIfMissing(String label) {
        if (roleRepo.findByLabel(label).isEmpty()) {
            roleRepo.save(new Role(label));
        }
    }

    @Test
    void shouldRejectDeletionWithoutTransaction() {
        long initialCount = roleRepo.count();

        assertThatThrownBy(() -> roleRepo.deleteByLabel("ROLE_ADMIN"))
                .hasRootCauseInstanceOf(TransactionRequiredException.class);

        assertThat(roleRepo.count()).isEqualTo(initialCount);
    }

    @Test
    void shouldCommitDespiteCheckedException() {
        long initialCount = roleRepo.count();

        assertThatThrownBy(experiments::deleteEmployeeThenThrowCheckedException)
                .isExactlyInstanceOf(Exception.class)
                .hasMessage("Validation failed");

        assertThat(roleRepo.count()).isEqualTo(initialCount - 1);
        assertThat(roleRepo.findByLabel("ROLE_EMPLOYE")).isEmpty();
    }

    @Test
    void shouldRollBackOnRuntimeException() {
        long initialCount = roleRepo.count();

        assertThatThrownBy(experiments::deleteUserThenThrowRuntimeException)
                .isInstanceOf(IllegalStateException.class)
                .hasMessage("Validation failed");

        assertThat(roleRepo.count()).isEqualTo(initialCount);
        assertThat(roleRepo.findByLabel("ROLE_USER")).isPresent();
    }

    @Test
    void shouldDeleteAdminWithOuterTransaction() {
        long initialCount = roleRepo.count();

        experiments.cleanUp();

        assertThat(roleRepo.count()).isEqualTo(initialCount - 1);
        assertThat(roleRepo.findByLabel("ROLE_ADMIN")).isEmpty();
    }

    @Test
    void shouldCommitBulkUpdate() {
        List<Animal> tabbyAnimals = List.of(
            animalRepo.findById(4).orElseThrow(),
            animalRepo.findById(7).orElseThrow()
        );

        String originalNalaColor = tabbyAnimals.get(0).getColor();
        String originalTigrouColor = tabbyAnimals.get(1).getColor();

        try {
            tabbyAnimals.forEach(animal -> animal.setColor("Tabby"));
            animalRepo.saveAll(tabbyAnimals);

            assertThat(experiments.recolorTabbyAnimals()).isEqualTo(2);
            assertThat(animalRepo.findByColorIn(List.of("Striped")))
                .extracting("name")
                .containsExactlyInAnyOrder("Nala", "Tigrou");
        } finally {
            tabbyAnimals.get(0).setColor(originalNalaColor);
            tabbyAnimals.get(1).setColor(originalTigrouColor);

            animalRepo.saveAll(tabbyAnimals);
        }
    }
}
