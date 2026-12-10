package io.github.shuurei.bestioles.controller;

import io.github.shuurei.bestioles.service.PersonDto;
import io.github.shuurei.bestioles.service.PersonForm;
import io.github.shuurei.bestioles.service.PersonService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/persons")
public class PersonController {
    private final PersonService persons;

    public PersonController(PersonService persons) {
        this.persons = persons;
    }

    @GetMapping("/{id}")
    public PersonDto findById(@PathVariable Integer id) {
        return persons.findById(id);
    }

    @PutMapping("/{id}")
    public PersonDto update(@PathVariable Integer id, @Valid @RequestBody PersonForm form) {
        return persons.update(id, form);
    }
}
