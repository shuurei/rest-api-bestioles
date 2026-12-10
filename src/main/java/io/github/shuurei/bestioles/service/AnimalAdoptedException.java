package io.github.shuurei.bestioles.service;

public class AnimalAdoptedException extends RuntimeException {
    public AnimalAdoptedException(String name) {
        super("Animal " + name + " has been adopted and cannot be deleted");
    }
}
