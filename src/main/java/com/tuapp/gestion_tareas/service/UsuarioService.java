package com.tuapp.gestion_tareas.service;

import com.tuapp.gestion_tareas.dto.UsuarioDTO;
import com.tuapp.gestion_tareas.exception.DuplicateResourceException;
import com.tuapp.gestion_tareas.exception.ResourceNotFoundException;
import com.tuapp.gestion_tareas.model.Usuario;
import com.tuapp.gestion_tareas.repository.UsuarioRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.stream.Collectors;

@Service
@Transactional
@RequiredArgsConstructor
public class UsuarioService {

    private final UsuarioRepository usuarioRepository;

    private static final DateTimeFormatter FORMATTER = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

    // Crear un nuevo usuario
    public UsuarioDTO crearUsuario(UsuarioDTO usuarioDTO) {
        // Validar que el email no exista
        if (usuarioRepository.existsByEmail(usuarioDTO.getEmail())) {
            throw new DuplicateResourceException("Usuario", "email", usuarioDTO.getEmail());
        }

        // Convertir DTO a entidad
        Usuario usuario = new Usuario();
        usuario.setNombre(usuarioDTO.getNombre());
        usuario.setEmail(usuarioDTO.getEmail());

        // Guardar en la base de datos
        Usuario usuarioGuardado = usuarioRepository.save(usuario);

        // Convertir entidad a DTO y retornar
        return convertirADTO(usuarioGuardado);
    }

    // Obtener todos los usuarios
    @Transactional(readOnly = true)
    public List<UsuarioDTO> obtenerTodosLosUsuarios() {
        return usuarioRepository.findAll()
                .stream()
                .map(this::convertirADTO)
                .collect(Collectors.toList());
    }

    // Obtener un usuario por ID
    @Transactional(readOnly = true)
    public UsuarioDTO obtenerUsuarioPorId(Long id) {
        Usuario usuario = usuarioRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Usuario", "id", id));

        return convertirADTO(usuario);
    }

    // Obtener un usuario por email
    @Transactional(readOnly = true)
    public UsuarioDTO obtenerUsuarioPorEmail(String email) {
        Usuario usuario = usuarioRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("Usuario", "email", email));

        return convertirADTO(usuario);
    }

    // Buscar usuarios por nombre
    @Transactional(readOnly = true)
    public List<UsuarioDTO> buscarUsuariosPorNombre(String nombre) {
        return usuarioRepository.findByNombreContainingIgnoreCase(nombre)
                .stream()
                .map(this::convertirADTO)
                .collect(Collectors.toList());
    }

    // Actualizar un usuario
    public UsuarioDTO actualizarUsuario(Long id, UsuarioDTO usuarioDTO) {
        // Verificar que el usuario existe
        Usuario usuario = usuarioRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Usuario", "id", id));

        // Si está cambiando el email, verificar que no exista
        if (!usuario.getEmail().equals(usuarioDTO.getEmail())) {
            if (usuarioRepository.existsByEmail(usuarioDTO.getEmail())) {
                throw new DuplicateResourceException("Usuario", "email", usuarioDTO.getEmail());
            }
        }

        // Actualizar campos
        usuario.setNombre(usuarioDTO.getNombre());
        usuario.setEmail(usuarioDTO.getEmail());

        // Guardar y retornar
        Usuario usuarioActualizado = usuarioRepository.save(usuario);
        return convertirADTO(usuarioActualizado);
    }

    // Eliminar un usuario
    public void eliminarUsuario(Long id) {
        // Verificar que el usuario existe
        if (!usuarioRepository.existsById(id)) {
            throw new ResourceNotFoundException("Usuario", "id", id);
        }

        usuarioRepository.deleteById(id);
    }

    // Método auxiliar: Convertir entidad a DTO
    private UsuarioDTO convertirADTO(Usuario usuario) {
        UsuarioDTO dto = new UsuarioDTO();
        dto.setId(usuario.getId());
        dto.setNombre(usuario.getNombre());
        dto.setEmail(usuario.getEmail());

        if (usuario.getFechaRegistro() != null) {
            dto.setFechaRegistro(usuario.getFechaRegistro().format(FORMATTER));
        }

        return dto;
    }

    // Método auxiliar: Obtener entidad por ID (para uso interno)
    @Transactional(readOnly = true)
    public Usuario obtenerEntidadPorId(Long id) {
        return usuarioRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Usuario", "id", id));
    }

}
