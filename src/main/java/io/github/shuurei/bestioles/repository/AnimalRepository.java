package io.github.shuurei.bestioles.repository;

import io.github.shuurei.bestioles.model.Animal;
import io.github.shuurei.bestioles.model.Sex;
import io.github.shuurei.bestioles.model.Species;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Collection;
import java.util.List;

public interface AnimalRepository extends JpaRepository<Animal, Integer> {
    List<Animal> findBySpecies(Species species);
    List<Animal> findBySpeciesCommonName(String commonName);
    List<Animal> findByColorIn(Collection<String> colors);

    long countBySex(Sex sex);

    @Query(
            value = "select a.* from animal a where a.name like concat(:prefix, '%')",
            nativeQuery = true
    )
    List<Animal> findByNamePrefixNative(@Param("prefix") String prefix);
}
