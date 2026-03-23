package com.safebox.safebox.service;

import java.util.List;
import java.util.Optional;

import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.safebox.safebox.crypto.AesGcmCryptoService;
import com.safebox.safebox.crypto.EncryptedData;
import com.safebox.safebox.entity.Mensaje;
import com.safebox.safebox.entity.Usuario;
import com.safebox.safebox.repository.MensajeRepository;
import com.safebox.safebox.repository.UsuarioRepository;

@Service
@Transactional
public class MensajeServiceImpl implements MensajeService {

    private final MensajeRepository repo;
    private final UsuarioRepository usuarioRepo;
    private final AesGcmCryptoService crypto;
    private final AuditService auditService;

    public MensajeServiceImpl(MensajeRepository repo,
                              UsuarioRepository usuarioRepo,
                              AesGcmCryptoService crypto,
                              AuditService auditService) {
        this.repo = repo;
        this.usuarioRepo = usuarioRepo;
        this.crypto = crypto;
        this.auditService = auditService;
    }

    private String getCurrentUsername() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        return auth.getName();
    }

    private Usuario getCurrentUsuario() {
        String email = getCurrentUsername();
        return usuarioRepo.findByEmail(email)
                .orElseThrow(() -> new IllegalStateException("Usuario autenticado no encontrado en BD"));
    }

    @Override
    @Transactional(readOnly = true)
    public List<Mensaje> listar() {
        String email = getCurrentUsername();
        //Listar NO audita descifrado para evitar miles de registros
        return repo.findByUsuarioEmail(email)
                   .stream()
                   .map(m -> decryptMensajeSafe(m, false))
                   .toList();
    }

    @Override
    public Mensaje crear(Mensaje mensaje) {
        Usuario actual = getCurrentUsuario();
        try {
            mensaje.setUsuario(actual);

            EncryptedData enc = crypto.encrypt(mensaje.getContenido());
            mensaje.setContentEnc(enc.getContentEnc());
            mensaje.setNonce(enc.getNonce());
            mensaje.setKdfSalt(enc.getKdfSalt());

            mensaje.setContenido(null);

            Mensaje saved = repo.save(mensaje);

            auditService.log(actual, "CREATE_MSG", "SUCCESS", saved.getId(), "Creación de mensaje");
            return saved;

        } catch (Exception e) {
            auditService.log(actual, "CREATE_MSG", "FAIL", null, "Error creando mensaje: " + e.getMessage());
            throw e;
        }
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<Mensaje> buscarPorId(Long id) {
        String email = getCurrentUsername();
        //Aquí sí auditamos descifrado (view)
        return repo.findByIdAndUsuarioEmail(id, email)
                   .map(m -> decryptMensajeSafe(m, true));
    }

    @Override
    public Mensaje actualizar(Long id, Mensaje m) {
        Usuario actualUser = getCurrentUsuario();
        String email = actualUser.getEmail();

        try {
            Mensaje updated = repo.findByIdAndUsuarioEmail(id, email)
                .map(actual -> {
                    actual.setTitulo(m.getTitulo());
                    actual.setUsuario(actualUser);

                    if (m.getContenido() != null && !m.getContenido().isBlank()) {
                        EncryptedData enc = crypto.encrypt(m.getContenido());
                        actual.setContentEnc(enc.getContentEnc());
                        actual.setNonce(enc.getNonce());
                        actual.setKdfSalt(enc.getKdfSalt());
                    }

                    actual.setContenido(null);
                    return repo.save(actual);
                })
                .orElseThrow(() -> new IllegalArgumentException("Mensaje no existe o no pertenece al usuario actual"));

            auditService.log(actualUser, "UPDATE_MSG", "SUCCESS", id, "Actualización de mensaje");
            return updated;

        } catch (Exception e) {
            auditService.log(actualUser, "UPDATE_MSG", "FAIL", id, "Error actualizando mensaje: " + e.getMessage());
            throw e;
        }
    }

    @Override
    public void eliminar(Long id) {
        Usuario actualUser = getCurrentUsuario();
        String email = actualUser.getEmail();

        try {
            var opt = repo.findByIdAndUsuarioEmail(id, email);
            if (opt.isEmpty()) {
                throw new IllegalArgumentException("Mensaje no existe o no pertenece al usuario actual");
            }

            repo.delete(opt.get());
            auditService.log(actualUser, "DELETE_MSG", "SUCCESS", id, "Eliminación de mensaje");

        } catch (Exception e) {
            auditService.log(actualUser, "DELETE_MSG", "FAIL", id, "Error eliminando mensaje: " + e.getMessage());
            throw e;
        }
    }

    // ---- Decrypt controlado ----
    private Mensaje decryptMensajeSafe(Mensaje mensaje, boolean auditarDescifrado) {
        if (mensaje.getContentEnc() == null ||
            mensaje.getNonce() == null ||
            mensaje.getKdfSalt() == null) {

            mensaje.setContenido(null);
            return mensaje;
        }

        try {
            EncryptedData data = new EncryptedData(
                    mensaje.getContentEnc(),
                    mensaje.getNonce(),
                    mensaje.getKdfSalt()
            );

            String textoPlano = crypto.decrypt(data);
            mensaje.setContenido(textoPlano);

            if (auditarDescifrado) {
                Usuario u = getCurrentUsuario();
                auditService.log(u, "DECRYPT_MSG", "SUCCESS", mensaje.getId(), "Descifrado de mensaje");
            }

            return mensaje;

        } catch (Exception e) {
            if (auditarDescifrado) {
                Usuario u = getCurrentUsuario();
                auditService.log(u, "DECRYPT_MSG", "FAIL", mensaje.getId(), "Error descifrando: " + e.getMessage());
            }
            throw e;
        }
    }
}
