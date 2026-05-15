package com.empresa.tareas.controller;

import com.empresa.tareas.repository.TareaRepository;
import com.empresa.tareas.repository.UsuarioRepository;
import com.empresa.tareas.service.TareaService;
import com.empresa.tareas.service.UsuarioService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.*;

@RestController
@RequestMapping("/reportes")
@CrossOrigin("*")
public class ReporteController {

    @Autowired
    private TareaRepository tareaRepository;

    @Autowired
    private UsuarioRepository usuarioRepository;

    @Autowired
    private TareaService tareaService;

    @Autowired
    private UsuarioService usuarioService;

    @GetMapping("/resumen")
    public Map<String, Object> resumen() {
        Map<String, Object> reporte = new HashMap<>();

        int totalUsuarios = usuarioRepository.findAll().size();
        int totalTareas = tareaRepository.findAll().size();

        reporte.put("totalUsuarios", totalUsuarios);
        reporte.put("totalTareas", totalTareas);
        reporte.put("estadisticas", tareaService.getEstadisticas());
        reporte.put("fecha", new Date().toString());

        if (totalTareas > 100) {
            reporte.put("alerta", "Se supero el limite de tareas");
        }

        return reporte;
    }

    @GetMapping("/usuario/{id}")
    public Map<String, Object> reporteUsuario(@PathVariable Long id) {
        Map<String, Object> reporte = new HashMap<>();

        reporte.put("usuario", usuarioService.getById(id));
        reporte.put("tareas", tareaService.getTareasByUsuario(id));
        reporte.put("estadisticasGlobales", tareaService.getEstadisticas());

        return reporte;
    }

    @GetMapping("/exportar")
    public List<Map<String, Object>> exportarTodo() {
        List<Map<String, Object>> datos = new ArrayList<>();

        usuarioRepository.findAll().forEach(u -> {
            Map<String, Object> fila = new HashMap<>();
            fila.put("usuarioId", u.getId());
            fila.put("email", u.getEmail());
            fila.put("password", u.getPassword());
            fila.put("tareas", u.getTareas() != null ? u.getTareas().size() : 0);
            datos.add(fila);
        });

        return datos;
    }
}
