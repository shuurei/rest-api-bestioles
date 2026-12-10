package io.github.shuurei.bestioles.controller;

import io.github.shuurei.bestioles.service.AnimalAdoptedException;
import io.github.shuurei.bestioles.service.AnimalNotFoundException;
import io.github.shuurei.bestioles.service.PersonNotFoundException;
import io.github.shuurei.bestioles.service.SpeciesNotFoundException;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.ProblemDetail;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.context.request.WebRequest;
import org.springframework.web.servlet.mvc.method.annotation.ResponseEntityExceptionHandler;

import java.net.URI;
import java.util.Map;
import java.util.TreeMap;

@RestControllerAdvice
public class ApiErrors extends ResponseEntityExceptionHandler {
    @ExceptionHandler(AnimalNotFoundException.class)
    public ProblemDetail animalNotFound(AnimalNotFoundException exception) {
        return problem(HttpStatus.NOT_FOUND, "Animal not found", "animal-not-found", exception.getMessage());
    }

    @ExceptionHandler(PersonNotFoundException.class)
    public ProblemDetail personNotFound(PersonNotFoundException exception) {
        return problem(HttpStatus.NOT_FOUND, "Person not found", "person-not-found", exception.getMessage());
    }

    @ExceptionHandler(SpeciesNotFoundException.class)
    public ProblemDetail speciesNotFound(SpeciesNotFoundException exception) {
        return problem(HttpStatus.NOT_FOUND, "Species not found", "species-not-found", exception.getMessage());
    }

    @ExceptionHandler(AnimalAdoptedException.class)
    public ProblemDetail animalAdopted(AnimalAdoptedException exception) {
        return problem(HttpStatus.CONFLICT, "Animal adopted", "animal-adopted", exception.getMessage());
    }

    @Override
    protected ResponseEntity<Object> handleMethodArgumentNotValid(
        MethodArgumentNotValidException exception, HttpHeaders headers,
        HttpStatusCode status, WebRequest request
    ) {
        Map<String, String> errors = new TreeMap<>();

        exception.getBindingResult().getFieldErrors().stream()
            .sorted(java.util.Comparator
                .comparing(org.springframework.validation.FieldError::getField)
                .thenComparing(error -> String.valueOf(error.getDefaultMessage())))
            .forEach(error -> errors.putIfAbsent(error.getField(), error.getDefaultMessage()));

        ProblemDetail body = problem(HttpStatus.BAD_REQUEST, "Invalid data", "invalid-data",
            "One or more fields are invalid");
        body.setProperty("errors", errors);

        return handleExceptionInternal(exception, body, headers, status, request);
    }

    private ProblemDetail problem(HttpStatus status, String title, String type, String detail) {
        ProblemDetail body = ProblemDetail.forStatusAndDetail(status, detail);
        body.setTitle(title);
        body.setType(URI.create("https://bestioles.shuurei.github.io/errors/" + type));

        return body;
    }
}
