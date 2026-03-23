package com.safebox.safebox.config;

import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;
import com.safebox.safebox.entity.Rol;
import com.safebox.safebox.entity.Usuario;
import com.safebox.safebox.repository.RolRepository;
import com.safebox.safebox.repository.UsuarioRepository;

@Configuration
public class DataInitializer {

    @Bean
    CommandLineRunner initData(RolRepository rolRepo,
                               UsuarioRepository usuarioRepo,
                               PasswordEncoder encoder) {

        return args -> {

            if (rolRepo.count() == 0) {
                Rol userRol = new Rol();
                userRol.setNombre("USER");
                rolRepo.save(userRol);

                Rol adminRol = new Rol();
                adminRol.setNombre("ADMIN");
                rolRepo.save(adminRol);
            }

            if (usuarioRepo.count() == 0) {
                Rol userRol = rolRepo.findByNombre("USER").orElseThrow();
                Rol adminRol = rolRepo.findByNombre("ADMIN").orElseThrow();

                Usuario u1 = new Usuario();
                u1.setNombreCompleto("usuario");
                u1.setEmail("user@email.com");
                u1.setPassword(encoder.encode("user123"));
                u1.setRol(userRol);
                u1.setEnabled(true);
                usuarioRepo.save(u1);

                Usuario u2 = new Usuario();
                u2.setNombreCompleto("admin");
                u2.setEmail("admin@email.com");
                u2.setPassword(encoder.encode("admin123"));
                u2.setRol(adminRol);
                u2.setEnabled(true);
                usuarioRepo.save(u2);
            }
        };
    }
}
