package io.github.shuurei.bestioles.service;

public class PersonNotFoundException extends RuntimeException {
    public PersonNotFoundException(Integer id) {
        super("No person found with id " + id);
    }
}
