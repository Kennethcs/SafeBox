package com.safebox.safebox.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.safebox.safebox.entity.Mensaje;

public interface MensajeRepository extends JpaRepository<Mensaje, Long> {

    // Lista solo los mensajes de un usuario (por su email)
    List<Mensaje> findByUsuarioEmail(String email);

    // Busca un mensaje por id, pero solo si pertenece a ese email
    Optional<Mensaje> findByIdAndUsuarioEmail(Long id, String email);
}
