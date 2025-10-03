package com.concepts.learning_spring.ConcurrencyAndParalelism.service;

import com.concepts.learning_spring.ConcurrencyAndParalelism.dto.PersonaRequestDTO;
import com.concepts.learning_spring.ConcurrencyAndParalelism.dto.PersonaResponseDTO;
import com.concepts.learning_spring.ConcurrencyAndParalelism.entity.Persona;
import com.concepts.learning_spring.ConcurrencyAndParalelism.exception.PersonaNotFoundException;
import com.concepts.learning_spring.ConcurrencyAndParalelism.repository.PersonaRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.lang.management.ManagementFactory;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.Callable;
import java.util.concurrent.ExecutorService;
import java.util.stream.Collectors;
import java.util.stream.IntStream;

@Service
public class PersonaService {
    
    @Autowired
    private PersonaRepository personaRepository;

    /**
     * El executorService lo estoy injectando aca pero lo defini en un bean en la clase ThreadPoolConfig.
     * De esta forma me aseguro que el pool de threads se maneje de forma centralizada y no se creen nuevos threads cada vez que se llama a un endpoint.
     */
    @Autowired
    private ExecutorService taskExecutor;

    public List<PersonaResponseDTO> getAllPersonas() throws InterruptedException {
        int totalThreads = ManagementFactory.getThreadMXBean().getThreadCount();
        //System.out.println("Total threads activos: " + totalThreads);

        //System.out.println("Inicia Thread: " + Thread.currentThread().getName() + " | Virtual: " + Thread.currentThread().isVirtual());
        // REMOVIDO: Thread.sleep(10000); - Esto bloqueaba el thread de Tomcat!

        //System.out.println("Finaliza Thread: " + Thread.currentThread().getName() + " | Virtual: " + Thread.currentThread().isVirtual());
        return personaRepository.findAll()
                .stream()
                .map(this::convertToResponseDTO)
                .collect(Collectors.toList());
    }
    
    public Optional<PersonaResponseDTO> getPersonaById(UUID id) throws InterruptedException {
        System.out.println("ejecutando endpoint!");
        List<String> lucas = new ArrayList<>();
        //ejecutarTareasEnParalelo(lucas);
        ejecutarTareasEnParaleloBloqueante(lucas);
        System.out.println("fin endpoint!!!!!!!!!!!");
        System.out.println("total lucas: " + lucas.toString());

        return personaRepository.findById(id)
                .map(this::convertToResponseDTO);
    }


    /**
     * Aca aprendemos un poco de paralelismo con ExecutorService.
     * Al usar el taskExecutor(ExecutorService) se ejecutan tareas en parelelo (dependiendo de la cantidad de threads que tenga el pool).
     * Todas estas tareas no son bloqueantes con el thread principal,
     * por lo cual la logica se sigue ejecutando y finaliza mientras las tareas se ejecutan en segundo plano.
     *
     * Como aprendizaje aca es importante destacar que este codigo se va a ejecutar de forma paralela pero sin esperar a
     * que finalize para seguir con las proximas lineas dew codigo que sigan a la llamada de este metodo
     *
     * le paso una lista de strings para quye se vea en el thread main como es que la lista se imprimre vacia al ser este metodo no bloqueante.
     */
    public void ejecutarTareasEnParalelo(List<String> lucas) {
        for (int i = 1; i <= 10; i++) {
            final int taskNumber = i;
            taskExecutor.submit(() -> {
                try {
                    System.out.println("Task " + taskNumber +
                            " ejecutándose en: " + Thread.currentThread().getName());
                    Thread.sleep(2000); // simula trabajo
                    lucas.add("Lucas");
                    System.out.println("Task " + taskNumber +
                            " finalizó en: " + Thread.currentThread().getName());
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                }
            });
        }
    }


    /**
     * Logica similar a la de arriba pero aca usamos invokeAll que bloquea el thread principal hasta que todas las tareas finalicen.
     * Por lo cual, al finalizar este metodo, la lista lucas ya va a tener todos los elementos agregados por las tareas.
     */
    public void ejecutarTareasEnParaleloBloqueante(List<String> lucas) throws InterruptedException {
        List<Callable<Void>> tareas = IntStream.rangeClosed(1, 10)
                .mapToObj(i -> (Callable<Void>) () -> {
                    System.out.println("Task " + i + " ejecutándose");
                    Thread.sleep(2000);
                    lucas.add("Lucas");
                    System.out.println("Task " + i + " finalizó");
                    return null;
                })
                .toList();

        System.out.println("Esto cuando sucede?????");
        taskExecutor.invokeAll(tareas); // bloquea hasta que TODAS terminen
    }


    
    public PersonaResponseDTO createPersona(PersonaRequestDTO personaRequestDTO) {
        Persona persona = convertToEntity(personaRequestDTO);
        Persona savedPersona = personaRepository.save(persona);
        return convertToResponseDTO(savedPersona);
    }
    
