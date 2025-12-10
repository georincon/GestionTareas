package com.tuapp.gestion_tareas.repository;

import com.tuapp.gestion_tareas.model.EstadoTarea;
import com.tuapp.gestion_tareas.model.Tarea;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface TareaRepository extends JpaRepository<Tarea, Long> {

    // Encontrar tareas por estado
    List<Tarea> findByEstado(EstadoTarea estado);

    // Encontrar todas las tareas de un usuario
    List<Tarea> findByUsuarioId(Long usuarioId);

    // Encontrar tareas de un usuario con un estado específico
    List<Tarea> findByUsuarioIdAndEstado(Long usuarioId, EstadoTarea estado);

    // Buscar tareas por título (parcial e insensible a mayúsculas)
    List<Tarea> findByTituloContainingIgnoreCase(String titulo);

    // Query personalizada: tareas ordenadas por fecha de creación
    @Query("SELECT t FROM Tarea t WHERE t.usuario.id = :usuarioId ORDER BY t.fechaCreacion DESC")
    List<Tarea> findTareasDeUsuarioOrdenadas(@Param("usuarioId") Long usuarioId);

    // Contar tareas por estado de un usuario
    @Query("SELECT COUNT(t) FROM Tarea t WHERE t.usuario.id = :usuarioId AND t.estado = :estado")
    long contarTareasPorEstado(@Param("usuarioId") Long usuarioId, @Param("estado") EstadoTarea estado);

    // Encontrar tareas pendientes o en progreso
    @Query("SELECT t FROM Tarea t WHERE t.estado IN ('PENDIENTE', 'EN_PROGRESO')")
    List<Tarea> findTareasActivas();

}
