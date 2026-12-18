
package com.sursalud.citasmedicas.controller;

import com.sursalud.citasmedicas.model.Medico;
import com.sursalud.citasmedicas.service.MedicoService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/medicos")
public class MedicoRestController {

    private final MedicoService medicoService;

    public MedicoRestController(MedicoService medicoService) {
        this.medicoService = medicoService;
    }

    @GetMapping
    public ResponseEntity<List<Medico>> listar() {
        return ResponseEntity.ok(medicoService.listarActivos());
    }

    @GetMapping("/{id}")
    public ResponseEntity<Medico> buscarPorId(@PathVariable Long id) {
        return medicoService.buscarPorId(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @GetMapping("/especialidad/{especialidad}")
    public ResponseEntity<List<Medico>> buscarPorEspecialidad(
            @PathVariable String especialidad) {

        return ResponseEntity.ok(
                medicoService.buscarPorEspecialidad(especialidad)
        );
    }
}
