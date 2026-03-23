package com.safebox.safebox.controller;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import java.security.Principal;
import com.safebox.safebox.entity.Usuario;
import com.safebox.safebox.service.UsuarioService;

@Controller
@RequestMapping("/perfil")
public class PerfilController {

    private final UsuarioService service;

    public PerfilController(UsuarioService service) {
        this.service = service;
    }

    // Mostrar el perfil del usuario autenticado
    @GetMapping
    public String verPerfil(Model model, Principal principal, RedirectAttributes ra) {
        var usuario = service.buscarPorEmail(principal.getName()).orElse(null);

        if (usuario == null) {
            ra.addFlashAttribute("msg", "Usuario no encontrado.");
            return "redirect:/login";
        }

        model.addAttribute("usuario", usuario);
        return "usuario/perfil";
    }

    // Formulario para editar perfil
    @GetMapping("/editar")
    public String editarPerfil(Model model, Principal principal, RedirectAttributes ra) {
        var usuario = service.buscarPorEmail(principal.getName()).orElse(null);

        if (usuario == null) {
            ra.addFlashAttribute("msg", "Usuario no encontrado.");
            return "redirect:/login";
        }

        model.addAttribute("usuario", usuario);
        return "usuario/editarPerfil";
    }

    // Guardar cambios
    @PostMapping("/guardar")
    public String guardarCambios(Usuario usuario, RedirectAttributes ra) {
        service.actualizar(usuario.getId(), usuario);
        ra.addFlashAttribute("msg", "Cambios guardados correctamente.");
        return "redirect:/perfil";
    }
}
