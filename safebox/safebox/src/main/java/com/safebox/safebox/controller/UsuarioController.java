package com.safebox.safebox.controller;


import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.safebox.safebox.entity.Usuario;
import com.safebox.safebox.service.UsuarioService;

import jakarta.validation.Valid;


@Controller
@RequestMapping("/safebox")
public class UsuarioController {

    private final UsuarioService service;

    public UsuarioController(UsuarioService service){
        this.service = service;
    }

    //Listar Usuario

    @GetMapping
    public String Listar (Model model) {
        model.addAttribute("usuarios", service.listar());
        return "usuario/lista";
    }

    //Crear usuario
    @GetMapping("/nuevo")
    public String crearNota(Model model) {
        model.addAttribute("usuario", new Usuario());
        return "usuario/form";
    }
 
    //Guardar usuario
    @PostMapping
    public String guardar(@Valid @ModelAttribute("usuario") Usuario usuario,
                        BindingResult result,
                        Model model) {
        if (result.hasErrors()) {
            return "usuario/form";
        }

        try {
            service.crear(usuario);
        } catch (RuntimeException e) {
            result.rejectValue("email", "error.usuario", "El correo ya está registrado");
            return "usuario/form";
        }

        return "redirect:/safebox";
    }
    //Editar usuario
    @GetMapping("/{id}/editar")
    public String editar(@PathVariable("id") Long id, Model model, RedirectAttributes ra){
        var opt = service.buscarPorId(id);
        if (opt.isEmpty()){
            ra.addFlashAttribute("msg", "Usuario no encontrado");
            return "redirect:/safebox";
        }
        model.addAttribute("usuario", opt.get());
        return "usuario/form";

    }    
    
    //Actualizar usuario
    @PostMapping("/{id}")
    public String actualizar(@PathVariable Long id,
                         @Valid @ModelAttribute("usuario") Usuario usuario,
                         BindingResult result,
                         RedirectAttributes ra) {
    if (result.hasErrors()) {
        return "usuario/form";
    }

    service.actualizar(id, usuario);
    ra.addFlashAttribute("msg", "Usuario actualizado correctamente");
    return "redirect:/safebox";
}


    //Eliminar usuario
     @PostMapping("/{id}/eliminar")
    public String eliminar(@PathVariable Long id, RedirectAttributes ra){
        service.eliminar(id);
        ra.addFlashAttribute("msg", "Usuario eliminado con extio!");
        return "redirect:/safebox";
    }
}
