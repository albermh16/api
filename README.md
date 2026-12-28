# API de gestión de eventos

API REST desarrollada con Java 17 y Spring Boot 3.5.6 para gestionar eventos, categorías y ponentes. El proyecto separa controladores, servicios, repositorios, DTO, mapeadores y configuración de seguridad.

## Tecnologías

- Java 17 y Maven
- Spring Boot Web, Spring Data JPA y Spring Security
- JWT para autenticación
- Bean Validation
- MapStruct y Lombok
- H2 y PostgreSQL (dependiendo de la configuración)
- OpenAPI / Swagger UI
- JUnit 5 y Mockito para pruebas

## Funcionalidades visibles en el código

- Autenticación y registro mediante `/api/v1/auth`.
- Gestión de eventos, categorías y ponentes.
- Paginación y filtrado por nombre en la consulta de eventos.
- DTO de petición/respuesta y mapeo entre DTO y entidades.
- Validación de datos y manejo centralizado de excepciones.
- Autorización por roles en los controladores.

## Requisitos

- JDK 17
- Maven Wrapper incluido
- La base de datos configurada para el perfil activo

## Configuración y ejecución

La aplicación activa el perfil `local` por defecto y utiliza una base de datos H2 en memoria, por lo que puedes probar la API sin configurar PostgreSQL. Los datos se recrean al reiniciar. Este perfil usa una clave JWT de desarrollo: no la reutilices en despliegues. Para usar PostgreSQL, activa el perfil `dev` y configura `NEON_DB_URL`, `NEON_DB_USER`, `NEON_DB_PASSWORD` y `JWT_SECRET` como variables de entorno. En producción, activa `prod`, define las mismas variables y utiliza una clave JWT aleatoria y suficientemente larga. El perfil `prod` valida el esquema existente en lugar de modificarlo automáticamente.

En Linux/macOS:

```bash
./mvnw spring-boot:run
```

En Windows:

```powershell
.mvnw.cmd spring-boot:run
```

Para ejecutar las pruebas automatizadas:

```bash
./mvnw test
```

La existencia de pruebas no implica que se hayan ejecutado en todos los entornos; comprueba el resultado del comando antes de publicar un estado de CI.

## Endpoints principales

La lista se ha elaborado a partir de los mappings de los controladores:

| Recurso | Operaciones |
|---|---|
| `/api/v1/auth` | `POST /login`, `POST /register` |
| `/api/v1/events` | `GET` paginado, `POST`, `GET /{id}`, `PUT /{id}`, `DELETE /{id}` |
| `/api/v1/categories` | `GET`, `GET /{id}`, `POST`, `PUT /{id}`, `DELETE /{id}` |
| `/api/v1/speakers` | `GET`, `GET /{id}`, `POST`, `PUT /{id}`, `DELETE /{id}` |

Los controladores de eventos también incluyen rutas de consulta destinadas a comparar estrategias de carga de datos: `/api/v1/events/problematic`, `/api/v1/events/optimized-join-fetch` y `/api/v1/events/optimized/all-details`. La primera está documentada en el código como ejemplo de un posible problema N+1, no como una recomendación de diseño para producción.

Si la aplicación arranca correctamente con la configuración local, la interfaz de Swagger UI de springdoc suele estar disponible en `/swagger-ui/index.html`; verifica la URL en el entorno de ejecución.

## Pruebas y estado

El repositorio incluye pruebas de servicio y de controlador. Ejecuta `./mvnw test` y revisa el informe antes de afirmar que la suite pasa. No se publica aquí una cifra de cobertura porque no se ha verificado un informe de cobertura actual.

## Seguridad

- El registro público asigna el rol `ROLE_USER`; no se aceptan roles privilegiados enviados por el cliente.
- Los usuarios y eventos de demostración se cargan solo con el perfil `local`.
- No guardes secretos ni credenciales reales en el repositorio. Usa variables de entorno para los perfiles `dev` y `prod`.

## Estructura

```text
src/main/java/com/gestion/eventos/api/
├── controller/
├── data/
├── domain/
├── dto/
├── exception/
├── mapper/
├── repository/
├── security/
└── service/
```

## Mejoras pendientes

- Externalizar y revisar la configuración de base de datos y JWT para cada entorno.
- Verificar las pruebas con una ejecución limpia de Maven.
- Revisar logs y archivos generados antes de distribuir el repositorio.
- Completar ejemplos de petición/respuesta a partir de los contratos reales de cada endpoint.
