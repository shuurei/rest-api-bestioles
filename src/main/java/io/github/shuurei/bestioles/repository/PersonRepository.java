package io.github.shuurei.bestioles.repository;

import io.github.shuurei.bestioles.model.Person;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface PersonRepository extends JpaRepository<Person, Integer> {
    List<Person> findByLastNameOrFirstName(String lastName, String firstName);
    List<Person> findByAgeGreaterThanEqual(Integer minimumAge);
    List<Person> findByIsActiveTrue();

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
