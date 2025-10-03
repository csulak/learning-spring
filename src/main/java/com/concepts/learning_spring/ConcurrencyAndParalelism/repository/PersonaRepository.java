package com.concepts.learning_spring.ConcurrencyAndParalelism.repository;

import com.concepts.learning_spring.ConcurrencyAndParalelism.entity.Persona;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.UUID;

@Repository
public interface PersonaRepository extends JpaRepository<Persona, UUID> {
} 