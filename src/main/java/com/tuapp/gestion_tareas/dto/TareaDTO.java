package com.tuapp.gestion_tareas.dto;

import com.tuapp.gestion_tareas.model.EstadoTarea;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class TareaDTO {

    private Long id;

    @NotBlank(message = "El título es obligatorio")
    @Size(min = 3, max = 200, message = "El título debe tener entre 3 y 200 caracteres")
    private String titulo;

    @Size(max = 1000, message = "La descripción no puede exceder 1000 caracteres")
    private String descripcion;

    @NotNull(message = "El estado es obligatorio")
    private EstadoTarea estado;

    @NotNull(message = "El usuario es obligatorio")
    private Long usuarioId;

    private String nombreUsuario; // Para lectura
    private String fechaCreacion;
    private String fechaActualizacion;

    // Constructores
    public TareaDTO() {
    }

    public TareaDTO(Long id, String titulo, String descripcion, EstadoTarea estado, Long usuarioId) {
        this.id = id;
        this.titulo = titulo;
        this.descripcion = descripcion;
        this.estado = estado;
        this.usuarioId = usuarioId;
    }

}
