package io.github.shuurei.bestioles.repository;

import io.github.shuurei.bestioles.model.Person;
import org.junit.jupiter.api.Test;
import org.springframework.data.core.PropertyReferenceException;
import org.springframework.data.repository.query.parser.PartTree;

import static org.assertj.core.api.Assertions.assertThatCode;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class DerivedQueryValidationTest {
    @Test
    void shouldAcceptExistingJavaProperty() {
        assertThatCode(() -> new PartTree("findByLastName", Person.class))
            .doesNotThrowAnyException();
    }

    @Test
    void shouldRejectWrongPropertyAndSuggestLastName() {
        assertThatThrownBy(() -> new PartTree("findByLastNmae", Person.class))
            .isInstanceOf(PropertyReferenceException.class)
            .hasMessageContaining("lastNmae")
            .hasMessageContaining("lastName");
    }
}
