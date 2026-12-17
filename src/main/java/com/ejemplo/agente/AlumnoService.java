package com.ejemplo.agente;


import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

public class AlumnoService {

    private final AlumnoRepository repository;

    public AlumnoService(AlumnoRepository repository) {
        this.repository = repository;
    }

    public List<Alumno> listarTodos() {
        return repository.listarTodos();
    }

    public List<Alumno> buscarPorNombre(String nombre) {
        return repository.buscarPorNombre(nombre);
    }

    public void cargarDatosDePrueba() {
        Set<String> existentes = repository.listarTodos().stream()
                .map(Alumno::getNombre)
                .collect(Collectors.toSet());

        Map<String, Map<String, Double>> datos = Map.of(
                "Ana García",    Map.of("Matemáticas", 8.5, "Lengua", 7.0, "Inglés", 9.0),
                "Luis Martínez", Map.of("Matemáticas", 5.5, "Lengua", 6.0),
                "Marta López",   Map.of("Matemáticas", 9.5, "Historia", 8.0, "Inglés", 7.5),
                "Pedro Sánchez", Map.of("Lengua", 4.5, "Historia", 6.5, "Inglés", 5.0)
        );

        datos.forEach((nombre, notas) -> {
            if (existentes.contains(nombre)) {
                return;
            }
            Alumno alumno = new Alumno(nombre);
            notas.forEach(alumno::addNota);
            repository.guardar(alumno);
        });
    }
}
