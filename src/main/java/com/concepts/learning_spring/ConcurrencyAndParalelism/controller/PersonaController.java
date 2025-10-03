package com.concepts.learning_spring.ConcurrencyAndParalelism.controller;

import com.concepts.learning_spring.ConcurrencyAndParalelism.dto.PersonaRequestDTO;
import com.concepts.learning_spring.ConcurrencyAndParalelism.dto.PersonaResponseDTO;
import com.concepts.learning_spring.ConcurrencyAndParalelism.service.PersonaService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutorService;

@RestController
@RequestMapping("/api/personas")
public class PersonaController {
    
    @Autowired
    private PersonaService personaService;
    
    @Autowired
    private ExecutorService taskExecutor;
    
    @GetMapping
    public ResponseEntity<List<PersonaResponseDTO>> getAllPersonas() throws InterruptedException {
        List<PersonaResponseDTO> personas = personaService.getAllPersonas();
        return ResponseEntity.ok(personas);
    }
    
    @GetMapping("/{id}")
    public ResponseEntity<PersonaResponseDTO> getPersonaById(@PathVariable UUID id) throws InterruptedException {
        return personaService.getPersonaById(id)
                .map(persona -> ResponseEntity.ok(persona))
                .orElse(ResponseEntity.notFound().build());
    }
    
    @PostMapping
    public ResponseEntity<PersonaResponseDTO> createPersona(@Valid @RequestBody PersonaRequestDTO personaRequestDTO) {
        PersonaResponseDTO createdPersona = personaService.createPersona(personaRequestDTO);
        return ResponseEntity.status(HttpStatus.CREATED).body(createdPersona);
    }
    
    @PutMapping("/{id}")
    public ResponseEntity<PersonaResponseDTO> updatePersona(
            @PathVariable UUID id,
            @Valid @RequestBody PersonaRequestDTO personaRequestDTO) {
        return personaService.updatePersona(id, personaRequestDTO)
                .map(persona -> ResponseEntity.ok(persona))
                .orElse(ResponseEntity.notFound().build());
    }
    
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deletePersona(@PathVariable UUID id) {
        personaService.deletePersona(id);
        return ResponseEntity.noContent().build();
    }
    
    /**
     * Endpoint CPU-intensivo que demuestra el uso de CompletableFuture para liberar threads de Tomcat
     * y ExecutorService para paralelizar trabajo pesado.
     */
    @GetMapping("/cpu-processing")
    public CompletableFuture<ResponseEntity<Map<String, Object>>> personaCpuProcessing() throws InterruptedException {
        String tomcatThread = Thread.currentThread().getName();
        System.out.println("Request recibido en Tomcat thread: " + tomcatThread);
        
        // 1. Trabajo liviano en thread de Tomcat (consulta DB)
        List<PersonaResponseDTO> personas = personaService.getAllPersonas();
        
        // 2. Devolver CompletableFuture para liberar thread de Tomcat inmediatamente
        return CompletableFuture
            .supplyAsync(() -> {
                // 3. Este trabajo CPU-intensivo se ejecuta en platform threads del ExecutorService
                Map<String, Object> estadisticas = personaService.calcularEstadisticasComplejas(personas);
                
                // Agregar info del thread de Tomcat que recibió el request
                Map<String, Object> response = new HashMap<>();
                response.put("totalPersonas", personas.size());
                response.put("estadisticas", estadisticas);
                response.put("tomcatThread", tomcatThread);
                response.put("mensaje", "Thread de Tomcat liberado inmediatamente, cálculo en ExecutorService");
                
                return response;
            }, taskExecutor)
            .thenApply(resultado -> {
                // 4. Cuando el cálculo termine, Spring envía automáticamente la respuesta
                System.out.println("Respuesta lista para enviar al cliente");
                return ResponseEntity.ok(resultado);
            });
    }
    
    /**
     * COMPARACIÓN: Mismo endpoint pero con .join() - BLOQUEA el thread de Tomcat
     * Demuestra por qué NO deberías usar .join() en endpoints web
     */
    @GetMapping("/cpu-processing-blocking")
    public ResponseEntity<Map<String, Object>> personaCpuProcessingBlocking() throws InterruptedException {
        String tomcatThread = Thread.currentThread().getName();
        System.out.println("BLOCKING - Request recibido en Tomcat thread: " + tomcatThread);
        
        // 1. Trabajo liviano en thread de Tomcat (consulta DB)
        List<PersonaResponseDTO> personas = personaService.getAllPersonas();
        
        // 2. Crear CompletableFuture pero hacer .join() inmediatamente
        CompletableFuture<Map<String, Object>> future = CompletableFuture
            .supplyAsync(() -> {
                String workerThread = Thread.currentThread().getName();
                System.out.println("BLOCKING - Cálculo ejecutándose en: " + workerThread);
                
                // 3. Este trabajo CPU-intensivo se ejecuta en platform threads del ExecutorService
                Map<String, Object> estadisticas = personaService.calcularEstadisticasComplejas(personas);
                
                // Agregar info del thread de Tomcat que recibió el request
                Map<String, Object> response = new HashMap<>();
                response.put("totalPersonas", personas.size());
                response.put("estadisticas", estadisticas);
                response.put("tomcatThread", tomcatThread);
                response.put("mensaje", "Thread de Tomcat BLOQUEADO esperando con .join()");
                
                return response;
            }, taskExecutor);
        
        // 4. ¡AQUÍ ESTÁ EL PROBLEMA! .join() bloquea el thread de Tomcat
        System.out.println("BLOCKING - Thread de Tomcat esperando con .join(): " + tomcatThread);
        Map<String, Object> resultado = future.join(); // ⚠️ BLOQUEA!
        System.out.println("BLOCKING - Thread de Tomcat liberado después de .join(): " + tomcatThread);
        
        return ResponseEntity.ok(resultado);
    }
} 