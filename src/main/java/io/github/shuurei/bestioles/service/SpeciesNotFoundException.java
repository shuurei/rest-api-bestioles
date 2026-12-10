package io.github.shuurei.bestioles.service;

public class SpeciesNotFoundException extends RuntimeException {
    public SpeciesNotFoundException(Integer id) {
        super("No species found with id " + id);
    }
}
