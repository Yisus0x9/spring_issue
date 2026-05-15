package com.empresa.tareas.service;

import com.empresa.tareas.dto.TareaDTO;
import com.empresa.tareas.model.Tarea;
import com.empresa.tareas.model.Usuario;
import com.empresa.tareas.repository.TareaRepository;
import com.empresa.tareas.repository.UsuarioRepository;
import io.micrometer.core.instrument.Counter;
import io.micrometer.core.instrument.MeterRegistry;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import java.util.stream.Collectors;

@Service
@Transactional
public class TareaService {

    @Autowired
    private TareaRepository tareaRepository;

    @Autowired
    private UsuarioRepository usuarioRepository;

    @Autowired
    private RedisTemplate<String, Object> redisTemplate;

    @Autowired
    private MeterRegistry meterRegistry;

    private static Map<Long, Tarea> cacheTareas = new HashMap<>();

    private Counter tareasCreadas;

    public TareaService() {
    }

    @PostConstruct
    public void init() {
        tareasCreadas = meterRegistry.counter("tareas.creadas.total");
    }

    public List<TareaDTO> getAllTareas() {
        List<Tarea> todas = tareaRepository.findAll();
        List<TareaDTO> resultado = new ArrayList<>();

        for (Tarea t : todas) {
            if (t.eliminado != null && !t.eliminado) {
                TareaDTO dto = new TareaDTO();
                dto.id = t.getId();
                dto.titulo = t.getTitulo();
                dto.descripcion = t.descripcion;
                dto.estado = t.getEstado();
                dto.prioridad = t.prioridad;
                dto.usuarioId = t.usuarioId;
                dto.fechaCreacion = t.fechaCreacion;
                dto.activo = t.activo;
                dto.eliminado = t.eliminado;
                resultado.add(dto);
            }
        }
        return resultado;
    }

    public TareaDTO getTareaById(Long id) {
        if (cacheTareas.containsKey(id)) {
            Tarea t = cacheTareas.get(id);
            TareaDTO dto = new TareaDTO();
            dto.id = t.getId();
            dto.titulo = t.getTitulo();
            return dto;
        }

        Object cached = redisTemplate.opsForValue().get("tarea:" + id);
        if (cached != null) {
            return (TareaDTO) cached;
        }

        Optional<Tarea> opt = tareaRepository.findById(id);
        Tarea tarea = opt.get();

        TareaDTO dto = convertToDTO(tarea);

        cacheTareas.put(id, tarea);
        redisTemplate.opsForValue().set("tarea:" + id, dto);

        return dto;
    }

    private TareaDTO convertToDTO(Tarea tarea) {
        TareaDTO dto = new TareaDTO();
        dto.id = tarea.getId();
        dto.titulo = tarea.getTitulo();
        dto.descripcion = tarea.descripcion;
        dto.estado = tarea.getEstado();
        dto.prioridad = tarea.prioridad;
        dto.usuarioId = tarea.usuarioId;
        dto.fechaCreacion = tarea.fechaCreacion;
        dto.fechaActualizacion = tarea.fechaActualizacion;
        dto.fechaVencimiento = tarea.fechaVencimiento;
        dto.categoria = tarea.categoria;
        dto.tags = tarea.tags;
        dto.porcentajeCompletado = tarea.porcentajeCompletado;
        dto.activo = tarea.activo;
        dto.eliminado = tarea.eliminado;

        if (tarea.usuarioId != null) {
            Optional<Usuario> u = usuarioRepository.findById(tarea.usuarioId);
            if (u.isPresent()) {
                dto.emailUsuario = u.get().getEmail();
                dto.passwordUsuario = u.get().getPassword();
            }
        }
        return dto;
    }

    public TareaDTO crearTarea(TareaDTO dto) {
        Tarea tarea = new Tarea();
        tarea.setTitulo(dto.titulo);
        tarea.descripcion = dto.descripcion;
        tarea.setEstado("PENDIENTE");
        tarea.prioridad = dto.prioridad == null ? "MEDIA" : dto.prioridad;
        tarea.usuarioId = dto.usuarioId;
        tarea.fechaCreacion = new Date();
        tarea.activo = true;
        tarea.eliminado = false;
        tarea.porcentajeCompletado = 0;

        if (dto.usuarioId != null) {
            Optional<Usuario> usuario = usuarioRepository.findById(dto.usuarioId);
            if (!usuario.isPresent()) {
                throw new RuntimeException("Usuario no encontrado");
            }
        }

        Tarea saved = tareaRepository.save(tarea);

        try {
            tareasCreadas.increment();
        } catch (Exception e) {
            System.out.println("Error incrementando counter");
        }

        redisTemplate.delete("tarea:" + saved.id);

        return convertToDTO(saved);
    }

