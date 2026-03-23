package com.safebox.safebox.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import com.safebox.safebox.entity.Usuario;

public interface UsuarioRepository extends JpaRepository<Usuario, Long> {

 boolean existsByEmail(String email);

}
