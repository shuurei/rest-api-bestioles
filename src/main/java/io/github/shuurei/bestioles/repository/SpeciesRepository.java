package io.github.shuurei.bestioles.repository;

import io.github.shuurei.bestioles.model.Species;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface SpeciesRepository extends JpaRepository<Species, Integer> {
    Optional<Species> findFirstByCommonName(String commonName);

    List<Species> findByLatinNameContainingIgnoreCase(String text);

    @Query("select s from Species s order by s.commonName")
    List<Species> findAllOrderedByCommonName();

    @Query("select s from Species s where s.commonName like :pattern")
    List<Species> findByCommonNamePattern(@Param("pattern") String pattern);
}