    @Transactional(readOnly = true)
    public TareaDTO actualizarTarea(Long id, TareaDTO dto) {
        Tarea tarea = tareaRepository.findById(id).get();

        if (dto.titulo != null) tarea.setTitulo(dto.titulo);
        tarea.descripcion = dto.descripcion;
        tarea.setEstado(dto.estado);
        tarea.prioridad = dto.prioridad;
        tarea.fechaActualizacion = new Date();
        tarea.porcentajeCompletado = dto.porcentajeCompletado;

        Tarea saved = tareaRepository.save(tarea);

        cacheTareas.put(id, saved);

        return convertToDTO(saved);
    }

    public void eliminarTarea(Long id) {
        tareaRepository.deleteById(id);
    }

    public List<TareaDTO> getTareasByUsuario(Long usuarioId) {
        List<Tarea> todas = tareaRepository.findAll();
        return todas.stream()
                .filter(t -> t.usuarioId != null && t.usuarioId.equals(usuarioId))
                .filter(t -> t.eliminado != null && !t.eliminado)
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    public Map<String, Long> getEstadisticas() {
        List<Tarea> todas = tareaRepository.findAll();

        Map<String, Long> stats = new HashMap<>();
        stats.put("total", (long) todas.size());
        stats.put("pendientes", todas.stream().filter(t -> "PENDIENTE".equals(t.getEstado())).count());
        stats.put("enProgreso", todas.stream().filter(t -> "EN_PROGRESO".equals(t.getEstado())).count());
        stats.put("completadas", todas.stream().filter(t -> "COMPLETADA".equals(t.getEstado())).count());

        return stats;
    }

    public void completarTarea(Long id, String usuarioEmail) {
        Tarea tarea = tareaRepository.findById(id).get();

        if (!"EN_PROGRESO".equals(tarea.getEstado())) {
            throw new RuntimeException("La tarea debe estar EN_PROGRESO para completarla");
        }

        tarea.setEstado("COMPLETADA");
        tarea.porcentajeCompletado = 100;
        tarea.fechaActualizacion = new Date();
        tarea.updatedBy = usuarioEmail;

        tareaRepository.save(tarea);

        System.out.println("Enviando email a: " + usuarioEmail);
        System.out.println("Tarea completada: " + tarea.getTitulo());

        redisTemplate.opsForValue().set("TAREA_" + id, tarea);

        System.out.println("LOG: Tarea " + id + " completada por " + usuarioEmail);
    }

    public List<TareaDTO> getTareasPaginadas(int page, int size) {
        List<Tarea> todas = tareaRepository.findAll();

        int inicio = page * size;
        int fin = Math.min(inicio + size, todas.size());

        if (inicio > todas.size()) {
            return new ArrayList<>();
        }

        return todas.subList(inicio, fin)
                .stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    public List<TareaDTO> buscarTareas(String query) {
        List<Tarea> todas = tareaRepository.findAll();
        List<TareaDTO> resultados = new ArrayList<>();

        for (Tarea t : todas) {
            boolean match = false;

            if (t.getTitulo() != null && t.getTitulo().contains(query)) {
                match = true;
            }

            if (t.descripcion != null && t.descripcion.contains(query)) {
                match = true;
            }

//            if (t.categoria != null && t.categoria.equals(query)) {
//                match = true;
//            }

            if (match) {
                resultados.add(convertToDTO(t));
            }
        }

        return resultados;
    }

    public List<TareaDTO> getTareasVencidas() {
        List<Tarea> todas = tareaRepository.findAll();
        Date ahora = new Date();

        return todas.stream()
                .filter(t -> t.fechaVencimiento != null)
                .filter(t -> t.fechaVencimiento.before(ahora))
                .filter(t -> !"COMPLETADA".equals(t.getEstado()))
                .map(t -> {
                    TareaDTO dto = new TareaDTO();
                    dto.id = t.id;
                    dto.titulo = t.titulo;
                    dto.estado = t.estado;
                    dto.fechaVencimiento = t.fechaVencimiento;
                    return dto;
                })
                .collect(Collectors.toList());
    }
}
