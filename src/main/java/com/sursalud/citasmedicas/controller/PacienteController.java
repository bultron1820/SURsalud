
package com.sursalud.citasmedicas.controller;

import com.sursalud.citasmedicas.model.Paciente;
import com.sursalud.citasmedicas.service.PacienteService;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;

@Controller
@RequestMapping("/pacientes")
public class PacienteController {

    private final PacienteService pacienteService;

    public PacienteController(PacienteService pacienteService) {
        this.pacienteService = pacienteService;
    }

    // Mostrar todos los pacientes
    @GetMapping
    public String listar(Model model) {

        model.addAttribute(
                "pacientes",
                pacienteService.listarTodos()
        );

        return "pacientes/lista";
    }

    // Mostrar información de un paciente
    @GetMapping("/{id}")
    public String detalle(
            @PathVariable Long id,
            Model model) {

        Paciente paciente = pacienteService.buscarPorId(id)
                .orElseThrow(() ->
                        new IllegalArgumentException(
                                "Paciente no encontrado."
                        )
                );

        model.addAttribute("paciente", paciente);

        return "pacientes/detalle";
    }
}
