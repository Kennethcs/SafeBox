package com.safebox.safebox.service;

import java.util.List;
import java.util.Optional;
import com.safebox.safebox.entity.Mensaje;

public interface MensajeService {

    List<Mensaje> listar();
    Mensaje crear(Mensaje mensaje);
    Optional<Mensaje> buscarPorId(Long id);
    Mensaje actualizar(Long id, Mensaje mensaje);
    void eliminar(Long id);
}
