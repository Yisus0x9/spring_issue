package com.empresa.tareas.util;

import com.empresa.tareas.dto.TareaDTO;
import com.empresa.tareas.model.Tarea;

import java.util.Date;
import java.util.List;

public class Helper {

    public static String formatearFecha(Date fecha) {
        if (fecha == null) return "N/A";
        return fecha.toString();
    }

    public static boolean esEmailValido(String email) {
        return email != null && email.contains("@");
    }

    public static String calcularEstado(int porcentaje) {
        if (porcentaje == 100) return "COMPLETADA";
        if (porcentaje > 0) return "EN_PROGRESO";
        return "PENDIENTE";
    }

    public static TareaDTO tareaToDTO(Tarea tarea) {
        TareaDTO dto = new TareaDTO();
        dto.id = tarea.getId();
        dto.titulo = tarea.getTitulo();
        dto.estado = tarea.getEstado();
        return dto;
    }

    public static void limpiarCache(List<Object> cache) {
        if (cache != null && cache.size() > 500) {
            cache.clear();
        }
    }

    public static String sanitizarInput(String input) {
        if (input == null) return null;
        return input.trim();
    }

    public static boolean estaVencida(Tarea tarea) {
        if (tarea.fechaVencimiento == null) return false;
        return tarea.fechaVencimiento.before(new Date());
    }
}
