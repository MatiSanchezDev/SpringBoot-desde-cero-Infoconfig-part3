# Spring Boot desde Cero — Parte 3: Manejo de Excepciones

Proyecto del curso Spring Boot desde cero con InfoConfig. Esta parte está enfocada en el **manejo de excepciones** dentro de una API REST, cubriendo dos enfoques principales: el manejador global con `@ControllerAdvice` y el manejo local con `try-catch` en el controlador.

---

## Tecnologías utilizadas

| Tecnología | Versión |
|---|---|
| Java | 25 |
| Spring Boot | 4.0.6 |
| Maven | Wrapper incluido |
| Lombok | Última estable |

---

## Estructura del proyecto

```
src/
└── main/
    └── java/
        └── com/mattdev/excepciones/
            ├── ExcepcionesApplication.java       # Punto de entrada
            ├── Controller/
            │   └── Operaciones.java              # Endpoints que disparan excepciones aritméticas y de nulos
            ├── Controllers/
            │   └── ArchivoController.java         # Endpoint que lee archivos del sistema
            ├── ErrorManager/
            │   └── ManejoErrores.java             # Manejador global de errores (@ControllerAdvice)
            └── Service/
                └── FileContent.java               # Servicio de lectura de archivos
```

---

## Endpoints disponibles

### 1. División aritmética
```
GET /api/division?numero={valor}
```
**Propósito:** Divide 20 entre el número recibido. Está diseñado para demostrar excepciones reales:

| Entrada | Excepción disparada | Respuesta |
|---|---|---|
| `?numero=4` | Ninguna | `Resultado: 5` |
| `?numero=0` | `ArithmeticException` | `400 - ERROR: Division entre cero no permitida.` |
| `?numero=abc` | `NumberFormatException` | `400 - ERROR: Debe ingresar un número para poder dividir.` |

---

### 2. Valor nulo
```
GET /valornulo
```
**Propósito:** Llama a `.length()` sobre una variable `String` con valor `null`, disparando una `NullPointerException`.

| Excepción disparada | Respuesta |
|---|---|
| `NullPointerException` | `400 - ERROR: El valor de la variable no debe ser null.` |

---

### 3. Lectura de archivo
```
GET /archivo/lectura?ruta={ruta_absoluta}
```
**Propósito:** Lee el contenido de un archivo del sistema de archivos dada una ruta. Maneja errores de forma **local** en el controlador.

| Escenario | Respuesta |
|---|---|
| Archivo encontrado | `200 - contenido del archivo` |
| Ruta inválida o archivo inexistente | `500 - Error en lectura de archivo...` |

---

## Conceptos clave aprendidos

### `@ControllerAdvice` — Manejador global de excepciones

Es una anotación de Spring que permite aplicar lógica de manejo de errores de forma **global a todos los controladores** de la aplicación. No necesitás repetir `try-catch` en cada endpoint.

```java
@ControllerAdvice
public class ManejoErrores {

    @ExceptionHandler(ArithmeticException.class)
    public ResponseEntity<String> handlerArithmeticException(ArithmeticException ERROR) {
        return new ResponseEntity<>("ERROR: Division entre cero no permitida.", HttpStatus.BAD_REQUEST);
    }
}
```

**¿Cómo funciona?**
1. Un endpoint lanza una excepción no capturada.
2. Spring intercepta esa excepción antes de devolver el error genérico al cliente.
3. Busca un método anotado con `@ExceptionHandler` que coincida con el tipo de excepción.
4. Ejecuta ese método y devuelve su `ResponseEntity` como respuesta HTTP.

---

### `@ExceptionHandler` — Handler para un tipo específico de excepción

Se coloca sobre un método dentro de una clase `@ControllerAdvice` (o dentro del mismo controlador para scope local). Recibe como parámetro la excepción que maneja.

```java
@ExceptionHandler(NumberFormatException.class)
public ResponseEntity<String> handlerNumberFormatException(NumberFormatException ERROR) {
    return new ResponseEntity<>("ERROR: Debe ingresar un número.", HttpStatus.BAD_REQUEST);
}
```

