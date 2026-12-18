# Agente Orquestador

Aplicación de demostración en Java 17 que implementa un **agente orquestador** en español. El agente utiliza LangChain4j con Ollama (o Groq) para clasificar la intención del usuario, devolver la acción como JSON y ejecutar herramientas locales para buscar alumnos por nombre o listar todos los alumnos. Los datos se gestionan con Hibernate/JPA sobre una base de datos H2 persistida en `data/escuela.mv.db`.

## Características

- Clasificación de intenciones mediante un modelo de lenguaje (LLM).
- Respuesta del modelo en JSON con la herramienta (`tool`) y sus parámetros.
- Ejecución de dos herramientas locales:
  - `buscar_alumno`: busca alumnos por nombre (coincidencia parcial, sin distinción de mayúsculas).
  - `listar_alumnos`: devuelve todos los alumnos registrados.
- Respuesta fija cuando la pregunta no está relacionada con alumnos (`ninguna`).
- Persistencia con Hibernate/JPA y base de datos H2 en modo archivo.
- Datos de prueba cargados automáticamente la primera vez que se ejecuta el programa.

## Arquitectura

```
ChatConsola  ->  OrquestadorService  ->  ChatModel (Ollama / Groq)
                        |                      |
                        |                      +-> JSON: {"tool": ..., "parametros": ...}
                        v
                  AlumnoService  ->  AlumnoRepository  ->  Hibernate  ->  H2
```

También existe un punto de entrada no interactivo (`Main`) que demuestra únicamente la capa de persistencia.

## Requisitos

- JDK 17 o superior.
- Maven 3.
- [Ollama](https://ollama.com/) en ejecución en `http://localhost:11434` con el modelo `llama3.2` instalado:
  ```bash
  ollama pull llama3.2
  ```
- Opcional: una clave de API de Groq en la variable de entorno `GROQ_API_KEY` para usar el modelo remoto `llama-3.3-70b-versatile`.

## Compilación

```bash
mvn compile
```

## Ejecución

### Demostración de persistencia (`Main`)

Es la clase configurada por defecto en `pom.xml`:

```bash
mvn exec:java
```

Carga los datos de prueba, lista todos los alumnos y realiza una búsqueda por `"mar"`.

### Chat interactivo del agente (`ChatConsola`)

```bash
mvn exec:java -Dexec.mainClass=com.ejemplo.agente.ChatConsola
```

Ejemplo de sesión:

```
Chat iniciado. Escribe 'salir' para terminar.
Tú: dame los datos de Ana
IA: Alumno{id=1, nombre='Ana García', notas=[Matemáticas: 8.5, Lengua: 7.0, Inglés: 9.0]}
Tú: muéstrame todos
IA: ...
Tú: qué tiempo hace hoy
IA: Solo puedo atender consultas sobre alumnos (buscar uno por nombre o listarlos todos).
Tú: salir
¡Hasta luego!
```

## Estructura del proyecto

```
src/
├── main/
│   ├── java/com/ejemplo/agente/
│   │   ├── Main.java              # Demo de persistencia (clase por defecto)
│   │   ├── ChatConsola.java       # Punto de entrada interactivo del agente
│   │   ├── OrquestadorService.java# Clasificación de intenciones y ejecución de herramientas
│   │   ├── ModeloFactory.java     # Configuración de modelos Ollama y Groq
│   │   ├── AlumnoService.java     # Lógica de negocio y datos de prueba
│   │   ├── AlumnoRepository.java  # Consultas Hibernate/JPA
│   │   ├── Alumno.java            # Entidad Alumno
│   │   ├── Nota.java              # Entidad Nota
│   │   └── HibernateUtil.java     # SessionFactory singleton de Hibernate
│   └── resources/
│       └── hibernate.cfg.xml      # Configuración de Hibernate y H2
data/
└── escuela.mv.db                  # Base de datos H2 (se genera automáticamente)
pom.xml
```

## Tecnologías

- Java 17 y Maven
- Hibernate ORM 6.4.4.Final (JPA)
- H2 Database 2.2.224
- LangChain4j 1.25.0 (Ollama y OpenAI-compatible)
- Jackson 2.17.2
- SLF4J Simple 2.0.12

## Notas

- El esquema de la base de datos se crea/actualiza automáticamente (`hibernate.hbm2ddl.auto=update`), por lo que no hay scripts SQL ni migraciones.
- El archivo `data/escuela.mv.db` se genera en tiempo de ejecución; la ruta depende del directorio desde el que se lance la aplicación.
- `ChatConsola` usa siempre Ollama. El modelo de Groq está disponible en `ModeloFactory.groq()` pero no se utiliza en el chat; requiere la variable de entorno `GROQ_API_KEY`.
- No hay pruebas unitarias en el proyecto.
