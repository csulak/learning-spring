package com.concepts.learning_spring.ConcurrencyAndParalelism.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.UUID;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class PersonaResponseDTO {
    
    private UUID id;
    private String nombre;
    private String apellido;
    private Integer edad;
    private Double peso;
} 