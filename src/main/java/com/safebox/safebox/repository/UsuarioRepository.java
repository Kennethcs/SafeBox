package com.safebox.safebox.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import com.safebox.safebox.entity.Usuario;

public interface UsuarioRepository extends JpaRepository<Usuario, Long> {

    boolean existsByEmail(String email);

    boolean existsByEmailAndIdNot(String email, Long id);

    Optional<Usuario> findByEmail(String email); 
}