Podés definir tantos handlers como tipos de excepción necesites manejar.

---

### `ResponseEntity<T>` — Control total sobre la respuesta HTTP

`ResponseEntity` te permite construir la respuesta HTTP con control total: status code, headers y body.

```java
// Forma 1: Constructor con body y status
return new ResponseEntity<>("mensaje de error", HttpStatus.BAD_REQUEST);

// Forma 2: Builder más legible
return ResponseEntity.ok("todo bien");
return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("algo falló");
```

---

### Manejo local con `try-catch` en el controlador

Alternativa al manejador global. Útil cuando la lógica de error es específica de un endpoint y no tiene sentido centralizarla.

```java
@GetMapping("/lectura")
public ResponseEntity<String> lectura(@RequestParam String ruta) {
    try {
        String elArchivo = contenido.lecturaArchivo(ruta);
        return ResponseEntity.ok(elArchivo);
    } catch (RuntimeException ERROR) {
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body("Error en lectura de archivo" + ERROR);
    }
}
```

---

### Patrón: relanzar excepciones checked como unchecked

El servicio `FileContent` usa este patrón muy común: captura una excepción **checked** (`IOException`) y la relanza como **unchecked** (`RuntimeException`) para que pueda propagarse sin obligar a cada capa a declararla con `throws`.

```java
// En el Service
try {
    Path v_ruta = Paths.get(ruta);
    return Files.readString(v_ruta);
} catch (IOException ERROR) {
    throw new RuntimeException("Error en lectura de archivo" + ERROR.getMessage(), ERROR);
}
```

**¿Por qué?**
- `IOException` es una excepción checked → Java obliga a manejarla o declararla.
- Envolviéndola en `RuntimeException` la convertís en unchecked → puede propagarse libremente hacia el controlador sin contaminar las firmas de todos los métodos intermedios.
- Siempre pasá la excepción original como `cause` (segundo argumento) para no perder el stack trace.

---

## Diferencia clave: `@ControllerAdvice` vs `try-catch` local

| Criterio | `@ControllerAdvice` | `try-catch` local |
|---|---|---|
| Alcance | Toda la aplicación | Solo ese método/controlador |
| Repetición de código | Ninguna | Puede repetirse en varios endpoints |
| Flexibilidad | Medio (mismo handler para todos) | Alta (respuesta personalizada por caso) |
| Recomendado cuando | Errores genéricos y reutilizables | Lógica muy específica del endpoint |

**Regla práctica:** Usá `@ControllerAdvice` para los errores comunes (`400`, `404`, `500`) y `try-catch` local solo cuando necesitás una respuesta muy específica que no aplica al resto de la app.

---

## Excepciones cubiertas en el proyecto

| Excepción Java | Cuándo ocurre | HTTP Status |
|---|---|---|
| `ArithmeticException` | División por cero | 400 Bad Request |
| `NumberFormatException` | `Integer.parseInt()` sobre un no-número | 400 Bad Request |
| `NullPointerException` | Llamada a método sobre objeto `null` | 400 Bad Request |
| `RuntimeException` (wrapping IOException) | Archivo no encontrado o sin permisos | 500 Internal Server Error |

---

## Cómo ejecutar el proyecto

```bash
# Con Maven Wrapper (recomendado)
./mvnw spring-boot:run

# O en Windows
mvnw.cmd spring-boot:run
```

La API queda disponible en `http://localhost:8080`.

---

## Repositorios del curso

| Parte | Tema | Repositorio |
|---|---|---|
| Parte 1 | Introducción a Spring Boot | — |
| Parte 2 | API REST — Librería | [SpringBoot-desde-cero-Infoconfig-part2](https://github.com/MatiSanchezDev/SpringBoot-desde-cero-infoconfig-part2) |
| Parte 3 | Manejo de Excepciones | Este repositorio |
