
package com.sursalud.citasmedicas.controller;

import com.sursalud.citasmedicas.model.Medico;
import com.sursalud.citasmedicas.service.MedicoService;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
@RequestMapping("/medicos")
public class MedicoController {

    private final MedicoService medicoService;

    public MedicoController(MedicoService medicoService) {
        this.medicoService = medicoService;
    }

    // Mostrar médicos activos
    @GetMapping
    public String listar(Model model) {

        model.addAttribute(
                "medicos",
                medicoService.listarActivos()
        );

        return "medicos/lista";
    }

    // Consultar detalles de un médico
    @GetMapping("/{id}")
    public String detalle(
            @PathVariable Long id,
            Model model) {

        Medico medico = medicoService.buscarPorId(id)
                .orElseThrow(() ->
                        new IllegalArgumentException(
                                "Médico no encontrado."
                        )
                );

        model.addAttribute("medico", medico);

        return "medicos/detalle";
    }

    // Buscar médicos por especialidad
    @GetMapping("/buscar")
    public String buscarPorEspecialidad(
            @RequestParam String especialidad,
            Model model) {

        model.addAttribute(
                "medicos",
                medicoService.buscarPorEspecialidad(especialidad)
        );

        model.addAttribute("especialidad", especialidad);

        return "medicos/lista";
    }
}
