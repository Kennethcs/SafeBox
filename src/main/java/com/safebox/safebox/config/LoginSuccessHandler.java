package com.safebox.safebox.config;

import java.io.IOException;

import org.springframework.security.core.Authentication;
import org.springframework.security.web.authentication.AuthenticationSuccessHandler;
import org.springframework.stereotype.Component;

import com.safebox.safebox.repository.UsuarioRepository;
import com.safebox.safebox.service.AuditService;

import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

@Component
public class LoginSuccessHandler implements AuthenticationSuccessHandler {

    private final AuditService auditService;
    private final UsuarioRepository usuarioRepo;

    public LoginSuccessHandler(AuditService auditService, UsuarioRepository usuarioRepo) {
        this.auditService = auditService;
        this.usuarioRepo = usuarioRepo;
    }

    @Override
    public void onAuthenticationSuccess(HttpServletRequest request, HttpServletResponse response,
                                        Authentication authentication) throws IOException, ServletException {

        String email = authentication.getName();

        usuarioRepo.findByEmail(email).ifPresentOrElse(
            u -> auditService.log(u, "LOGIN", "SUCCESS", null, "Login exitoso"),
            () -> auditService.logByEmail(email, "LOGIN", "SUCCESS", "Login exitoso (usuario no encontrado en BD)")
        );

        response.sendRedirect("/home");
    }
}
