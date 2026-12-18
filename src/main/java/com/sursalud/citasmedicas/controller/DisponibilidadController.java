
package com.sursalud.citasmedicas.controller;

import com.sursalud.citasmedicas.model.Disponibilidad;
import com.sursalud.citasmedicas.service.DisponibilidadService;
import com.sursalud.citasmedicas.service.MedicoService;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.time.LocalDate;
import java.util.List;

@Controller
@RequestMapping("/disponibilidades")
public class DisponibilidadController {

    private final DisponibilidadService disponibilidadService;
    private final MedicoService medicoService;

    public DisponibilidadController(
            DisponibilidadService disponibilidadService,
            MedicoService medicoService) {

        this.disponibilidadService = disponibilidadService;
        this.medicoService = medicoService;
    }

    // Listar disponibilidades
    @GetMapping
    public String listar(
            @RequestParam(required = false) Long medicoId,
            @RequestParam(required = false) LocalDate fecha,
            Model model) {

        List<Disponibilidad> disponibilidades;

        if (medicoId != null && fecha != null) {
            disponibilidades =
                    disponibilidadService.consultarPorMedicoYFecha(
                            medicoId, fecha);
        } else if (medicoId != null) {
            disponibilidades =
                    disponibilidadService.consultarPorPeriodo(
                            medicoId,
                            LocalDate.now(),
                            LocalDate.now().plusMonths(1));
        } else {
            disponibilidades = List.of();
        }

        model.addAttribute("disponibilidades", disponibilidades);
        model.addAttribute("medicos", medicoService.listarActivos());

        return "disponibilidades/lista";
    }

    // Mostrar formulario
    @GetMapping("/nueva")
    public String nueva(Model model) {

        model.addAttribute("disponibilidad", new Disponibilidad());
        model.addAttribute("medicos", medicoService.listarActivos());

        return "disponibilidades/formulario";
    }

    // Guardar disponibilidad
    @PostMapping("/guardar")
    public String guardar(
            @ModelAttribute("disponibilidad")
            Disponibilidad disponibilidad,
            Model model) {

        try {
            disponibilidadService.guardar(disponibilidad);

            return "redirect:/disponibilidades";

        } catch (IllegalArgumentException e) {

            model.addAttribute("error", e.getMessage());
            model.addAttribute("disponibilidad", disponibilidad);
            model.addAttribute("medicos", medicoService.listarActivos());

            return "disponibilidades/formulario";
        }
    }

    // Eliminar disponibilidad
    @PostMapping("/eliminar/{id}")
    public String eliminar(@PathVariable Long id) {

        disponibilidadService.eliminar(id);

        return "redirect:/disponibilidades";
    }
}
