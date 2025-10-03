# University Management System

## 🎯 Descripción del Sistema

Sistema de gestión universitaria implementado con Spring Boot que permite administrar estudiantes, cursos y sus inscripciones. El sistema sigue las mejores prácticas de desarrollo con arquitectura por capas, inyección de dependencias por constructor, y manejo de excepciones personalizado.

## 🏗️ Arquitectura

El sistema está organizado en el package `university` con la siguiente estructura:

```
university/
├── entity/          # Entidades JPA
├── dto/            # DTOs de entrada y salida
├── model/          # Modelos de dominio para la capa de servicio
├── repository/     # Interfaces y implementaciones de repositorio
├── service/        # Interfaces y implementaciones de servicio
├── controller/     # Controladores REST
├── mapper/         # Mappers de MapStruct
├── exception/      # Excepciones personalizadas
└── config/         # Configuraciones (Swagger)
```

## 📊 Modelo de Datos

### Entidades

1. **Student** (`students`)
   - `id` (UUID) - Primary Key
   - `student_name` (VARCHAR 100) - Nombre del estudiante
   - `student_email` (VARCHAR 150) - Email único del estudiante
   - Campos de auditoría heredados de `BaseEntity`

2. **Course** (`courses`)
   - `id` (UUID) - Primary Key
   - `course_name` (VARCHAR 100) - Nombre del curso
   - Campos de auditoría heredados de `BaseEntity`

3. **Enrollment** (`enrollments`) - Tabla intermedia
   - `id` (UUID) - Primary Key
   - `student_id` (UUID) - Foreign Key a Student
   - `course_id` (UUID) - Foreign Key a Course
   - `enrollment_date` (DATETIME) - Fecha de inscripción
   - `status` (ENUM) - Estado de la inscripción (ACTIVE, INACTIVE, COMPLETED, DROPPED)
   - Campos de auditoría heredados de `BaseEntity`

### Campos de Auditoría (BaseEntity)
- `created_at` - Timestamp de creación (automático)
- `updated_at` - Timestamp de última actualización (automático)
- `deleted_at` - Timestamp de eliminación lógica (soft delete)
- `updated_by` - UUID del usuario que realizó la última modificación

## 🚀 Características Implementadas

### ✅ Tecnologías y Patrones
- **Spring Boot 3.5.4** con Java 21
- **JPA/Hibernate** para persistencia
- **EntityManager** en repositories para mayor control
- **Inyección por constructor** (sin @Autowired)
- **Lombok** para reducción de código boilerplate
- **MapStruct** para mapeo entre DTOs y entidades
- **Swagger/OpenAPI** para documentación de APIs
- **Soft Delete** implementado en todas las entidades
- **Manejo de excepciones global** con @RestControllerAdvice

### ✅ Funcionalidades

#### Admin Controller (`/api/admin`)
- **Gestión de Estudiantes:**
  - `POST /students` - Crear estudiante
  - `GET /students` - Listar estudiantes (paginado)
  - `GET /students/{id}` - Obtener estudiante por ID
  - `PUT /students/{id}` - Actualizar estudiante
  - `DELETE /students/{id}` - Eliminar estudiante (soft delete)

- **Gestión de Cursos:**
  - `POST /courses` - Crear curso
  - `GET /courses` - Listar cursos (paginado)
  - `GET /courses/{id}` - Obtener curso por ID
  - `PUT /courses/{id}` - Actualizar curso
  - `DELETE /courses/{id}` - Eliminar curso (soft delete)

#### Student Controller (`/api/students`)
- **Perfil del Estudiante:**
  - `GET /{studentId}/profile` - Obtener perfil del estudiante

- **Gestión de Inscripciones:**
  - `GET /{studentId}/courses` - Obtener cursos del estudiante
  - `POST /{studentId}/courses` - Inscribirse en un curso
  - `DELETE /{studentId}/courses/{courseId}` - Desinscribirse de un curso
  - `PUT /{studentId}/courses` - Actualizar todas las inscripciones

- **Exploración de Cursos:**
  - `GET /courses/available` - Ver todos los cursos disponibles
  - `GET /courses/{courseId}` - Ver detalles de un curso

## 🔧 Configuración

### Base de Datos
```properties
# MySQL Configuration
spring.datasource.url=jdbc:mysql://localhost:3306/learning_spring_db?createDatabaseIfNotExist=true&useSSL=false&serverTimezone=UTC&allowPublicKeyRetrieval=true
spring.datasource.username=root
spring.datasource.password=Notebook123!
spring.jpa.hibernate.ddl-auto=update
```

### Swagger
```properties
# Swagger/OpenAPI Configuration
springdoc.api-docs.path=/api-docs
springdoc.swagger-ui.path=/swagger-ui.html
springdoc.swagger-ui.enabled=true
```

## 📚 Uso del Sistema

### 1. Acceso a la Documentación
Una vez iniciada la aplicación, accede a:
- **Swagger UI:** http://localhost:8080/swagger-ui.html
- **API Docs:** http://localhost:8080/api-docs

### 2. Flujo de Trabajo Típico

1. **Admin crea cursos:**
   ```bash
   POST /api/admin/courses
   {
     "courseName": "Introduction to Computer Science"
   }
   ```

2. **Admin crea estudiantes:**
   ```bash
   POST /api/admin/students
   {
     "studentName": "John Doe",
     "studentEmail": "john.doe@university.edu"
   }
   ```

3. **Estudiante se inscribe en cursos:**
   ```bash
   POST /api/students/{studentId}/courses
   {
     "courseId": "course-uuid-here"
   }
   ```

## 🛡️ Manejo de Errores

El sistema incluye manejo global de excepciones con respuestas estructuradas:

- **404 Not Found** - Recurso no encontrado
- **409 Conflict** - Recurso duplicado
- **400 Bad Request** - Datos de entrada inválidos
- **500 Internal Server Error** - Error interno del servidor

### Ejemplo de Respuesta de Error
```json
{
  "timestamp": "2024-01-15T10:30:00",
  "status": 404,
  "error": "Student Not Found",
  "message": "Student not found with ID: 123e4567-e89b-12d3-a456-426614174000",
  "path": "/api/admin/students/123e4567-e89b-12d3-a456-426614174000"
}
```

## 🚦 Validaciones

- **Email único** para estudiantes
- **Nombre único** para cursos
- **Validación de formato de email**
- **Campos requeridos** con mensajes descriptivos
- **Longitud de campos** validada

## 🔄 Próximos Pasos

El sistema está preparado para futuras expansiones:

1. **Autenticación OAuth2** - Sistema de login y roles
2. **Auditoría completa** - Tracking detallado de cambios
3. **Notificaciones** - Emails de confirmación de inscripciones
4. **Reportes** - Estadísticas avanzadas y dashboards
5. **Tests unitarios** - Suite completa de pruebas

## 🏃‍♂️ Ejecución

```bash
# Compilar
mvn compile

# Ejecutar
mvn spring-boot:run

# O ejecutar el JAR
java -jar target/learning-spring-0.0.1-SNAPSHOT.jar
```

¡El sistema está listo para usar y expandir! 🎉