    public Optional<PersonaResponseDTO> updatePersona(UUID id, PersonaRequestDTO personaRequestDTO) {
        return personaRepository.findById(id)
                .map(existingPersona -> {
                    existingPersona.setNombre(personaRequestDTO.getNombre());
                    existingPersona.setApellido(personaRequestDTO.getApellido());
                    existingPersona.setEdad(personaRequestDTO.getEdad());
                    existingPersona.setPeso(personaRequestDTO.getPeso());
                    Persona updatedPersona = personaRepository.save(existingPersona);
                    return convertToResponseDTO(updatedPersona);
                });
    }
    
    @Transactional
    public void deletePersona(UUID id) {
        if (!personaRepository.existsById(id)) {
            throw new PersonaNotFoundException(id);
        }
        personaRepository.deleteById(id);
    }
    
    /**
     * Cálculo CPU-intensivo para demostrar paralelización con ExecutorService
     */
    public Map<String, Object> calcularEstadisticasComplejas(List<PersonaResponseDTO> personas) {
        long startTime = System.currentTimeMillis();
        String threadName = Thread.currentThread().getName();
        
        System.out.println("Iniciando cálculo CPU-intensivo en thread: " + threadName);
        
        // Simular trabajo CPU intensivo
        Map<String, Object> estadisticas = new HashMap<>();
        
        if (!personas.isEmpty()) {
            // Calcular promedios
            double promedioEdad = personas.stream()
                    .mapToInt(PersonaResponseDTO::getEdad)
                    .average()
                    .orElse(0.0);
            
            double promedioPeso = personas.stream()
                    .mapToDouble(PersonaResponseDTO::getPeso)
                    .average()
                    .orElse(0.0);
            
            // Simular cálculo pesado con loops
            double factorComplejo = calcularFactorComplejo(personas.size());
            
            // Ordenar por edad para percentiles (trabajo CPU intensivo)
            List<Integer> edadesOrdenadas = personas.stream()
                    .map(PersonaResponseDTO::getEdad)
                    .sorted()
                    .collect(Collectors.toList());
            
            int percentil95Edad = calcularPercentil(edadesOrdenadas, 95);
            
            estadisticas.put("promedioEdad", Math.round(promedioEdad * 100.0) / 100.0);
            estadisticas.put("promedioPeso", Math.round(promedioPeso * 100.0) / 100.0);
            estadisticas.put("percentil95Edad", percentil95Edad);
            estadisticas.put("factorComplejo", Math.round(factorComplejo * 100.0) / 100.0);
        }
        
        long endTime = System.currentTimeMillis();
        estadisticas.put("tiempoCalculoMs", endTime - startTime);
        estadisticas.put("threadProcesamiento", threadName);
        
        System.out.println("Cálculo finalizado en thread: " + threadName + 
                          " - Tiempo: " + (endTime - startTime) + "ms");
        
        return estadisticas;
    }
    
    /**
     * Simula trabajo CPU intensivo con cálculos matemáticos
     */
    private double calcularFactorComplejo(int n) {
        double resultado = 0.0;
        // Simular trabajo CPU intensivo
        for (int i = 1; i <= n * 100000; i++) {
            resultado += Math.sin(i) * Math.cos(i) * Math.sqrt(i);
            if (i % 50000 == 0) {
                // Simular más trabajo
                resultado = Math.log(resultado + 1);
            }
        }
        return resultado;
    }
    
    /**
     * Calcula percentil de una lista ordenada
     */
    private int calcularPercentil(List<Integer> valoresOrdenados, int percentil) {
        if (valoresOrdenados.isEmpty()) return 0;
        
        int index = (int) Math.ceil((percentil / 100.0) * valoresOrdenados.size()) - 1;
        index = Math.max(0, Math.min(index, valoresOrdenados.size() - 1));
        
        return valoresOrdenados.get(index);
    }
    
    private PersonaResponseDTO convertToResponseDTO(Persona persona) {
        return new PersonaResponseDTO(
                persona.getId(),
                persona.getNombre(),
                persona.getApellido(),
                persona.getEdad(),
                persona.getPeso()
        );
    }
    
    private Persona convertToEntity(PersonaRequestDTO personaRequestDTO) {
        Persona persona = new Persona();
        persona.setNombre(personaRequestDTO.getNombre());
        persona.setApellido(personaRequestDTO.getApellido());
        persona.setEdad(personaRequestDTO.getEdad());
        persona.setPeso(personaRequestDTO.getPeso());
        return persona;
    }
} 