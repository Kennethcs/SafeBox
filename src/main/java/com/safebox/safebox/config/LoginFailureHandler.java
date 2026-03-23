package com.safebox.safebox.config;

import java.io.IOException;

import org.springframework.security.core.AuthenticationException;
import org.springframework.security.web.authentication.AuthenticationFailureHandler;
import org.springframework.stereotype.Component;

import com.safebox.safebox.service.AuditService;

import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

@Component
public class LoginFailureHandler implements AuthenticationFailureHandler {

    private final AuditService auditService;

    public LoginFailureHandler(AuditService auditService) {
        this.auditService = auditService;
    }

    @Override
    public void onAuthenticationFailure(HttpServletRequest request, HttpServletResponse response,
                                        AuthenticationException exception) throws IOException, ServletException {

        // Spring usa "username" por defecto en formLogin
        String email = request.getParameter("username");

        auditService.logByEmail(email, "LOGIN", "FAIL", "Login fallido: " + exception.getMessage());

        response.sendRedirect("/login?error");
    }
}
