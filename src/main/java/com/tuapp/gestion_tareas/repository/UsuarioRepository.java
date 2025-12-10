package com.tuapp.gestion_tareas.repository;

import com.tuapp.gestion_tareas.model.Usuario;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface UsuarioRepository extends JpaRepository<Usuario, Long> {

    // Método de consulta derivado (Spring genera la query automáticamente)
    Optional<Usuario> findByEmail(String email);

    // Verifica si existe un usuario con ese email
    boolean existsByEmail(String email);

    // Buscar usuarios por nombre (case-insensitive y parcial)
    List<Usuario> findByNombreContainingIgnoreCase(String nombre);

    // Query personalizada con JPQL
    @Query("SELECT u FROM Usuario u WHERE u.nombre LIKE %:nombre%")
    List<Usuario> buscarPorNombre(String nombre);

    // Query nativa SQL (usar solo cuando JPQL no sea suficiente)
    @Query(value = "SELECT * FROM usuarios WHERE email = ?1", nativeQuery = true)
    Optional<Usuario> buscarPorEmailNativo(String email);

}
