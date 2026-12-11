package com.LOTUS.jteducation.controller;

import com.LOTUS.jteducation.entity.Rol;
import com.LOTUS.jteducation.service.ResumenService;
import java.security.Principal;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
@RequiredArgsConstructor
public class IndexController {

    private final ResumenService resumenService;

    @GetMapping("/")
    public String index(Principal principal, Model model) {
        // Sin sesión iniciada se muestra la portada pública (con el botón "Iniciar sesión")
        if (principal == null) {
            return "portada";
        }
        // Después del login todos llegan acá: el alumno no tiene inicio de gestión, va a su ficha
        if (GlobalControllerAdvice.tieneRol(principal, Rol.ALUMNO)) {
            return "redirect:/mi-ficha";
        }
        // Inicio del administrador: totales y gráfico de alumnos por curso
        model.addAttribute("resumen", resumenService.obtenerResumen());
        return "index";
    }
}
