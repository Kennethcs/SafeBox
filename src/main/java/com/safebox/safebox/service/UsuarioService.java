package com.safebox.safebox.service;

import java.util.List;
import java.util.Optional;

import com.safebox.safebox.entity.Usuario;


public interface UsuarioService {
    List<Usuario> listar();
    Usuario crear(Usuario usuario);
    Optional<Usuario> buscarPorId(Long id); 
    Usuario actualizar(Long id, Usuario usuario);
    void eliminar(Long id);
    Optional<Usuario> buscarPorEmail(String email);
    
}