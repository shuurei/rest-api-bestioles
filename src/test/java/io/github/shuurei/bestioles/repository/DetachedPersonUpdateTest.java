package io.github.shuurei.bestioles.repository;

import io.github.shuurei.bestioles.model.Person;
import jakarta.persistence.EntityManager;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.transaction.annotation.Transactional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@SpringBootTest
@ActiveProfiles("test")
@Transactional
class DetachedPersonUpdateTest {
    @Autowired
    private PersonRepository persons;

    @Autowired
    private EntityManager entityManager;

    @Test
    void shouldRejectNaiveUpdateWithoutAccountFields() {
        Person partial = partialPerson();

        assertThatThrownBy(() -> persons.saveAndFlush(partial))
            .isInstanceOf(org.springframework.dao.DataIntegrityViolationException.class);
    }

    @Test
    void shouldStillRejectNaiveUpdateWithUsernameButNoPassword() {
        Person partial = partialPerson();
        partial.setUsername("lmartin");

        assertThatThrownBy(() -> persons.saveAndFlush(partial))
            .isInstanceOf(org.springframework.dao.DataIntegrityViolationException.class);
    }

    @Test
    void shouldDemonstrateThatMergeErasesMissingStateWhenConstraintsAllowIt() {
        Person partial = partialPerson();
        partial.setUsername("lmartin");
        ReflectionTestUtils.setField(partial, "password", "replacement");

        persons.saveAndFlush(partial);
        entityManager.clear();
        Person reloaded = persons.findById(2).orElseThrow();

        assertThat(reloaded.isActive()).isFalse();
        assertThat(reloaded.getAnimals()).isEmpty();
        assertThat(ReflectionTestUtils.getField(reloaded, "password")).isEqualTo("replacement");
    }

    private Person partialPerson() {
        Person person = new Person();

        ReflectionTestUtils.setField(person, "id", 2);
        person.update("Lea", "Martin", 24);

        return person;
    }
}
