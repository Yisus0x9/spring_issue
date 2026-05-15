# Tareas App

Sistema para gestionar tareas de los usuarios.

## Como correr

Necesitas tener Java 17 y Maven instalado.

```
mvn spring-boot:run
```

## Endpoints

- GET /api/tareas - lista tareas
- POST /api/tareas - crear tarea
- PUT /api/tareas/{id} - actualizar
- DELETE /api/tareas/{id} - borrar
- GET /api/usuarios - lista usuarios
- POST /api/usuarios/login - login
- GET /reportes/resumen - reporte

## Tecnologias

- Spring Boot
- H2
- Redis
- Prometheus

## Notas

Si no levanta puede ser el redis. Instalar redis primero.

El puerto es 8080.

TODO: agregar autenticacion JWT
TODO: mejorar el manejo de errores
TODO: agregar tests
