package com.ejemplo.agente;


import java.util.List;

public class Main {


    public static void main(String[] args) {
        AlumnoService service = new AlumnoService(
                new AlumnoRepository(HibernateUtil.getSessionFactory()));


        try {
            service.cargarDatosDePrueba();

            System.out.println("=== Todos los alumnos ===");
            imprimir(service.listarTodos());

            String busqueda = "mar";
            System.out.println("\n=== Búsqueda por nombre: \"" + busqueda + "\" ===");
            imprimir(service.buscarPorNombre(busqueda));
        } finally {
            HibernateUtil.cerrar();
        }
    }

    private static void imprimir(List<Alumno> alumnos) {
        if (alumnos.isEmpty()) {
            System.out.println("(sin resultados)");
            return;
        }
        for (Alumno a : alumnos) {
            System.out.println(a.getNombre());
            a.getNotas().forEach(n -> System.out.println("   - " + n));
        }
    }
}