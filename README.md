# Desafío Técnico: Servlets y AJAX

Aplicación web de gestión de empleados implementada con **Java 8**, **Spring Boot**, **Servlets**, **JDBC**, **H2** y **JavaScript vanilla con Fetch API**.

## Tecnologías

- Java 8
- Spring Boot 2.7.18 con Apache Tomcat embebido
- Servlet API (`@WebServlet`)
- JDBC (sin JPA/Hibernate)
- H2 Database (en memoria)
- HTML5 + CSS3 + JavaScript (sin frameworks frontend)
- Maven

## Requisitos Previos

- **Java 8** o superior instalado
- **Maven 3.6+** instalado

## Cómo Ejecutar

### Opción 1: Maven

```bash
# Clonar el repositorio
git clone <url-del-repositorio>
cd desafio-servlets-ajax

# Compilar y ejecutar
mvn spring-boot:run
```

### Opción 2: JAR ejecutable

```bash
mvn clean package
java -jar target/desafio-servlets-ajax-1.0.0.jar
```

La aplicación estará disponible en: **http://localhost:8080**

## Endpoints

| Método | URL | Descripción |
|--------|-----|-------------|
| GET | `/api/empleados` | Lista todos los empleados |
| POST | `/api/empleados` | Crea un nuevo empleado |
| DELETE | `/api/empleados?id={id}` | Elimina un empleado por ID |

### Ejemplo POST - Crear Empleado

```json
{
  "nombre": "Juan",
  "apellido": "Pérez",
  "rut": "12345678-5",
  "cargo": "Desarrollador",
  "salarioBase": 800000,
  "bono": 100000,
  "descuentos": 50000
}
```

### Ejemplo Respuesta Error (HTTP 400)

```json
{
  "errores": [
    "El salario base no puede ser menor a $400,000",
    "Ya existe un empleado con el RUT ingresado"
  ]
}
```

## Reglas de Negocio

Las siguientes validaciones se aplican tanto en frontend como en backend:

1. **RUT único**: No se permiten empleados con RUT/DNI duplicado
2. **Salario mínimo**: El salario base no puede ser menor a $400,000
3. **Bono máximo**: El bono no puede superar el 50% del salario base
4. **Descuentos máximos**: Los descuentos no pueden superar el salario base
5. **Campos obligatorios**: Nombre, Apellido, RUT, Cargo y Salario Base son requeridos
6. **Formato RUT**: Se valida el dígito verificador usando módulo 11

## Estructura del Proyecto

```
src/main/java/com/desafio/
├── DesafioApplication.java          # Clase principal Spring Boot
├── config/
│   └── JacksonConfig.java           # Configuración ObjectMapper
├── model/
│   └── Empleado.java                # Modelo de datos
├── repository/
│   └── EmpleadoRepository.java      # Acceso a datos con JDBC
├── servlet/
│   └── EmpleadoServlet.java         # Servlet con GET, POST, DELETE
└── util/
    └── RutValidator.java            # Validador de RUT chileno

src/main/resources/
├── application.properties           # Configuración de la aplicación
├── schema.sql                       # Esquema de base de datos
└── static/
    └── index.html                   # Interfaz web con AJAX
```

## Consola H2

Para inspeccionar la base de datos en memoria:

- URL: http://localhost:8080/h2-console
- JDBC URL: `jdbc:h2:mem:desafiodb`
- Usuario: `sa`
- Password: *(vacío)*

## Decisiones de Diseño

- **Servlet puro** (`@WebServlet`) en lugar de `@RestController` de Spring MVC, cumpliendo el requisito de usar Servlets.
- **JDBC directo** en lugar de JPA/Hibernate, cumpliendo el requisito de usar JDBC para la conexión a BD.
- **BigDecimal** para valores monetarios, evitando problemas de precisión con `double`.
- **Validación duplicada** en frontend y backend: el frontend valida para mejorar la experiencia de usuario; el backend valida para garantizar la integridad de los datos.
- **Fetch API** para las peticiones AJAX, sin dependencias externas.
