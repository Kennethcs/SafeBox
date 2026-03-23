package com.safebox.safebox.service;

import org.springframework.stereotype.Service;

import com.safebox.safebox.entity.AuditLog;
import com.safebox.safebox.entity.Usuario;
import com.safebox.safebox.repository.AuditLogRepository;

@Service
public class AuditService {

    private final AuditLogRepository repo;

    public AuditService(AuditLogRepository repo) {
        this.repo = repo;
    }

    public void log(Usuario user, String action, String result, Long entityId, String details) {
        AuditLog a = new AuditLog();

        if (user != null) {
            a.setUserId(user.getId());
            a.setUserEmail(user.getEmail());
        }

        a.setAction(action);
        a.setResult(result);
        a.setEntityId(entityId);
        a.setDetails(details);

        repo.save(a);
    }

    // Para LOGIN_FAIL cuando no se pudo resolver el Usuario
    public void logByEmail(String email, String action, String result, String details) {
        AuditLog a = new AuditLog();
        a.setUserEmail(email);
        a.setAction(action);
        a.setResult(result);
        a.setDetails(details);
        repo.save(a);
    }
}
