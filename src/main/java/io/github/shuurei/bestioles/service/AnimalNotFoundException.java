package io.github.shuurei.bestioles.service;

public class AnimalNotFoundException extends RuntimeException {
    public AnimalNotFoundException(Integer id) {
        super("No animal found with id " + id);
    }
}
