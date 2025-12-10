package com.tuapp.gestion_tareas.model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Data
@AllArgsConstructor
@Entity
@Table(name = "usuarios")
public class Usuario {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 100)
    private String nombre;

    @Column(nullable = false, unique = true, length = 100)
    private String email;

    @Column(name = "fecha_registro")
    private LocalDateTime fechaRegistro;

    // Relacion de uno a muchos
    @OneToMany(mappedBy = "usuario", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<Tarea> tareas = new ArrayList<>();

    // Constructor vacio (requerido JPA)
    public Usuario() {
        this.fechaRegistro = LocalDateTime.now();
    }

    // Constructor con Parametros
    public Usuario(String nombre, String email) {
        this();
        this.nombre = nombre;
        this.email = email;
    }

    // Metodos auxiliares para manejar la relacion bidireccional
    public void agregarTarea(Tarea tarea) {
        tareas.add(tarea);
        tarea.setUsuario(this);
    }

    public void removerTarea(Tarea tarea) {
        tareas.remove(tarea);
        tarea.setUsuario(null);
    }
}
