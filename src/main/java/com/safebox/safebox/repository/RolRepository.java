package com.safebox.safebox.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.safebox.safebox.entity.Rol;

public interface RolRepository extends JpaRepository<Rol, Long> {

    Optional<Rol> findByNombre(String nombre);
}
