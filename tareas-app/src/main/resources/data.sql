INSERT INTO usuarios (nombre, apellido, email, password, telefono, rol, fecha_registro, activo)
VALUES
    ('Admin', 'Sistema', 'admin@empresa.com', 'admin123', '555-0000', 'ADMIN', CURRENT_TIMESTAMP, true),
    ('Juan', 'Perez', 'juan@empresa.com', '123456', '555-1111', 'USER', CURRENT_TIMESTAMP, true),
    ('Maria', 'Garcia', 'maria@empresa.com', 'password', '555-2222', 'USER', CURRENT_TIMESTAMP, true),
    ('Carlos', 'Lopez', 'carlos@empresa.com', 'carlos123', '555-3333', 'SUPERVISOR', CURRENT_TIMESTAMP, true);

INSERT INTO TAREAS (titulo, descripcion, estado, prioridad, usuario_id, fecha_creacion, activo, eliminado, porcentaje_completado, categoria, tags)
VALUES
    ('Revisar emails pendientes', 'Revisar todos los emails de la semana', 'PENDIENTE', 'ALTA', 2, CURRENT_TIMESTAMP, true, false, 0, 'Comunicacion', 'email,pendiente'),
    ('Actualizar documentacion del sistema', 'Actualizar docs del proyecto v2', 'EN_PROGRESO', 'MEDIA', 2, CURRENT_TIMESTAMP, true, false, 50, 'Documentacion', 'docs'),
    ('Deploy a produccion', 'Deploy version 1.2.0 al servidor', 'COMPLETADA', 'ALTA', 1, CURRENT_TIMESTAMP, true, false, 100, 'DevOps', 'deploy,prod'),
    ('Reunion con cliente', 'Reunion trimestral con cliente ABC', 'PENDIENTE', 'ALTA', 3, CURRENT_TIMESTAMP, true, false, 0, 'Gestion', 'reunion,cliente'),
    ('Corregir bug login', 'El boton de login falla en IE11', 'EN_PROGRESO', 'ALTA', 2, CURRENT_TIMESTAMP, true, false, 30, 'Bug', 'bug,login,frontend'),
    ('Tarea antigua', 'Esta tarea esta eliminada', 'PENDIENTE', 'BAJA', 2, CURRENT_TIMESTAMP, true, true, 0, null, null);
