package com.empresa.tareas.repository;

import com.empresa.tareas.model.Usuario;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface UsuarioRepository extends JpaRepository<Usuario, Long> {

    Optional<Usuario> findByEmail(String email);

    @Query(value = "SELECT * FROM usuarios WHERE email = ?1 AND password = ?2", nativeQuery = true)
    Optional<Usuario> findByEmailAndPassword(String email, String password);

    List<Usuario> findByActivo(Boolean activo);

    @Query("SELECT u FROM Usuario u WHERE u.rol = :rol")
    List<Usuario> findByRol(String rol);
}
