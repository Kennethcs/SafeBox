package com.safebox.safebox.service;

import java.util.List;
import java.util.Optional;
import org.springframework.stereotype.Service;
import com.safebox.safebox.entity.Usuario;
import com.safebox.safebox.repository.UsuarioRepository;

@Service
public class UsuarioServiceImpl implements UsuarioService {

    private final UsuarioRepository repo;

    public UsuarioServiceImpl(UsuarioRepository repo) {
        this.repo = repo;
    }

    @Override
    public List<Usuario> listar() {
        return repo.findAll();
    }

    @Override
    public Usuario crear(Usuario usuario) {
        if (repo.existsByEmail(usuario.getEmail())) {
            throw new RuntimeException("Correo ya registrado");
        }
        return repo.save(usuario);
    }

    @Override
    public Optional<Usuario> buscarPorId(Long id) {
        return repo.findById(id);
    }

    @Override
    public Usuario actualizar(Long id, Usuario usuario) {
        return repo.findById(id).map(u -> {
            u.setNombreCompleto(usuario.getNombreCompleto());
            u.setEmail(usuario.getEmail());
            u.setPassword(usuario.getPassword());
            u.setRol(usuario.getRol());
            u.setEnabled(usuario.getEnabled());
            return repo.save(u);
        }).orElseThrow(() -> new RuntimeException("Usuario no encontrado"));
    }

    @Override
    public void eliminar(Long id) {
        repo.deleteById(id);
    }
}