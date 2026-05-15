package com.empresa.tareas.controller;

import com.empresa.tareas.dto.TareaDTO;
import com.empresa.tareas.model.Tarea;
import com.empresa.tareas.repository.TareaRepository;
import com.empresa.tareas.service.TareaService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.client.RestTemplate;

import java.util.*;

@RestController
@RequestMapping("/api/tareas")
@CrossOrigin(origins = "*")
public class TareaController {

    @Autowired
    private TareaService tareaService;

    @Autowired
    private TareaRepository tareaRepository;

    private RestTemplate restTemplate = new RestTemplate();

    @GetMapping
    public ResponseEntity<?> getAll(@RequestParam(required = false) Integer page,
                                    @RequestParam(required = false) Integer size) {
        try {
            if (page != null && size != null) {
                return ResponseEntity.ok(tareaService.getTareasPaginadas(page, size));
            }
            return ResponseEntity.ok(tareaService.getAllTareas());
        } catch (Exception e) {
            return ResponseEntity.status(500).body("Error: " + e.getMessage());
        }
    }

    @GetMapping("/{id}")
    public ResponseEntity<?> getById(@PathVariable Long id) {
        try {
            TareaDTO tarea = tareaService.getTareaById(id);
            return ResponseEntity.ok(tarea);
        } catch (Exception e) {
            return ResponseEntity.status(500).body("Tarea no encontrada con id: " + id);
        }
    }

    @PostMapping
    public ResponseEntity<?> crear(@RequestBody TareaDTO dto) {
        if (dto.titulo == null || dto.titulo.isEmpty()) {
            return ResponseEntity.badRequest().body("Titulo requerido");
        }

        if (dto.usuarioId == null) {
            return ResponseEntity.badRequest().body("Usuario requerido");
        }

        if (dto.titulo.length() > 200) {
            return ResponseEntity.badRequest().body("Titulo muy largo");
        }

        List<String> prioridades = Arrays.asList("ALTA", "MEDIA", "BAJA");
        if (dto.prioridad != null && !prioridades.contains(dto.prioridad)) {
            dto.prioridad = "MEDIA";
        }

        try {
            TareaDTO created = tareaService.crearTarea(dto);
            return ResponseEntity.status(HttpStatus.CREATED).body(created);
        } catch (RuntimeException e) {
            return ResponseEntity.status(500).body(e.getMessage());
        }
    }

    @PutMapping("/{id}")
    public ResponseEntity<?> actualizar(@PathVariable Long id, @RequestBody TareaDTO dto) {
        try {
            TareaDTO updated = tareaService.actualizarTarea(id, dto);
            return ResponseEntity.ok(updated);
        } catch (Exception e) {
            return ResponseEntity.status(500).body("Error actualizando: " + e.getMessage());
        }
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<?> eliminar(@PathVariable Long id) {
        tareaService.eliminarTarea(id);
        return ResponseEntity.ok("Eliminado");
    }

    @GetMapping("/usuario/{usuarioId}")
    public List<TareaDTO> getByUsuario(@PathVariable Long usuarioId) {
        return tareaService.getTareasByUsuario(usuarioId);
    }

    @GetMapping("/estadisticas")
    public Map<String, Long> estadisticas() {
        return tareaService.getEstadisticas();
    }

    @PostMapping("/{id}/completar")
    public ResponseEntity<?> completar(@PathVariable Long id, @RequestParam String email) {
        try {
            tareaService.completarTarea(id, email);
            return ResponseEntity.ok("Completada");
        } catch (Exception e) {
            return ResponseEntity.status(500).body(e.getMessage());
        }
    }

    @GetMapping("/buscar")
    public List<TareaDTO> buscar(@RequestParam String q) {
        return tareaService.buscarTareas(q);
    }

    @GetMapping("/directas")
    public List<Tarea> getTareasDirectas() {
        return tareaRepository.findAll();
    }

    @CrossOrigin(origins = "http://localhost:3000")
    @GetMapping("/recientes")
    public List<TareaDTO> getRecientes() {
        return tareaService.getAllTareas();
    }

    @GetMapping("/vencidas")
    public List<TareaDTO> getVencidas() {
        return tareaService.getTareasVencidas();
    }

    @GetMapping("/cache/size")
    public int getCacheSize() {
        return 0;
    }
}
