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

import com.safebox.safebox.entity.Mensaje;
import com.safebox.safebox.service.MensajeService;
import com.safebox.safebox.service.UsuarioService;

import jakarta.validation.Valid;



@Controller
@RequestMapping("/mensajes")
public class MensajeController {

     private final MensajeService mensajeService;
     private final UsuarioService usuarioService;

    public MensajeController(MensajeService mensajeService, UsuarioService usuarioService) {
        this.mensajeService = mensajeService;
        this.usuarioService = usuarioService;
    }

    //Listar mesaje
    @GetMapping
    public String listar(Model model) {
        model.addAttribute("mensajes", mensajeService.listar());
        return "mensajes/lista"; 
    }

    //Crear mensaje
    @GetMapping("/nuevo")
    public String nuevo(Model model) {
        model.addAttribute("mensaje", new Mensaje());
        model.addAttribute("usuarios", usuarioService.listar()); 
        return "mensajes/form"; 
    }

    //Guardar mensaje
    @PostMapping
    public String guardar(@Valid @ModelAttribute("mensaje") Mensaje mensaje,
                          BindingResult result,
                          Model model,
                          RedirectAttributes ra) {
        if (result.hasErrors()) {
            model.addAttribute("usuarios", usuarioService.listar());
            return "mensajes/form";
        }

        mensajeService.crear(mensaje);
        ra.addFlashAttribute("msg", "Mensaje creado correctamente");
        return "redirect:/mensajes";
    }

    //Editar usuario
    @GetMapping("/{id}/editar")
    public String editar(@PathVariable("id") Long id, Model model, RedirectAttributes ra) {
        var opt = mensajeService.buscarPorId(id);
        if (opt.isEmpty()) {
            ra.addFlashAttribute("msg", "Mensaje no encontrado");
            return "redirect:/mensajes";
        }
        model.addAttribute("mensaje", opt.get());
        model.addAttribute("usuarios", usuarioService.listar());
        return "mensajes/form";
    }    
    
    //Actualizar mensaje
    @PostMapping("/{id}")
    public String actualizar(@PathVariable Long id,
                             @Valid @ModelAttribute("mensaje") Mensaje mensaje,
                             BindingResult result,
                             Model model,
                             RedirectAttributes ra) {
        if (result.hasErrors()) {
            model.addAttribute("usuarios", usuarioService.listar());
            return "mensajes/form";
        }

        mensajeService.actualizar(id, mensaje);
        ra.addFlashAttribute("msg", "Mensaje actualizado correctamente");
        return "redirect:/mensajes";
    }


    //Eliminar usuario
       @PostMapping("/{id}/eliminar")
    public String eliminar(@PathVariable Long id, RedirectAttributes ra) {
        mensajeService.eliminar(id);
        ra.addFlashAttribute("msg", "Mensaje eliminado correctamente");
        return "redirect:/mensajes";
    }
}
