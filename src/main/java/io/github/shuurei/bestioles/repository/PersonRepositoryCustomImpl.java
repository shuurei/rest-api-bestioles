package io.github.shuurei.bestioles.repository;

import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;

public class PersonRepositoryCustomImpl implements PersonRepositoryCustom {
    @PersistenceContext
    private EntityManager entityManager;

    @Override
    public int deactivatePeopleWithoutAnimals() {
        return entityManager.createQuery("""
            update Person person set person.isActive = false
            where person.isActive = true and person.animals is empty
        """).executeUpdate();
    }
}
