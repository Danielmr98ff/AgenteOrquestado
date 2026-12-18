package com.ejemplo.agente;

import dev.langchain4j.model.chat.ChatModel;

import java.util.Scanner;

public class ChatConsola {

    public static void main(String[] args) {

        ChatModel modelo = ModeloFactory.ollama();

        Scanner scanner = new Scanner(System.in);
        System.out.println("Chat iniciado. Escribe 'salir' para terminar.");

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
                String respuesta = modelo.chat(entrada);
                System.out.println("IA: " + respuesta);
            } catch (Exception e) {
                System.out.println("Error al llamar al modelo: " + e.getMessage());
            }
        }
        scanner.close();
    }
}
