package com.ejemplo.agente;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import dev.langchain4j.data.message.SystemMessage;
import dev.langchain4j.data.message.UserMessage;
import dev.langchain4j.model.chat.ChatModel;

import java.util.List;
import java.util.stream.Collectors;

public class OrquestadorService {

    private static final String PROMPT_SISTEMA = """
            Eres un clasificador de intenciones para una aplicación de gestión de alumnos.
            Responde ÚNICAMENTE con un objeto JSON, sin texto adicional ni bloques de código.

            Tools disponibles:
            1. buscar_alumno: busca un alumno por nombre.
               {"tool":"buscar_alumno","parametros":{"nombre":"<nombre>"}}
            2. listar_alumnos: devuelve todos los alumnos.
               {"tool":"listar_alumnos","parametros":{}}
            3. ninguna: úsala si la pregunta no tiene relación con alumnos.
               {"tool":"ninguna","parametros":{}}

            Ejemplos:
            "dame los datos de Ana" -> {"tool":"buscar_alumno","parametros":{"nombre":"Ana"}}
            "muéstrame todos" -> {"tool":"listar_alumnos","parametros":{}}
            "qué tiempo hace hoy" -> {"tool":"ninguna","parametros":{}}
            """;

    private static final String AVISO =
            "Solo puedo atender consultas sobre alumnos (buscar uno por nombre o listarlos todos).";

    private final ChatModel modelo;
    private final AlumnoService alumnoService;
    private final ObjectMapper mapper = new ObjectMapper();

    public OrquestadorService(ChatModel modelo, AlumnoService alumnoService) {
        this.modelo = modelo;
        this.alumnoService = alumnoService;
    }

    public String procesar(String mensajeUsuario) {
        String respuestaLlm = modelo.chat(
                SystemMessage.from(PROMPT_SISTEMA),
                UserMessage.from(mensajeUsuario)
        ).aiMessage().text();

        try {
            JsonNode json = mapper.readTree(extraerJson(respuestaLlm));
            String tool = json.path("tool").asText("");
            JsonNode parametros = json.path("parametros");
            return ejecutarTool(tool, parametros);
        } catch (Exception e) {
            return AVISO;
        }
    }

    private String ejecutarTool(String tool, JsonNode parametros) {
        switch (tool) {
            case "buscar_alumno": {
                String nombre = parametros.path("nombre").asText("").trim();
                if (nombre.isEmpty()) {
                    return "Dime el nombre del alumno que quieres buscar.";
                }
                List<Alumno> encontrados = alumnoService.buscarPorNombre(nombre);
                return encontrados.isEmpty()
                        ? "No he encontrado ningún alumno llamado " + nombre + "."
                        : formatear(encontrados);
            }
            case "listar_alumnos": {
                List<Alumno> todos = alumnoService.listarTodos();
                return todos.isEmpty() ? "No hay alumnos registrados." : formatear(todos);
            }
            default:
                return AVISO;
        }
    }

    private String formatear(List<Alumno> alumnos) {
        return alumnos.stream()
                .map(Alumno::toString)
                .collect(Collectors.joining("\n"));
    }

    private String extraerJson(String texto) {
        int inicio = texto.indexOf('{');
        int fin = texto.lastIndexOf('}');
        if (inicio == -1 || fin <= inicio) {
            throw new IllegalArgumentException("Sin JSON");
        }
        return texto.substring(inicio, fin + 1);
    }
}
