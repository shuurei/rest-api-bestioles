package io.github.shuurei.bestioles.service;

import io.github.shuurei.bestioles.repository.RoleRepository;
import org.springframework.transaction.annotation.Transactional;

public class TransactionExperimentsService {
    private final RoleRepository roles;

    public TransactionExperimentsService(RoleRepository roles) {
        this.roles = roles;
    }

    @Transactional
    public void deleteEmployeeThenThrowCheckedException() throws Exception {
        roles.deleteByLabel("ROLE_EMPLOYEE");
        throw new Exception("Validation failed");
    }

    @Transactional
    public void deleteUserThenThrowRuntimeException() {
        roles.deleteByLabel("ROLE_USER");
        throw new IllegalStateException("Validation failed");
    }

    public void cleanUp() {
        deleteAdmin();
    }

    @Transactional
    public void deleteAdmin() {
        roles.deleteByLabel("ROLE_ADMIN");
    }
}
