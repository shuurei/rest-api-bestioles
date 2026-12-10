package io.github.shuurei.bestioles.repository;

import io.github.shuurei.bestioles.model.Animal;
import io.github.shuurei.bestioles.model.Person;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;

public interface PersonRepository extends JpaRepository<Person, Integer>, PersonRepositoryCustom {
    Page<Person> findByAgeLessThan(Integer age, Pageable pageable);

    @Query("select p from Person p where :animal member of p.animals")
    List<Person> findOwnersOf(@Param("animal") Animal animal);

    List<Person> findByLastNameOrFirstName(String lastName, String firstName);
    List<Person> findByAgeGreaterThanEqual(@Param("age") Integer minAge);
    List<FullName> findByIsActiveTrue();

    @Query("""
        select p from Person p
        where p.age between :minimumAge and :maximumAge
        order by p.age
    """)
    List<Person> findInAgeRange(
            @Param("minimumAge") Integer minimumAge,
            @Param("maximumAge") Integer maximumAge
    );
}
