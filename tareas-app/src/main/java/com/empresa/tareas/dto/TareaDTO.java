package com.empresa.tareas.dto;

import java.util.Date;

public class TareaDTO {

    public Long id;
    public String titulo;
    public String descripcion;
    public String estado;
    public String prioridad;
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

    public String passwordUsuario;
    public String emailUsuario;
}
