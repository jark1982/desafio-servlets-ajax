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
git clone https://github.com/jark1982/desafio-servlets-ajax.git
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

## Pruebas con Postman

Se incluye una coleccion de Postman con 12 requests listos para validar todos los endpoints y reglas de negocio.

### Importar la coleccion

1. Abrir Postman
2. Click en **File > Import**
3. Seleccionar el archivo `Desafio_Empleados.postman_collection.json` ubicado en la raiz del proyecto

### Requests incluidos

| # | Request | Metodo | Respuesta esperada |
|---|---------|--------|--------------------|
| 1 | Listar Empleados | GET | 200 - Lista JSON |
| 2 | Crear Empleado - Caso exitoso | POST | 201 - Empleado creado |
| 3 | Crear Empleado - Segundo empleado | POST | 201 - Empleado creado |
| 4 | Crear Empleado - RUT duplicado | POST | 400 - Error validacion |
| 5 | Crear Empleado - Salario bajo | POST | 400 - Error validacion |
| 6 | Crear Empleado - Bono excede 50% | POST | 400 - Error validacion |
| 7 | Crear Empleado - Descuentos exceden salario | POST | 400 - Error validacion |
| 8 | Crear Empleado - Campos vacios | POST | 400 - Error validacion |
| 9 | Crear Empleado - RUT invalido | POST | 400 - Error validacion |
| 10 | Eliminar Empleado - Caso exitoso | DELETE | 200 - Eliminado |
| 11 | Eliminar Empleado - No existe | DELETE | 404 - No encontrado |
| 12 | Eliminar Empleado - Sin ID | DELETE | 400 - Error validacion |

> La coleccion usa la variable `{{base_url}}` configurada como `http://localhost:8080`. Asegurese de tener la aplicacion corriendo antes de ejecutar los requests.

## Tests Unitarios y de Integracion

El proyecto incluye 30 tests automatizados:

```bash
mvn test
```

| Clase | Tests | Tipo |
|-------|-------|------|
| `RutValidatorTest` | 7 | Unitario - Validacion de RUT chileno |
| `EmpleadoRepositoryTest` | 9 | Unitario - Operaciones JDBC sobre H2 |
| `EmpleadoServletTest` | 14 | Integracion - Endpoints HTTP completos |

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
