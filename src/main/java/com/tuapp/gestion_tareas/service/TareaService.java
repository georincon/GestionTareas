package com.tuapp.gestion_tareas.service;

import com.tuapp.gestion_tareas.dto.TareaDTO;
import com.tuapp.gestion_tareas.exception.ResourceNotFoundException;
import com.tuapp.gestion_tareas.model.EstadoTarea;
import com.tuapp.gestion_tareas.model.Tarea;
import com.tuapp.gestion_tareas.model.Usuario;
import com.tuapp.gestion_tareas.repository.TareaRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.stream.Collectors;

@Service
@Transactional
@RequiredArgsConstructor
public class TareaService {

    private final TareaRepository tareaRepository;
    private final UsuarioService usuarioService;
    private static final DateTimeFormatter FORMATTER = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

    // Crear una nueva tarea
    public TareaDTO crearTarea(TareaDTO tareaDTO) {
        // Obtener el usuario
        Usuario usuario = usuarioService.obtenerEntidadPorId(tareaDTO.getUsuarioId());

        // Crear la tarea
        Tarea tarea = new Tarea();
        tarea.setTitulo(tareaDTO.getTitulo());
        tarea.setDescripcion(tareaDTO.getDescripcion());
        tarea.setEstado(tareaDTO.getEstado() != null ? tareaDTO.getEstado() : EstadoTarea.PENDIENTE);
        tarea.setUsuario(usuario);

        // Guardar
        Tarea tareaGuardada = tareaRepository.save(tarea);

        return convertirADTO(tareaGuardada);
    }

    // Obtener todas las tareas
    @Transactional(readOnly = true)
    public List<TareaDTO> obtenerTodasLasTareas() {
        return tareaRepository.findAll()
                .stream()
                .map(this::convertirADTO)
                .collect(Collectors.toList());
    }

    // Obtener una tarea por ID
    @Transactional(readOnly = true)
    public TareaDTO obtenerTareaPorId(Long id) {
        Tarea tarea = tareaRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Tarea", "id", id));

        return convertirADTO(tarea);
    }

    // Obtener tareas por estado
    @Transactional(readOnly = true)
    public List<TareaDTO> obtenerTareasPorEstado(EstadoTarea estado) {
        return tareaRepository.findByEstado(estado)
                .stream()
                .map(this::convertirADTO)
                .collect(Collectors.toList());
    }

    // Obtener tareas de un usuario
    @Transactional(readOnly = true)
    public List<TareaDTO> obtenerTareasPorUsuario(Long usuarioId) {
        // Verificar que el usuario existe
        usuarioService.obtenerEntidadPorId(usuarioId);

        return tareaRepository.findTareasDeUsuarioOrdenadas(usuarioId)
                .stream()
                .map(this::convertirADTO)
                .collect(Collectors.toList());
    }

    // Obtener tareas de un usuario por estado
    @Transactional(readOnly = true)
    public List<TareaDTO> obtenerTareasPorUsuarioYEstado(Long usuarioId, EstadoTarea estado) {
        // Verificar que el usuario existe
        usuarioService.obtenerEntidadPorId(usuarioId);

        return tareaRepository.findByUsuarioIdAndEstado(usuarioId, estado)
                .stream()
                .map(this::convertirADTO)
                .collect(Collectors.toList());
    }

    // Buscar tareas por título
    @Transactional(readOnly = true)
    public List<TareaDTO> buscarTareasPorTitulo(String titulo) {
        return tareaRepository.findByTituloContainingIgnoreCase(titulo)
                .stream()
                .map(this::convertirADTO)
                .collect(Collectors.toList());
    }

    // Actualizar una tarea
    public TareaDTO actualizarTarea(Long id, TareaDTO tareaDTO) {
        // Verificar que la tarea existe
        Tarea tarea = tareaRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Tarea", "id", id));

        // Actualizar campos
        tarea.setTitulo(tareaDTO.getTitulo());
        tarea.setDescripcion(tareaDTO.getDescripcion());

        if (tareaDTO.getEstado() != null) {
            tarea.setEstado(tareaDTO.getEstado());
        }

        // Si cambia el usuario, validar y actualizar
        if (tareaDTO.getUsuarioId() != null &&
                !tarea.getUsuario().getId().equals(tareaDTO.getUsuarioId())) {
            Usuario nuevoUsuario = usuarioService.obtenerEntidadPorId(tareaDTO.getUsuarioId());
            tarea.setUsuario(nuevoUsuario);
        }

        // Guardar
        Tarea tareaActualizada = tareaRepository.save(tarea);
        return convertirADTO(tareaActualizada);
    }

    // Cambiar estado de una tarea
    public TareaDTO cambiarEstadoTarea(Long id, EstadoTarea nuevoEstado) {
        Tarea tarea = tareaRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Tarea", "id", id));

        tarea.setEstado(nuevoEstado);

        Tarea tareaActualizada = tareaRepository.save(tarea);
        return convertirADTO(tareaActualizada);
    }

    // Eliminar una tarea
    public void eliminarTarea(Long id) {
        // Verificar que la tarea existe
        if (!tareaRepository.existsById(id)) {
            throw new ResourceNotFoundException("Tarea", "id", id);
        }

        tareaRepository.deleteById(id);
    }

    // Contar tareas por estado de un usuario
    @Transactional(readOnly = true)
    public long contarTareasPorEstado(Long usuarioId, EstadoTarea estado) {
        // Verificar que el usuario existe
        usuarioService.obtenerEntidadPorId(usuarioId);

        return tareaRepository.contarTareasPorEstado(usuarioId, estado);
    }

    // Método auxiliar: Convertir entidad a DTO
    private TareaDTO convertirADTO(Tarea tarea) {
        TareaDTO dto = new TareaDTO();
        dto.setId(tarea.getId());
        dto.setTitulo(tarea.getTitulo());
        dto.setDescripcion(tarea.getDescripcion());
        dto.setEstado(tarea.getEstado());

        if (tarea.getUsuario() != null) {
            dto.setUsuarioId(tarea.getUsuario().getId());
            dto.setNombreUsuario(tarea.getUsuario().getNombre());
        }

        if (tarea.getFechaCreacion() != null) {
            dto.setFechaCreacion(tarea.getFechaCreacion().format(FORMATTER));
        }

        if (tarea.getFechaActualizacion() != null) {
            dto.setFechaActualizacion(tarea.getFechaActualizacion().format(FORMATTER));
        }

        return dto;
    }


}
