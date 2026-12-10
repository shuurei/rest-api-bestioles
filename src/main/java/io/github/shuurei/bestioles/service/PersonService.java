package io.github.shuurei.bestioles.service;

import io.github.shuurei.bestioles.model.Person;
import io.github.shuurei.bestioles.repository.PersonRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional(readOnly = true)
public class PersonService {
    private final PersonRepository persons;

    public PersonService(PersonRepository persons) {
        this.persons = persons;
    }

    public PersonDto findById(Integer id) {
        return PersonDto.of(findPerson(id));
    }

    @Transactional
    public PersonDto update(Integer id, PersonForm form) {
        Person person = findPerson(id);
        person.update(form.firstName(), form.lastName(), form.age());

        return PersonDto.of(person);
    }

    private Person findPerson(Integer id) {
        return persons.findById(id).orElseThrow(() -> new PersonNotFoundException(id));
    }
}
