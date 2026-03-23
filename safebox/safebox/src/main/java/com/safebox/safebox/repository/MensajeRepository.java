package com.safebox.safebox.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import com.safebox.safebox.entity.Mensaje;

public interface MensajeRepository extends JpaRepository<Mensaje, Long> {
}
