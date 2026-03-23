package com.safebox.safebox.service;

import java.util.List;
import java.util.Optional;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import com.safebox.safebox.entity.Mensaje;
import com.safebox.safebox.repository.MensajeRepository;

@Service
@Transactional
public class MensajeServiceImpl implements MensajeService {

    private final MensajeRepository repo;

    public MensajeServiceImpl(MensajeRepository repo) {
        this.repo = repo;
    }

    @Override
    @Transactional(readOnly = true)
    public List<Mensaje> listar() {
        return repo.findAll();
    }

    @Override
    public Mensaje crear(Mensaje mensaje) {
        return repo.save(mensaje);
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<Mensaje> buscarPorId(Long id) {
        return repo.findById(id);
    }

    @Override
    public Mensaje actualizar(Long id, Mensaje m) {
        return repo.findById(id)
                .map(actual -> {
                    actual.setTitulo(m.getTitulo());
                    actual.setContenido(m.getContenido());
                    actual.setUsuario(m.getUsuario());
                    return repo.save(actual);
                })
                .orElseThrow(() -> new IllegalArgumentException("Mensaje no existe"));
    }

    @Override
    public void eliminar(Long id) {
        if (!repo.existsById(id)) {
            throw new IllegalArgumentException("Mensaje no existe");
        }
        repo.deleteById(id);
    }
}
