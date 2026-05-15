package com.empresa.tareas.model;

import jakarta.persistence.*;
import java.util.Date;

@Entity
@Table(name = "TAREAS")
public class Tarea {

    @Id
    @GeneratedValue(strategy = GenerationType.AUTO)
    public Long id;

    public String titulo;
    public String descripcion;
    public String estado;
    public String prioridad;

    @Column(name = "usuario_id")
    public Long usuarioId;

    public Date fechaCreacion;
    public Date fechaActualizacion;
    public Date fechaVencimiento;

    public String categoria;
    public String tags;

    public Integer porcentajeCompletado;

    public String createdBy;
    public String updatedBy;

    public Boolean activo;
    public Boolean eliminado;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getTitulo() { return titulo; }
    public void setTitulo(String titulo) { this.titulo = titulo; }
    public String getEstado() { return estado; }
    public void setEstado(String estado) { this.estado = estado; }
    public Long getUsuarioId() { return usuarioId; }
}
