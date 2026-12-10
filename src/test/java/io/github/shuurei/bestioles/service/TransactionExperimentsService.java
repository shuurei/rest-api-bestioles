package io.github.shuurei.bestioles.service;

import io.github.shuurei.bestioles.repository.AnimalRepository;
import io.github.shuurei.bestioles.repository.RoleRepository;
import org.springframework.transaction.annotation.Transactional;

public class TransactionExperimentsService {
    private final RoleRepository roleRepo;
    private final AnimalRepository animalRepo;

    public TransactionExperimentsService(
            RoleRepository roleRepo,
            AnimalRepository animalRepo
    ) {
        this.roleRepo = roleRepo;
        this.animalRepo = animalRepo;
    }

    @Transactional
    public void deleteEmployeeThenThrowCheckedException() throws Exception {
        roleRepo.deleteByLabel("ROLE_EMPLOYE");
        throw new Exception("Validation failed");
    }

    @Transactional
    public void deleteUserThenThrowRuntimeException() {
        roleRepo.deleteByLabel("ROLE_USER");
        throw new IllegalStateException("Validation failed");
    }

    @Transactional
    public void cleanUp() {
        deleteAdmin();
    }

    @Transactional
    public void deleteAdmin() {
        roleRepo.deleteByLabel("ROLE_ADMIN");
    }

    @Transactional
    public int recolorTabbyAnimals() {
        return animalRepo.recolor("Tabby", "Striped");
    }
}
