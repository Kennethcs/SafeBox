package com.safebox.safebox.controller;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import com.safebox.safebox.entity.Usuario;
import com.safebox.safebox.service.UsuarioService;
import com.safebox.safebox.repository.RolRepository;
import com.safebox.safebox.validation.OnCreate;
import com.safebox.safebox.validation.OnUpdate;

@Controller
@RequestMapping("/safebox")
public class UsuarioController {

    private final UsuarioService service;
    private final RolRepository rolRepo;

    public UsuarioController(UsuarioService service, RolRepository rolRepo) {
        this.service = service;
        this.rolRepo = rolRepo;
    }

    // LISTAR
    @GetMapping
    public String listar(Model model) {
        model.addAttribute("usuarios", service.listar());
        return "usuario/lista";
    }

    // FORM NUEVO
    @GetMapping("/nuevo")
    public String crear(Model model) {
        model.addAttribute("usuario", new Usuario());
        model.addAttribute("roles", rolRepo.findAll());
        return "usuario/form";
    }

    // GUARDAR NUEVO
    @PostMapping
    public String guardar(
            @Validated(OnCreate.class) @ModelAttribute("usuario") Usuario usuario,
            BindingResult result,
            Model model) {

        if (result.hasErrors()) {
            model.addAttribute("roles", rolRepo.findAll());
            return "usuario/form";
        }

        try {
            service.crear(usuario);
        } catch (RuntimeException e) {
            if (e.getMessage().toLowerCase().contains("correo")) {
                result.rejectValue("email", "error.usuario", e.getMessage());
            } else {
                result.reject(null, e.getMessage());
            }
            model.addAttribute("roles", rolRepo.findAll());
            return "usuario/form";
        }

        return "redirect:/safebox";
    }

    // EDITAR
    @GetMapping("/{id}/editar")
    public String editar(@PathVariable Long id, Model model, RedirectAttributes ra) {
        var opt = service.buscarPorId(id);
        if (opt.isEmpty()) {
            ra.addFlashAttribute("msg", "Usuario no encontrado");
            return "redirect:/safebox";
        }

        model.addAttribute("usuario", opt.get());
        model.addAttribute("roles", rolRepo.findAll());
        return "usuario/form";
    }

    // ACTUALIZAR USUARIO
    @PostMapping("/{id}")
    public String actualizar(
            @PathVariable Long id,
            @Validated(OnUpdate.class) @ModelAttribute("usuario") Usuario usuario,
            BindingResult result,
            Model model,
            RedirectAttributes ra) {

        if (result.hasErrors()) {
            model.addAttribute("roles", rolRepo.findAll());
            return "usuario/form";
        }

        try {
            service.actualizar(id, usuario);
        } catch (RuntimeException e) {
            if (e.getMessage().toLowerCase().contains("correo")) {
                result.rejectValue("email", "error.usuario", e.getMessage());
            } else {
                result.reject(null, e.getMessage());
            }
            model.addAttribute("roles", rolRepo.findAll());
            return "usuario/form";
        }

        ra.addFlashAttribute("msg", "Usuario actualizado correctamente");
        return "redirect:/safebox";
    }

    // ELIMINAR
    @PostMapping("/{id}/eliminar")
    public String eliminar(@PathVariable Long id, RedirectAttributes ra) {
        service.eliminar(id);
        ra.addFlashAttribute("msg", "Usuario eliminado con éxito");
        return "redirect:/safebox";
    }
}
