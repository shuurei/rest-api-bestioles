package io.github.shuurei.bestioles.controller;

import io.github.shuurei.bestioles.service.AnimalDto;
import io.github.shuurei.bestioles.service.AnimalForm;
import io.github.shuurei.bestioles.service.AnimalService;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;

@RestController
@RequestMapping("/api/animals")
public class AnimalController {
    private final AnimalService animals;

    public AnimalController(AnimalService animals) {
        this.animals = animals;
    }

    @GetMapping
    public Page<AnimalDto> findAll(@PageableDefault(sort = "name") Pageable pageable) {
        return animals.findAll(pageable);
    }

    @GetMapping("/{id}")
    public AnimalDto findById(@PathVariable Integer id) {
        return animals.findById(id);
    }

    @PostMapping
    public ResponseEntity<AnimalDto> create(@Valid @RequestBody AnimalForm form) {
        AnimalDto animal = animals.create(form);
        URI location = ServletUriComponentsBuilder
            .fromCurrentRequest()
            .path("/{id}")
            .buildAndExpand(animal.id())
            .toUri();

        return ResponseEntity.created(location).body(animal);
    }

    @PutMapping("/{id}")
    public AnimalDto update(@PathVariable Integer id, @Valid @RequestBody AnimalForm form) {
        return animals.update(id, form);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Integer id) {
        animals.delete(id);
        return ResponseEntity.noContent().build();
    }
}
