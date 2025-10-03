package com.concepts.learning_spring.ConcurrencyAndParalelism.exception;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

import java.util.UUID;

@ResponseStatus(HttpStatus.NOT_FOUND)
public class PersonaNotFoundException extends RuntimeException {
	public PersonaNotFoundException(UUID id) {
		super("Persona no encontrada con id: " + id);
	}
}
