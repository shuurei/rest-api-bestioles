package io.github.shuurei.bestioles.controller;

import io.github.shuurei.bestioles.service.AnimalService;
import io.github.shuurei.bestioles.service.SpeciesDto;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/species")
public class SpeciesController {
    private final AnimalService animals;

    public SpeciesController(AnimalService animals) {
        this.animals = animals;
    }

    @GetMapping
    public List<SpeciesDto> findAll() {
        return animals.findSpecies();
    }
}
