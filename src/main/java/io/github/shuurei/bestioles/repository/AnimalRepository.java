package io.github.shuurei.bestioles.repository;

import io.github.shuurei.bestioles.model.Animal;
import io.github.shuurei.bestioles.model.Sex;
import io.github.shuurei.bestioles.model.Species;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Slice;

import java.util.Collection;
import java.util.List;

public interface AnimalRepository extends JpaRepository<Animal, Integer> {
    @EntityGraph(attributePaths = "species")
    List<Animal> findBySex(Sex sex);

    Slice<Animal> findBySpeciesCommonName(String commonName, Pageable pageable);

    List<Animal> findBySpecies(Species species);
    List<Animal> findBySpeciesCommonName(String commonName);
    List<Animal> findByColorIn(Collection<String> colors);

    long countBySex(Sex sex);

    List<Animal> findBySexAndSpeciesCommonNameAndColorIsNotNull(Sex sex, String commonName);

    @Query("""
        select a from Animal a
        where a.sex = :sex and a.species.commonName = :commonName
          and a.color is not null
    """)
    List<Animal> findWithKnownColorBySexAndSpecies(
            @Param("sex") Sex sex,
            @Param("commonName") String commonName
    );

    @Query("""
        select a from Animal a
        where not exists (
            select p from Person p where a member of p.animals
        )
    """)
    List<Animal> findWithoutOwner();

    @Query("""
        select (count(p) > 0) from Person p
        where :animal member of p.animals
    """)
    boolean hasOwner(@Param("animal") Animal animal);

    @Query(
            value = "select a.* from animal a where a.name like concat(:prefix, '%')",
            nativeQuery = true
    )
    List<Animal> findByNamePrefixNative(@Param("prefix") String prefix);

    @Query("""
        select new io.github.shuurei.bestioles.repository.AnimalCountBySpecies(a.species.commonName, count(a))
        from Animal a
        group by a.species.commonName
        order by count(a) desc, a.species.commonName asc
    """)
    List<AnimalCountBySpecies> countAnimalsBySpecies();

    @Modifying(clearAutomatically = true)
    @Query("update Animal a set a.color = :newColor where a.color = :oldColor")
    int recolor(@Param("oldColor") String oldColor, @Param("newColor") String newColor);
}
