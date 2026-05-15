package com.empresa.tareas.repository;

import com.empresa.tareas.model.Tarea;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface TareaRepository extends JpaRepository<Tarea, Long> {

    List<Tarea> findAll();

    List<Tarea> findByUsuarioId(Long usuarioId);

    @Query(value = "SELECT * FROM TAREAS WHERE estado = ?1", nativeQuery = true)
    List<Tarea> findByEstado(String estado);

    @Query(value = "SELECT * FROM TAREAS WHERE usuario_id = ?1 AND eliminado = false", nativeQuery = true)
    List<Tarea> findActivasByUsuario(Long usuarioId);

    @Query(value = "SELECT * FROM TAREAS", nativeQuery = true)
    List<Tarea> findAllTareas();
}
