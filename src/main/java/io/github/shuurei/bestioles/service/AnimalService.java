package io.github.shuurei.bestioles.service;

import io.github.shuurei.bestioles.model.Animal;
import io.github.shuurei.bestioles.model.Species;
import io.github.shuurei.bestioles.repository.AnimalRepository;
import io.github.shuurei.bestioles.repository.SpeciesRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional(readOnly = true)
public class AnimalService {
    private final AnimalRepository animals;
    private final SpeciesRepository species;

    public AnimalService(AnimalRepository animals, SpeciesRepository species) {
        this.animals = animals;
        this.species = species;
    }

    public Page<AnimalDto> findAll(Pageable pageable) {
        return animals.findAll(pageable).map(AnimalDto::of);
    }

    public AnimalDto findById(Integer id) {
        return AnimalDto.of(findAnimal(id));
    }

    public List<SpeciesDto> findSpecies() {
        return species.findAllOrderedByCommonName().stream().map(SpeciesDto::of).toList();
    }

    @Transactional
    public AnimalDto create(AnimalForm form) {
        Animal animal = new Animal();
        apply(animal, form);

        return AnimalDto.of(animals.save(animal));
    }

    @Transactional
    public AnimalDto update(Integer id, AnimalForm form) {
        Animal animal = findAnimal(id);
        apply(animal, form);

        return AnimalDto.of(animal);
    }

    @Transactional
    public void delete(Integer id) {
        Animal animal = findAnimal(id);

        if (animals.hasOwner(animal)) {
            throw new AnimalAdoptedException(animal.getName());
        }

        animals.delete(animal);
    }

    private Animal findAnimal(Integer id) {
        return animals.findById(id).orElseThrow(() -> new AnimalNotFoundException(id));
    }

    private void apply(Animal animal, AnimalForm form) {
        if (!species.existsById(form.speciesId())) {
            throw new SpeciesNotFoundException(form.speciesId());
        }

        Species reference = species.getReferenceById(form.speciesId());
        animal.update(form.name(), form.sex(), form.color(), reference);
    }
}
