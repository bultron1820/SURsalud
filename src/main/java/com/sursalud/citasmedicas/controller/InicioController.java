package com.sursalud.citasmedicas.controller;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import java.security.Principal;

@Controller
public class InicioController {

    @GetMapping("/inicio")
    public String inicio(Model model, Principal principal) {

        if (principal != null) {
            model.addAttribute("correo", principal.getName());
        }

        return "inicio";
    }
}