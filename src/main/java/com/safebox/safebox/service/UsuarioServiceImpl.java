package com.safebox.safebox.service;

import java.util.List;
import java.util.Optional;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import com.safebox.safebox.entity.Usuario;
import com.safebox.safebox.repository.UsuarioRepository;

@Service
public class UsuarioServiceImpl implements UsuarioService {

    private final UsuarioRepository repo;
    private final PasswordEncoder passwordEncoder;

    public UsuarioServiceImpl(UsuarioRepository repo, PasswordEncoder passwordEncoder) {
        this.repo = repo;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public List<Usuario> listar() {
        return repo.findAll();
    }

    @Override
    public Optional<Usuario> buscarPorId(Long id) {
        return repo.findById(id);
    }

    @Override
    public Optional<Usuario> buscarPorEmail(String email) {
        return repo.findByEmail(email);
    }

    @Override
    public Usuario crear(Usuario usuario) {
        if (repo.existsByEmail(usuario.getEmail())) {
            throw new RuntimeException("El correo electrónico ya está registrado.");
        }

        usuario.setPassword(passwordEncoder.encode(usuario.getPassword()));
        usuario.setEnabled(true);
        return repo.save(usuario);
    }

    @Override
    public Usuario actualizar(Long id, Usuario nuevo) {
        Usuario actual = repo.findById(id)
                .orElseThrow(() -> new RuntimeException("Usuario no encontrado."));

        // Validar duplicado de correo
        if (repo.existsByEmailAndIdNot(nuevo.getEmail(), id)) {
            throw new RuntimeException("El correo electrónico ya está registrado por otro usuario.");
        }

        actual.setNombreCompleto(nuevo.getNombreCompleto());
        actual.setEmail(nuevo.getEmail());

        // Solo actualiza rol si viene informado (admin)
        if (nuevo.getRol() != null) {
            actual.setRol(nuevo.getRol());
        }

        // Solo actualiza estado si viene informado (admin)
        if (nuevo.getEnabled() != null) {
            actual.setEnabled(nuevo.getEnabled());
        }

        // Mantiene contraseña si el campo está vacío
        if (nuevo.getPassword() != null && !nuevo.getPassword().isBlank()) {
            actual.setPassword(passwordEncoder.encode(nuevo.getPassword()));
        }

        return repo.save(actual);
    }

    @Override
    public void eliminar(Long id) {
        repo.deleteById(id);
    }
}
