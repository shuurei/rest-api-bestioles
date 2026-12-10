package io.github.shuurei.bestioles.repository;

import io.github.shuurei.bestioles.model.Role;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface RoleRepository extends JpaRepository<Role, Integer> {
    Optional<Role> findByLabel(String label);

    long deleteByLabel(String label);
}
