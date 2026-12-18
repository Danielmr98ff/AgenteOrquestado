package com.ejemplo.agente;

import com.ejemplo.agente.AlumnoService;
import com.ejemplo.agente.ModeloFactory;
import com.ejemplo.agente.OrquestadorService;
import dev.langchain4j.model.chat.ChatModel;

import java.util.Scanner;

public class ChatConsola {

    public static void main(String[] args) {
        ChatModel modelo = ModeloFactory.ollama();

        OrquestadorService orquestador = new OrquestadorService(
                modelo,
                new AlumnoService(new AlumnoRepository(HibernateUtil.getSessionFactory()))
        );

        Scanner scanner = new Scanner(System.in);
        System.out.println("Chat iniciado. Escribe 'salir' para terminar.");

        try {
            while (true) {
                System.out.print("Tú: ");
                String entrada = scanner.nextLine().trim();

                if (entrada.equalsIgnoreCase("salir")) {
                    System.out.println("¡Hasta luego!");
                    break;
                }
                if (entrada.isEmpty()) {
                    continue;
                }

                try {
                    String respuesta = orquestador.procesar(entrada);
                    System.out.println("IA: " + respuesta);
                } catch (Exception e) {
                    System.out.println("Error al llamar al modelo: " + e.getMessage());
                }
            }
        } finally {
            scanner.close();
            HibernateUtil.cerrar();
        }
    }
}