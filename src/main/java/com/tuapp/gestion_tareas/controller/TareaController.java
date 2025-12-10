package com.tuapp.gestion_tareas.controller;

import com.tuapp.gestion_tareas.dto.TareaDTO;
import com.tuapp.gestion_tareas.model.EstadoTarea;
import com.tuapp.gestion_tareas.service.TareaService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
@RequestMapping("/api/tareas")
public class TareaController {

    private final TareaService tareaService;

    /**
     * POST /api/tareas - Crear una nueva tarea
     * Body: {
     *   "titulo": "Hacer compras",
     *   "descripcion": "Comprar frutas y verduras",
     *   "estado": "PENDIENTE",
     *   "usuarioId": 1
     * }
     */
    @PostMapping
    public ResponseEntity<TareaDTO> crearTarea(@Valid @RequestBody TareaDTO tareaDTO) {
        TareaDTO nuevaTarea = tareaService.crearTarea(tareaDTO);
        return new ResponseEntity<>(nuevaTarea, HttpStatus.CREATED);
    }

    /**
     * GET /api/tareas - Obtener todas las tareas
     * Filtros opcionales:
     * - ?estado=PENDIENTE
     * - ?usuarioId=1
     * - ?titulo=compras
     */
    @GetMapping
    public ResponseEntity<List<TareaDTO>> obtenerTareas(
            @RequestParam(required = false) EstadoTarea estado,
            @RequestParam(required = false) Long usuarioId,
            @RequestParam(required = false) String titulo) {

        List<TareaDTO> tareas;

        // Aplicar filtros según parámetros
        if (usuarioId != null && estado != null) {
            tareas = tareaService.obtenerTareasPorUsuarioYEstado(usuarioId, estado);
        } else if (usuarioId != null) {
            tareas = tareaService.obtenerTareasPorUsuario(usuarioId);
        } else if (estado != null) {
            tareas = tareaService.obtenerTareasPorEstado(estado);
        } else if (titulo != null && !titulo.trim().isEmpty()) {
            tareas = tareaService.buscarTareasPorTitulo(titulo);
        } else {
            tareas = tareaService.obtenerTodasLasTareas();
        }

        return ResponseEntity.ok(tareas);
    }

    /**
     * GET /api/tareas/{id} - Obtener una tarea por ID
     */
    @GetMapping("/{id}")
    public ResponseEntity<TareaDTO> obtenerTareaPorId(@PathVariable Long id) {
        TareaDTO tarea = tareaService.obtenerTareaPorId(id);
        return ResponseEntity.ok(tarea);
    }

    /**
     * GET /api/tareas/usuario/{usuarioId} - Obtener tareas de un usuario
     */
    @GetMapping("/usuario/{usuarioId}")
    public ResponseEntity<List<TareaDTO>> obtenerTareasPorUsuario(
            @PathVariable Long usuarioId) {
        List<TareaDTO> tareas = tareaService.obtenerTareasPorUsuario(usuarioId);
        return ResponseEntity.ok(tareas);
    }

    /**
     * GET /api/tareas/usuario/{usuarioId}/estadisticas
     * Responde con el conteo de tareas por estado
     */
    @GetMapping("/usuario/{usuarioId}/estadisticas")
    public ResponseEntity<Map<String, Long>> obtenerEstadisticas(
            @PathVariable Long usuarioId) {

        long pendientes = tareaService.contarTareasPorEstado(usuarioId, EstadoTarea.PENDIENTE);
        long enProgreso = tareaService.contarTareasPorEstado(usuarioId, EstadoTarea.EN_PROGRESO);
        long completadas = tareaService.contarTareasPorEstado(usuarioId, EstadoTarea.COMPLETADA);

        Map<String, Long> estadisticas = Map.of(
                "pendientes", pendientes,
                "enProgreso", enProgreso,
                "completadas", completadas,
                "total", pendientes + enProgreso + completadas
        );

        return ResponseEntity.ok(estadisticas);
    }

    /**
     * PUT /api/tareas/{id} - Actualizar una tarea completa
     */
    @PutMapping("/{id}")
    public ResponseEntity<TareaDTO> actualizarTarea(
            @PathVariable Long id,
            @Valid @RequestBody TareaDTO tareaDTO) {
        TareaDTO tareaActualizada = tareaService.actualizarTarea(id, tareaDTO);
        return ResponseEntity.ok(tareaActualizada);
    }

    /**
     * PATCH /api/tareas/{id}/estado - Cambiar solo el estado de una tarea
     * Body: { "estado": "COMPLETADA" }
     */
    @PatchMapping("/{id}/estado")
    public ResponseEntity<TareaDTO> cambiarEstadoTarea(
            @PathVariable Long id,
            @RequestBody Map<String, String> body) {

        String estadoStr = body.get("estado");
        EstadoTarea nuevoEstado = EstadoTarea.valueOf(estadoStr);

        TareaDTO tareaActualizada = tareaService.cambiarEstadoTarea(id, nuevoEstado);
        return ResponseEntity.ok(tareaActualizada);
    }

    /**
     * DELETE /api/tareas/{id} - Eliminar una tarea
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminarTarea(@PathVariable Long id) {
        tareaService.eliminarTarea(id);
        return ResponseEntity.noContent().build();
    }



}
