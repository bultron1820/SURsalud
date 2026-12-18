
package com.sursalud.citasmedicas.controller;

import com.sursalud.citasmedicas.model.Cita;
import com.sursalud.citasmedicas.model.EstadoCita;
import com.sursalud.citasmedicas.service.CitaService;
import com.sursalud.citasmedicas.service.PacienteService;
import com.sursalud.citasmedicas.service.MedicoService;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
@RequestMapping("/citas")
public class CitaController {

    private final CitaService citaService;
    private final PacienteService pacienteService;
    private final MedicoService medicoService;

    public CitaController(
            CitaService citaService,
            PacienteService pacienteService,
            MedicoService medicoService) {

        this.citaService = citaService;
        this.pacienteService = pacienteService;
        this.medicoService = medicoService;
    }

    @GetMapping
    public String listar(Model model) {
        model.addAttribute("citas", citaService.listarTodas());
        return "citas/lista";
    }

    @GetMapping("/nueva")
    public String nueva(Model model) {
        model.addAttribute("cita", new Cita());
        model.addAttribute("pacientes", pacienteService.listarTodos());
        model.addAttribute("medicos", medicoService.listarActivos());

        return "citas/formulario";
    }

    @PostMapping("/guardar")
    public String guardar(
            @ModelAttribute("cita") Cita cita,
            Model model) {

        try {
            citaService.solicitarCita(cita);
            return "redirect:/citas";

        } catch (IllegalArgumentException e) {
            model.addAttribute("error", e.getMessage());
            model.addAttribute("cita", cita);
            model.addAttribute("pacientes", pacienteService.listarTodos());
            model.addAttribute("medicos", medicoService.listarActivos());

            return "citas/formulario";
        }
    }

    @GetMapping("/{id}")
    public String detalle(
            @PathVariable Long id,
            Model model) {

        Cita cita = citaService.buscarPorId(id)
                .orElseThrow(() ->
                        new IllegalArgumentException("Cita no encontrada"));

        model.addAttribute("cita", cita);
        return "citas/detalle";
    }

    @PostMapping("/cancelar/{id}")
    public String cancelar(@PathVariable Long id) {
        citaService.cancelarCita(id);
        return "redirect:/citas";
    }

    @PostMapping("/estado/{id}")
    public String cambiarEstado(
            @PathVariable Long id,
            @RequestParam EstadoCita estado) {

        citaService.cambiarEstado(id, estado);
        return "redirect:/citas/" + id;
    }
}
